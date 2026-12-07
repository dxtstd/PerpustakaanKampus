package com.sekolah.perpustakaan.dao;

import com.sekolah.perpustakaan.config.DatabaseConnection;
import com.sekolah.perpustakaan.model.Anggota;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AnggotaDAO {
    public List<Anggota> findAll(String search) throws SQLException {
        String sql = "SELECT id_anggota, no_anggota, nama, jenis_kelamin, alamat, "
                + "no_hp, status, tgl_daftar FROM anggota "
                + "WHERE (? = '' OR no_anggota LIKE ? OR nama LIKE ?) ORDER BY nama";
        String keyword = search == null ? "" : search.trim();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, keyword);
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<Anggota> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(readMember(rs));
                }
                return rows;
            }
        }
    }

    public void save(Anggota member) throws SQLException {
        if (!member.noHp().matches("0\\d{9,12}")) {
            throw new IllegalArgumentException("Nomor HP harus diawali 0 dan berisi 10-13 digit.");
        }
        if (member.idAnggota() != 0) {
            String sql = "UPDATE anggota SET nama=?, jenis_kelamin=?, alamat=?, no_hp=?, status=? "
                    + "WHERE id_anggota=?";
            try (Connection c = DatabaseConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                bindMember(ps, member);
                ps.setInt(6, member.idAnggota());
                ps.executeUpdate();
            }
            return;
        }

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String temporaryNumber = "TMP-" + UUID.randomUUID();
                String insert = "INSERT INTO anggota "
                        + "(no_anggota, nama, jenis_kelamin, alamat, no_hp, status, tgl_daftar) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                int id;
                try (PreparedStatement ps = c.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, temporaryNumber);
                    ps.setString(2, member.nama().trim());
                    ps.setString(3, member.jenisKelamin());
                    ps.setString(4, member.alamat().trim());
                    ps.setString(5, member.noHp());
                    ps.setString(6, member.status());
                    ps.setObject(7, LocalDate.now());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("ID anggota baru tidak diberikan database.");
                        }
                        id = keys.getInt(1);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE anggota SET no_anggota=? WHERE id_anggota=?")) {
                    ps.setString(1, String.format("AGT093-%04d", id));
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                rollback(c, ex);
                throw ex;
            }
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM anggota WHERE id_anggota=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int countActive() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM anggota WHERE status='Aktif'");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void bindMember(PreparedStatement ps, Anggota member) throws SQLException {
        ps.setString(1, member.nama().trim());
        ps.setString(2, member.jenisKelamin());
        ps.setString(3, member.alamat().trim());
        ps.setString(4, member.noHp());
        ps.setString(5, member.status());
    }

    private Anggota readMember(ResultSet rs) throws SQLException {
        return new Anggota(rs.getInt("id_anggota"), rs.getString("no_anggota"),
                rs.getString("nama"), rs.getString("jenis_kelamin"),
                rs.getString("alamat"), rs.getString("no_hp"), rs.getString("status"),
                rs.getObject("tgl_daftar", LocalDate.class));
    }

    private void rollback(Connection c, Exception cause) {
        try {
            c.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
        }
    }
}
