package com.sekolah.perpustakaan.view;

import com.sekolah.perpustakaan.dao.PetugasDAO;
import com.sekolah.perpustakaan.model.Petugas;
import com.sekolah.perpustakaan.util.Session;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final PetugasDAO petugasDAO = new PetugasDAO();

    public LoginFrame() {
        super(UiUtil.title("Login Perpustakaan Sekolah"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 300);
        setLocationRelativeTo(null);

        JLabel heading = UiUtil.heading("Perpustakaan Sekolah");
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(UiUtil.sectionBorder("Masuk ke akun"));
        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);

        JButton loginButton = new JButton("Masuk");
        loginButton.addActionListener(event -> login());
        passwordField.addActionListener(event -> login());
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loginButton);
        bottom.add(buttonPanel, BorderLayout.CENTER);
        JLabel identity = new JLabel(UiUtil.STUDENT, SwingConstants.CENTER);
        identity.setFont(identity.getFont().deriveFont(12f));
        bottom.add(identity, BorderLayout.SOUTH);

        JPanel header = new JPanel(new BorderLayout());
        header.add(heading, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        UiUtil.applyWindowStyle(this);
        heading.setForeground(UiUtil.PRIMARY);
        form.setBackground(UiUtil.SURFACE);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.",
                    UiUtil.title("Login"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Petugas petugas = petugasDAO.login(username, password);
            if (petugas == null) {
                JOptionPane.showMessageDialog(this, "Username atau password salah.",
                        UiUtil.title("Login"), JOptionPane.ERROR_MESSAGE);
                return;
            }
            Session.setPetugas(petugas);
            dispose();
            new DashboardFrame().setVisible(true);
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal mengakses database: " + ex.getMessage());
        }
    }
}
