package com.sekolah.perpustakaan.dao;

import com.sekolah.perpustakaan.config.DatabaseConnection;
import com.sekolah.perpustakaan.model.Kategori;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KategoriDAO {
    public List<Kategori> findAll() throws SQLException {
        List<Kategori> rows = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id_kategori, nama_kategori FROM kategori ORDER BY nama_kategori");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Kategori(rs.getInt("id_kategori"), rs.getString("nama_kategori")));
            }
        }
        return rows;
    }

    public void save(Kategori kategori) throws SQLException {
        String sql = kategori.idKategori() == 0
                ? "INSERT INTO kategori (nama_kategori) VALUES (?)"
                : "UPDATE kategori SET nama_kategori = ? WHERE id_kategori = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kategori.namaKategori().trim());
            if (kategori.idKategori() != 0) {
                ps.setInt(2, kategori.idKategori());
            }
            ps.executeUpdate();
        }
    }

    public void delete(int idKategori) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM kategori WHERE id_kategori = ?")) {
            ps.setInt(1, idKategori);
            ps.executeUpdate();
        }
    }
}
