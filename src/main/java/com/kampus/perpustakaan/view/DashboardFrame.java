package com.sekolah.perpustakaan.view;

import com.sekolah.perpustakaan.dao.AnggotaDAO;
import com.sekolah.perpustakaan.dao.BukuDAO;
import com.sekolah.perpustakaan.dao.PeminjamanDAO;
import com.sekolah.perpustakaan.util.Session;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DashboardFrame extends JFrame {
    private final JLabel totalBooks = new JLabel("-", SwingConstants.CENTER);
    private final JLabel activeMembers = new JLabel("-", SwingConstants.CENTER);
    private final JLabel borrowedBooks = new JLabel("-", SwingConstants.CENTER);
    private final JLabel overdueLoans = new JLabel("-", SwingConstants.CENTER);
    private final BukuDAO bukuDAO = new BukuDAO();
    private final AnggotaDAO anggotaDAO = new AnggotaDAO();
    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();

    public DashboardFrame() {
        super(UiUtil.title("Dashboard Perpustakaan Sekolah"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 500);
        setLocationRelativeTo(null);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        JLabel title = UiUtil.heading("Perpustakaan Sekolah");
        header.add(title);
        JLabel welcome = new JLabel(UiUtil.STUDENT + "  |  Petugas: "
                + Session.getPetugas().nama());
        welcome.setFont(welcome.getFont().deriveFont(14f));
        header.add(welcome);

        JPanel cards = new JPanel(new GridLayout(1, 4, 10, 10));
        cards.add(card("Total Judul Buku", totalBooks));
        cards.add(card("Anggota Aktif", activeMembers));
        cards.add(card("Buku Dipinjam", borrowedBooks));
        cards.add(card("Pinjaman Terlambat", overdueLoans));

        JPanel navigation = new JPanel(new GridLayout(2, 3, 10, 10));
        addNavigation(navigation, "Master Kategori", () -> new MasterKategoriFrame().setVisible(true));
        addNavigation(navigation, "Master Buku", () -> new MasterBukuFrame().setVisible(true));
        addNavigation(navigation, "Master Anggota", () -> new MasterAnggotaFrame().setVisible(true));
        addNavigation(navigation, "Peminjaman", () -> new PeminjamanFrame().setVisible(true));
        addNavigation(navigation, "Pengembalian", () -> new PengembalianFrame().setVisible(true));
        addNavigation(navigation, "Laporan", () -> new LaporanFrame().setVisible(true));
        JButton logout = new JButton("Logout");
        logout.addActionListener(event -> logout());
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        logoutPanel.add(logout);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.add(cards, BorderLayout.NORTH);
        content.add(navigation, BorderLayout.CENTER);
        content.add(logoutPanel, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        UiUtil.applyWindowStyle(this);
        header.setBackground(UiUtil.PRIMARY);
        header.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(UiUtil.PRIMARY_DARK),
                javax.swing.BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        title.setForeground(java.awt.Color.WHITE);
        welcome.setForeground(new java.awt.Color(226, 239, 239));
        for (int i = 0; i < cards.getComponentCount(); i++) {
            JPanel card = (JPanel) cards.getComponent(i);
            card.setBackground(UiUtil.SURFACE);
            card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(UiUtil.BORDER),
                    javax.swing.BorderFactory.createEmptyBorder(12, 8, 12, 8)));
            ((JLabel) card.getComponent(0)).setForeground(UiUtil.MUTED);
        }
        refreshSummary();
    }

    private JPanel card(String title, JLabel value) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(13f));
        panel.add(label, BorderLayout.NORTH);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 27f));
        value.setForeground(UiUtil.PRIMARY);
        panel.add(value, BorderLayout.CENTER);
        panel.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createEtchedBorder(),
                javax.swing.BorderFactory.createEmptyBorder(12, 8, 12, 8)));
        return panel;
    }

    private void addNavigation(JPanel panel, String label, Runnable action) {
        JButton button = new JButton(label);
        button.setFocusPainted(false);
        button.addActionListener(event -> action.run());
        panel.add(button);
    }

    private void refreshSummary() {
        try {
            totalBooks.setText(Integer.toString(bukuDAO.countTitles()));
            activeMembers.setText(Integer.toString(anggotaDAO.countActive()));
            borrowedBooks.setText(Integer.toString(peminjamanDAO.countBorrowedBooks()));
            overdueLoans.setText(Integer.toString(peminjamanDAO.countOverdueLoans()));
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal memuat ringkasan: " + ex.getMessage());
        }
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Keluar dari aplikasi?",
                UiUtil.title("Konfirmasi Logout"), JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION) {
            Session.clear();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
