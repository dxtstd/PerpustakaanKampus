package com.sekolah.perpustakaan.dao;

import com.sekolah.perpustakaan.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PeminjamanDAO {
    public record LoanItem(int idDetail, int idPinjam, String noTransaksi,
                           String noAnggota, String namaAnggota, String judul,
                           LocalDate tglPinjam, LocalDate jatuhTempo) {
    }

    public record ReturnResult(String noTransaksi, String namaAnggota, String judul,
                               LocalDate jatuhTempo, LocalDate tglKembali,
                               long hariTerlambat, int denda) {
    }

    public record LoanReportRow(String noTransaksi, String noAnggota, String namaAnggota,
                                String judul, LocalDate tglPinjam,
                                LocalDate jatuhTempo, LocalDate tglKembali,
                                String status) {
    }

    public record FineReportRow(String noTransaksi, String noAnggota, String namaAnggota,
                                String judul, LocalDate jatuhTempo, long telat,
                                int denda, String keterangan) {
    }

    public record BookReportRow(String isbn, String judul, String kategori,
                                String pengarang, int stok) {
    }

    public String getNextTransactionNumber() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT AUTO_INCREMENT FROM information_schema.TABLES "
                     + "WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='peminjaman'");
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                throw new SQLException("Nomor transaksi berikutnya tidak dapat ditentukan.");
            }
            return String.format("PJM093-%04d", rs.getLong(1));
        }
    }

    public String createLoan(int memberId, int staffId, List<Integer> bookIds) throws SQLException {
        if (bookIds.isEmpty()) {
            throw new IllegalArgumentException("Pilih setidaknya satu buku.");
        }
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String memberStatus;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT status FROM anggota WHERE id_anggota=? FOR UPDATE")) {
                    ps.setInt(1, memberId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Anggota tidak ditemukan.");
                        }
                        memberStatus = rs.getString(1);
                    }
                }
                if (!"Aktif".equals(memberStatus)) {
                    throw new IllegalArgumentException("Anggota berstatus Nonaktif.");
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COUNT(*) FROM peminjaman p JOIN detail_peminjaman d "
                        + "ON d.id_pinjam=p.id_pinjam WHERE p.id_anggota=? "
                        + "AND d.tgl_kembali IS NULL")) {
                    ps.setInt(1, memberId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) + bookIds.size() > 3) {
                            throw new IllegalArgumentException(
                                    "Maksimal 3 buku yang belum dikembalikan per anggota.");
                        }
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COUNT(*) FROM peminjaman p JOIN detail_peminjaman d "
                        + "ON d.id_pinjam=p.id_pinjam WHERE p.id_anggota=? "
                        + "AND d.tgl_kembali IS NULL AND p.tgl_jatuh_tempo < ?")) {
                    ps.setInt(1, memberId);
                    ps.setObject(2, LocalDate.now());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            throw new IllegalArgumentException(
                                    "Anggota masih memiliki pinjaman yang terlambat.");
                        }
                    }
                }

                String insert = "INSERT INTO peminjaman "
                        + "(no_transaksi, id_anggota, id_petugas, tgl_pinjam, tgl_jatuh_tempo, status) "
                        + "VALUES (?, ?, ?, ?, ?, 'Dipinjam')";
                int loanId;
                LocalDate borrowed = LocalDate.now();
                try (PreparedStatement ps = c.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, "TMP-" + UUID.randomUUID().toString().substring(0, 20));
                    ps.setInt(2, memberId);
                    ps.setInt(3, staffId);
                    ps.setObject(4, borrowed);
                    ps.setObject(5, borrowed.plusDays(7));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("ID peminjaman baru tidak diberikan database.");
                        }
                        loanId = keys.getInt(1);
                    }
                }
                String transactionNumber = String.format("PJM093-%04d", loanId);
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE peminjaman SET no_transaksi=? WHERE id_pinjam=?")) {
                    ps.setString(1, transactionNumber);
                    ps.setInt(2, loanId);
                    ps.executeUpdate();
                }
                try (PreparedStatement stock = c.prepareStatement(
                        "UPDATE buku SET stok=stok-1 WHERE id_buku=? AND stok>0");
                     PreparedStatement detail = c.prepareStatement(
                             "INSERT INTO detail_peminjaman (id_pinjam, id_buku) VALUES (?, ?)")) {
                    for (int bookId : bookIds) {
                        detail.setInt(1, loanId);
                        detail.setInt(2, bookId);
                        detail.executeUpdate();
                        stock.setInt(1, bookId);
                        if (stock.executeUpdate() != 1) {
                            throw new IllegalArgumentException(
                                    "Stok buku tidak tersedia; transaksi dibatalkan.");
                        }
                    }
                }
                c.commit();
                return transactionNumber;
            } catch (SQLException | RuntimeException ex) {
                rollback(c, ex);
                throw ex;
            }
        }
    }

    public List<LoanItem> findUnreturned(String search) throws SQLException {
        String keyword = search == null ? "" : search.trim();
        String sql = "SELECT d.id_detail, p.id_pinjam, p.no_transaksi, a.no_anggota, "
                + "a.nama, b.judul, p.tgl_pinjam, p.tgl_jatuh_tempo "
                + "FROM detail_peminjaman d JOIN peminjaman p ON p.id_pinjam=d.id_pinjam "
                + "JOIN anggota a ON a.id_anggota=p.id_anggota "
                + "JOIN buku b ON b.id_buku=d.id_buku "
                + "WHERE d.tgl_kembali IS NULL AND (?='' OR p.no_transaksi LIKE ? "
                + "OR a.no_anggota LIKE ?) ORDER BY p.tgl_jatuh_tempo";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, keyword);
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<LoanItem> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(new LoanItem(rs.getInt("id_detail"), rs.getInt("id_pinjam"),
                            rs.getString("no_transaksi"), rs.getString("no_anggota"),
                            rs.getString("nama"), rs.getString("judul"),
                            rs.getObject("tgl_pinjam", LocalDate.class),
                            rs.getObject("tgl_jatuh_tempo", LocalDate.class)));
                }
                return rows;
            }
        }
    }

    public ReturnResult returnBook(int detailId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String sql = "SELECT d.id_pinjam, d.id_buku, p.no_transaksi, a.nama, "
                        + "b.judul, p.tgl_jatuh_tempo FROM detail_peminjaman d "
                        + "JOIN peminjaman p ON p.id_pinjam=d.id_pinjam "
                        + "JOIN anggota a ON a.id_anggota=p.id_anggota "
                        + "JOIN buku b ON b.id_buku=d.id_buku "
                        + "WHERE d.id_detail=? AND d.tgl_kembali IS NULL FOR UPDATE";
                int loanId;
                int bookId;
                String transactionNumber;
                String memberName;
                String bookTitle;
                LocalDate dueDate;
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, detailId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException(
                                    "Buku tidak ditemukan atau sudah dikembalikan.");
                        }
                        loanId = rs.getInt("id_pinjam");
                        bookId = rs.getInt("id_buku");
                        transactionNumber = rs.getString("no_transaksi");
                        memberName = rs.getString("nama");
                        bookTitle = rs.getString("judul");
                        dueDate = rs.getObject("tgl_jatuh_tempo", LocalDate.class);
                    }
                }
                LocalDate today = LocalDate.now();
                long lateDays = Math.max(0, ChronoUnit.DAYS.between(dueDate, today));
                int fine = Math.toIntExact(lateDays * 1000);
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE detail_peminjaman SET tgl_kembali=?, denda=? "
                        + "WHERE id_detail=? AND tgl_kembali IS NULL")) {
                    ps.setObject(1, today);
                    ps.setInt(2, fine);
                    ps.setInt(3, detailId);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Detail peminjaman berubah saat pengembalian.");
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE buku SET stok=stok+1 WHERE id_buku=?")) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COUNT(*) FROM detail_peminjaman "
                        + "WHERE id_pinjam=? AND tgl_kembali IS NULL")) {
                    ps.setInt(1, loanId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) == 0) {
                            try (PreparedStatement update = c.prepareStatement(
                                    "UPDATE peminjaman SET status='Selesai' WHERE id_pinjam=?")) {
                                update.setInt(1, loanId);
                                update.executeUpdate();
                            }
                        }
                    }
                }
                c.commit();
                return new ReturnResult(transactionNumber, memberName, bookTitle,
                        dueDate, today, lateDays, fine);
            } catch (SQLException | RuntimeException ex) {
                rollback(c, ex);
                throw ex;
            }
        }
    }

    public int countBorrowedBooks() throws SQLException {
        return count("SELECT COUNT(*) FROM detail_peminjaman WHERE tgl_kembali IS NULL");
    }

    public int countOverdueLoans() throws SQLException {
        return count("SELECT COUNT(DISTINCT p.id_pinjam) FROM peminjaman p "
                + "JOIN detail_peminjaman d ON d.id_pinjam=p.id_pinjam "
                + "WHERE d.tgl_kembali IS NULL AND p.tgl_jatuh_tempo < CURDATE()");
    }

    public List<LoanReportRow> getLoanReport(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT p.no_transaksi, a.no_anggota, a.nama, b.judul, "
                + "p.tgl_pinjam, p.tgl_jatuh_tempo, d.tgl_kembali, "
                + "IF(d.tgl_kembali IS NULL, 'Dipinjam', 'Selesai') AS status "
                + "FROM peminjaman p JOIN anggota a ON a.id_anggota=p.id_anggota "
                + "JOIN detail_peminjaman d ON d.id_pinjam=p.id_pinjam "
                + "JOIN buku b ON b.id_buku=d.id_buku "
                + "WHERE p.tgl_pinjam BETWEEN ? AND ? ORDER BY p.tgl_pinjam DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, from);
            ps.setObject(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                List<LoanReportRow> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(new LoanReportRow(rs.getString("no_transaksi"),
                            rs.getString("no_anggota"), rs.getString("nama"),
                            rs.getString("judul"), rs.getObject("tgl_pinjam", LocalDate.class),
                            rs.getObject("tgl_jatuh_tempo", LocalDate.class),
                            rs.getObject("tgl_kembali", LocalDate.class), rs.getString("status")));
                }
                return rows;
            }
        }
    }

    public List<FineReportRow> getFineReport() throws SQLException {
        String sql = "SELECT p.no_transaksi, a.no_anggota, a.nama, b.judul, "
                + "p.tgl_jatuh_tempo, d.tgl_kembali, d.denda, "
                + "GREATEST(0, DATEDIFF(COALESCE(d.tgl_kembali, CURDATE()), "
                + "p.tgl_jatuh_tempo)) AS telat "
                + "FROM peminjaman p JOIN anggota a ON a.id_anggota=p.id_anggota "
                + "JOIN detail_peminjaman d ON d.id_pinjam=p.id_pinjam "
                + "JOIN buku b ON b.id_buku=d.id_buku "
                + "WHERE (d.tgl_kembali IS NULL AND p.tgl_jatuh_tempo < CURDATE()) "
                + "OR d.denda > 0 ORDER BY p.tgl_jatuh_tempo";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<FineReportRow> rows = new ArrayList<>();
            while (rs.next()) {
                long late = rs.getLong("telat");
                int paid = rs.getInt("denda");
                rows.add(new FineReportRow(rs.getString("no_transaksi"),
                        rs.getString("no_anggota"), rs.getString("nama"),
                        rs.getString("judul"),
                        rs.getObject("tgl_jatuh_tempo", LocalDate.class), late,
                        paid == 0 ? Math.toIntExact(late * 1000) : paid,
                        rs.getObject("tgl_kembali", LocalDate.class) == null
                                ? "Estimasi" : "Dibayar"));
            }
            return rows;
        }
    }

    public List<BookReportRow> getBookReport(Integer categoryId) throws SQLException {
        String sql = "SELECT b.isbn, b.judul, k.nama_kategori, b.pengarang, b.stok "
                + "FROM buku b JOIN kategori k ON k.id_kategori=b.id_kategori "
                + "WHERE ? IS NULL OR b.id_kategori=? ORDER BY k.nama_kategori, b.judul";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (categoryId == null) {
                ps.setNull(1, java.sql.Types.INTEGER);
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(1, categoryId);
                ps.setInt(2, categoryId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<BookReportRow> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(new BookReportRow(rs.getString("isbn"), rs.getString("judul"),
                            rs.getString("nama_kategori"), rs.getString("pengarang"),
                            rs.getInt("stok")));
                }
                return rows;
            }
        }
    }

    private int count(String sql) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void rollback(Connection c, Exception cause) {
        try {
            c.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
        }
    }
}
