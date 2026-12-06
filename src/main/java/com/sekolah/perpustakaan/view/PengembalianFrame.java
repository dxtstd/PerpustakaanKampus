package com.sekolah.perpustakaan.view;

import com.sekolah.perpustakaan.dao.PeminjamanDAO;
import com.sekolah.perpustakaan.dao.PeminjamanDAO.LoanItem;
import com.sekolah.perpustakaan.dao.PeminjamanDAO.ReturnResult;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class PengembalianFrame extends JFrame {
    private final JTextField searchField = new JTextField(22);
    private final DefaultTableModel model = UiUtil.tableModel("ID Detail", "ID Pinjam",
            "No. Transaksi", "No. Anggota", "Nama", "Judul Buku", "Tgl Pinjam", "Jatuh Tempo");
    private final JTable table = new JTable(model);
    private final PeminjamanDAO dao = new PeminjamanDAO();

    public PengembalianFrame() {
        super(UiUtil.title("Transaksi Pengembalian"));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1050, 520);
        setLocationRelativeTo(null);
        UiUtil.prepareTable(table);

        JButton search = new JButton("Cari");
        JButton refresh = new JButton("Tampilkan Semua");
        JButton returnBook = new JButton("Proses Pengembalian");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBorder(UiUtil.sectionBorder("Cari Pinjaman"));
        top.add(new JLabel("No. transaksi / no. anggota"));
        top.add(searchField);
        top.add(search);
        top.add(refresh);
        top.add(returnBook);
        search.addActionListener(event -> load());
        searchField.addActionListener(event -> load());
        refresh.addActionListener(event -> {
            searchField.setText("");
            load();
        });
        returnBook.addActionListener(event -> returnBook());

        add(top, BorderLayout.NORTH);
        JScrollPane results = new JScrollPane(table);
        results.setBorder(UiUtil.sectionBorder("Buku yang Belum Dikembalikan"));
        add(results, BorderLayout.CENTER);
        UiUtil.applyWindowStyle(this);
        load();
    }

    private void load() {
        try {
            model.setRowCount(0);
            for (LoanItem item : dao.findUnreturned(searchField.getText())) {
                model.addRow(new Object[]{item.idDetail(), item.idPinjam(),
                        item.noTransaksi(), item.noAnggota(), item.namaAnggota(),
                        item.judul(), item.tglPinjam(), item.jatuhTempo()});
            }
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal memuat pinjaman: " + ex.getMessage());
        }
    }

    private void returnBook() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            UiUtil.error(this, "Pilih buku yang akan dikembalikan.");
            return;
        }
        int row = table.convertRowIndexToModel(selected);
        int detailId = (int) model.getValueAt(row, 0);
        try {
            ReturnResult result = dao.returnBook(detailId);
            String html = "<html><body style='font-family:sans-serif;padding:18px'>"
                    + "<h2>Bukti Pengembalian</h2><hr><p><b>No. Transaksi:</b> "
                    + UiUtil.escapeHtml(result.noTransaksi()) + "</p><p><b>Anggota:</b> "
                    + UiUtil.escapeHtml(result.namaAnggota()) + "</p><p><b>Buku:</b> "
                    + UiUtil.escapeHtml(result.judul()) + "</p><p><b>Jatuh Tempo:</b> "
                    + result.jatuhTempo() + "</p><p><b>Tanggal Kembali:</b> "
                    + result.tglKembali() + "</p><p><b>Hari Terlambat:</b> "
                    + result.hariTerlambat() + "</p><p><b>Denda:</b> Rp "
                    + result.denda() + "</p></body></html>";
            if (javax.swing.JOptionPane.showConfirmDialog(this,
                    "Pengembalian tersimpan. Cetak bukti?",
                    UiUtil.title("Cetak Bukti"), javax.swing.JOptionPane.YES_NO_OPTION)
                    == javax.swing.JOptionPane.YES_OPTION) {
                new CetakPreviewDialog(this, "Bukti Pengembalian", html).setVisible(true);
            }
            load();
        } catch (SQLException | IllegalArgumentException | ArithmeticException ex) {
            UiUtil.error(this, "Pengembalian gagal: " + ex.getMessage());
        }
    }
}
