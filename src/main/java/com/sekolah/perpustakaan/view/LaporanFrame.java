package com.sekolah.perpustakaan.view;

import com.sekolah.perpustakaan.dao.BukuDAO;
import com.sekolah.perpustakaan.dao.KategoriDAO;
import com.sekolah.perpustakaan.dao.PeminjamanDAO;
import com.sekolah.perpustakaan.dao.PeminjamanDAO.BookReportRow;
import com.sekolah.perpustakaan.dao.PeminjamanDAO.FineReportRow;
import com.sekolah.perpustakaan.dao.PeminjamanDAO.LoanReportRow;
import com.sekolah.perpustakaan.model.Kategori;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class LaporanFrame extends JFrame {
    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();
    private final BukuDAO bukuDAO = new BukuDAO();
    private final KategoriDAO kategoriDAO = new KategoriDAO();
    private final JTextField fromField = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField toField = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel loanModel = UiUtil.tableModel("No. Transaksi", "No. Anggota",
            "Nama Anggota", "Judul Buku", "Tgl Pinjam", "Jatuh Tempo", "Tgl Kembali", "Status");
    private final JTable loanTable = new JTable(loanModel);
    private final DefaultTableModel fineModel = UiUtil.tableModel("No. Transaksi", "No. Anggota",
            "Nama Anggota", "Judul Buku", "Jatuh Tempo", "Hari Terlambat", "Denda (Rp)", "Keterangan");
    private final JTable fineTable = new JTable(fineModel);
    private final DefaultTableModel bookModel = UiUtil.tableModel(
            "ISBN", "Judul", "Kategori", "Pengarang", "Stok");
    private final JTable bookTable = new JTable(bookModel);
    private final JComboBox<Object> categoryCombo = new JComboBox<>();
    private final JLabel stockSummary = new JLabel(" ");
    private final JLabel fineSummary = new JLabel(" ");

    public LaporanFrame() {
        super(UiUtil.title("Laporan Perpustakaan"));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 620);
        setLocationRelativeTo(null);
        UiUtil.applyWindowStyle(this);
        UiUtil.prepareTable(loanTable);
        UiUtil.prepareTable(fineTable);
        UiUtil.prepareTable(bookTable);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Laporan Peminjaman", loanTab());
        tabs.addTab("Keterlambatan & Denda", fineTab());
        tabs.addTab("Data Buku", bookTab());
        add(tabs, BorderLayout.CENTER);
        loadLoans();
        loadFines();
        loadCategories();
        loadBooks();
    }

    private JPanel loanTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 8, 8, 8));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.setBorder(UiUtil.sectionBorder("Filter Tanggal"));
        filter.add(new JLabel("Dari (yyyy-MM-dd)"));
        filter.add(fromField);
        filter.add(new JLabel("Sampai"));
        filter.add(toField);
        JButton filterButton = new JButton("Tampilkan");
        JButton print = new JButton("Cetak");
        filterButton.addActionListener(event -> loadLoans());
        print.addActionListener(event -> printTable(loanTable));
        filter.add(filterButton);
        filter.add(print);
        panel.add(filter, BorderLayout.NORTH);
        panel.add(new JScrollPane(loanTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel fineTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 8, 8, 8));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.setBorder(UiUtil.sectionBorder("Ringkasan Denda"));
        JButton refresh = new JButton("Muat Ulang");
        JButton print = new JButton("Cetak");
        refresh.addActionListener(event -> loadFines());
        print.addActionListener(event -> printTable(fineTable));
        controls.add(refresh);
        controls.add(print);
        controls.add(fineSummary);
        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(fineTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel bookTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 8, 8, 8));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.setBorder(UiUtil.sectionBorder("Filter dan Stok"));
        JButton filter = new JButton("Filter");
        JButton print = new JButton("Cetak");
        filter.addActionListener(event -> loadBooks());
        print.addActionListener(event -> printTable(bookTable));
        controls.add(new JLabel("Kategori"));
        controls.add(categoryCombo);
        controls.add(filter);
        controls.add(print);
        controls.add(stockSummary);
        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(bookTable), BorderLayout.CENTER);
        return panel;
    }

    private void loadLoans() {
        try {
            LocalDate from = LocalDate.parse(fromField.getText().trim());
            LocalDate to = LocalDate.parse(toField.getText().trim());
            if (from.isAfter(to)) {
                UiUtil.error(this, "Tanggal awal tidak boleh melewati tanggal akhir.");
                return;
            }
            loanModel.setRowCount(0);
            for (LoanReportRow row : peminjamanDAO.getLoanReport(from, to)) {
                loanModel.addRow(new Object[]{row.noTransaksi(), row.noAnggota(),
                        row.namaAnggota(), row.judul(), row.tglPinjam(), row.jatuhTempo(),
                        row.tglKembali() == null ? "-" : row.tglKembali(), row.status()});
            }
        } catch (java.time.format.DateTimeParseException ex) {
            UiUtil.error(this, "Format tanggal harus yyyy-MM-dd.");
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal memuat laporan peminjaman: " + ex.getMessage());
        }
    }

    private void loadFines() {
        try {
            fineModel.setRowCount(0);
            List<FineReportRow> rows = peminjamanDAO.getFineReport();
            long total = 0;
            for (FineReportRow row : rows) {
                total += row.denda();
                fineModel.addRow(new Object[]{row.noTransaksi(), row.noAnggota(),
                        row.namaAnggota(), row.judul(), row.jatuhTempo(), row.telat(),
                        row.denda(), row.keterangan()});
            }
            fineSummary.setText("Total estimasi/denda tercatat: Rp " + total);
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal memuat laporan denda: " + ex.getMessage());
        }
    }

    private void loadCategories() {
        try {
            categoryCombo.removeAllItems();
            categoryCombo.addItem("Semua kategori");
            for (Kategori category : kategoriDAO.findAll()) {
                categoryCombo.addItem(category);
            }
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal memuat kategori laporan: " + ex.getMessage());
        }
    }

    private void loadBooks() {
        try {
            Object selected = categoryCombo.getSelectedItem();
            Integer categoryId = selected instanceof Kategori category
                    ? category.idKategori() : null;
            bookModel.setRowCount(0);
            for (BookReportRow row : peminjamanDAO.getBookReport(categoryId)) {
                bookModel.addRow(new Object[]{row.isbn(), row.judul(),
                        row.kategori(), row.pengarang(), row.stok()});
            }
            stockSummary.setText("Judul: " + bukuDAO.countTitles()
                    + " | Total stok tersedia: " + bukuDAO.countCopies());
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal memuat laporan buku: " + ex.getMessage());
        }
    }

    private void printTable(JTable table) {
        try {
            table.print();
        } catch (PrinterException ex) {
            UiUtil.error(this, "Gagal mencetak laporan: " + ex.getMessage());
        }
    }
}
