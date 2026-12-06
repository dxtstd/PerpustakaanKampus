package com.sekolah.perpustakaan.dao;

import com.sekolah.perpustakaan.config.DatabaseConnection;
import com.sekolah.perpustakaan.model.Buku;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BukuDAO {
    public List<Buku> findAll(String search, Integer categoryId) throws SQLException {
        String sql = "SELECT b.id_buku, b.isbn, b.judul, b.pengarang, b.penerbit, "
                + "b.tahun, b.id_kategori, k.nama_kategori, b.stok "
                + "FROM buku b JOIN kategori k ON k.id_kategori = b.id_kategori "
                + "WHERE (? = '' OR b.judul LIKE ? OR b.pengarang LIKE ? OR b.isbn LIKE ?) "
                + "AND (? IS NULL OR b.id_kategori = ?) ORDER BY b.judul";
        String keyword = search == null ? "" : search.trim();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, keyword);
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");
            ps.setString(4, "%" + keyword + "%");
            if (categoryId == null) {
                ps.setNull(5, java.sql.Types.INTEGER);
                ps.setNull(6, java.sql.Types.INTEGER);
            } else {
                ps.setInt(5, categoryId);
                ps.setInt(6, categoryId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Buku> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(readBook(rs));
                }
                return rows;
            }
        }
    }

    public Buku findById(int id) throws SQLException {
        String sql = "SELECT b.id_buku, b.isbn, b.judul, b.pengarang, b.penerbit, "
                + "b.tahun, b.id_kategori, k.nama_kategori, b.stok "
                + "FROM buku b JOIN kategori k ON k.id_kategori = b.id_kategori WHERE b.id_buku = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? readBook(rs) : null;
            }
        }
    }

    public void save(Buku book) throws SQLException {
        String sql = book.idBuku() == 0
                ? "INSERT INTO buku (isbn, judul, pengarang, penerbit, tahun, id_kategori, stok) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)"
                : "UPDATE buku SET isbn=?, judul=?, pengarang=?, penerbit=?, tahun=?, "
                    + "id_kategori=?, stok=? WHERE id_buku=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, book.isbn().trim());
            ps.setString(2, book.judul().trim());
            ps.setString(3, book.pengarang().trim());
            ps.setString(4, book.penerbit().trim());
            ps.setInt(5, book.tahun());
            ps.setInt(6, book.idKategori());
            ps.setInt(7, book.stok());
            if (book.idBuku() != 0) {
                ps.setInt(8, book.idBuku());
            }
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM buku WHERE id_buku = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int countTitles() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM buku");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public int countCopies() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(stok), 0) FROM buku");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private Buku readBook(ResultSet rs) throws SQLException {
        return new Buku(rs.getInt("id_buku"), rs.getString("isbn"),
                rs.getString("judul"), rs.getString("pengarang"),
                rs.getString("penerbit"), rs.getInt("tahun"),
                rs.getInt("id_kategori"), rs.getString("nama_kategori"),
                rs.getInt("stok"));
    }
}
