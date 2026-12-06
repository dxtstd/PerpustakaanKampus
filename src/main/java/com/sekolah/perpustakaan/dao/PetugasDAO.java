package com.sekolah.perpustakaan.dao;

import com.sekolah.perpustakaan.config.DatabaseConnection;
import com.sekolah.perpustakaan.model.Petugas;
import com.sekolah.perpustakaan.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PetugasDAO {
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id_petugas, nama, username, role, password_hash "
                + "FROM petugas WHERE username = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordUtil.matches(password, rs.getString("password_hash"))) {
                    return null;
                }
                return new Petugas(rs.getInt("id_petugas"), rs.getString("nama"),
                        rs.getString("username"), rs.getString("role"));
            }
        }
    }
}
