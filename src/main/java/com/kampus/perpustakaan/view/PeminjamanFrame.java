package com.sekolah.perpustakaan.view;

import com.sekolah.perpustakaan.dao.AnggotaDAO;
import com.sekolah.perpustakaan.dao.BukuDAO;
import com.sekolah.perpustakaan.dao.PeminjamanDAO;
import com.sekolah.perpustakaan.model.Anggota;
import com.sekolah.perpustakaan.model.Buku;
import com.sekolah.perpustakaan.model.Petugas;
import com.sekolah.perpustakaan.util.Session;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class PeminjamanFrame extends JFrame {
    private record BookOption(Buku book) {
        @Override
        public String toString() {
            return book.judul() + " (stok " + book.stok() + ")";
        }
    }

    private final JComboBox<Anggota> memberCombo = new JComboBox<>();
    private final JComboBox<BookOption> bookCombo = new JComboBox<>();
    private final JLabel transactionLabel = new JLabel("PJM093-");
    private final JLabel dueDateLabel = new JLabel();
    private final DefaultTableModel model = UiUtil.tableModel("ID Buku", "ISBN", "Judul", "Pengarang");
    private final JTable table = new JTable(model);
    private final List<Buku> cart = new ArrayList<>();
    private final BukuDAO bukuDAO = new BukuDAO();
    private final AnggotaDAO anggotaDAO = new AnggotaDAO();
    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();

    public PeminjamanFrame() {
        super(UiUtil.title("Transaksi Peminjaman"));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(850, 530);
        setLocationRelativeTo(null);
        UiUtil.prepareTable(table);

        JPanel selection = new JPanel(new GridLayout(2, 1, 0, 2));
        selection.setBorder(UiUtil.sectionBorder("Data Peminjaman"));
        JPanel choices = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        choices.add(new JLabel("Anggota"));
        choices.add(memberCombo);
        choices.add(new JLabel("Buku"));
        choices.add(bookCombo);
        JButton addBook = new JButton("Tambah Buku");
        addBook.addActionListener(event -> addBook());
        choices.add(addBook);
        JPanel loanInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        loanInfo.add(new JLabel("No. Transaksi:"));
        loanInfo.add(transactionLabel);
        loanInfo.add(new JLabel("Jatuh tempo:"));
        loanInfo.add(dueDateLabel);
        selection.add(choices);
        selection.add(loanInfo);

        JButton removeBook = new JButton("Hapus dari Keranjang");
        JButton save = new JButton("Simpan Peminjaman");
        removeBook.addActionListener(event -> removeBook());
        save.addActionListener(event -> saveLoan());
        JPanel actions = new JPanel();
        actions.setBorder(UiUtil.sectionBorder("Aksi Transaksi"));
        actions.add(removeBook);
        actions.add(save);

        add(selection, BorderLayout.NORTH);
        JScrollPane cartScroll = new JScrollPane(table);
        cartScroll.setBorder(UiUtil.sectionBorder("Daftar Buku yang Dipinjam"));
        add(cartScroll, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        UiUtil.applyWindowStyle(this);
        loadOptions();
        updateDueDate();
        memberCombo.addActionListener(event -> updateDueDate());
    }

    private void loadOptions() {
        try {
            memberCombo.removeAllItems();
            for (Anggota member : anggotaDAO.findAll("")) {
                memberCombo.addItem(member);
            }
            bookCombo.removeAllItems();
            for (Buku book : bukuDAO.findAll("", null)) {
                if (book.stok() > 0) {
                    bookCombo.addItem(new BookOption(book));
                }
            }
            transactionLabel.setText(peminjamanDAO.getNextTransactionNumber());
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal memuat data transaksi: " + ex.getMessage());
        }
    }

    private void updateDueDate() {
        dueDateLabel.setText(LocalDate.now().plusDays(7).toString());
    }

    private void addBook() {
        BookOption option = (BookOption) bookCombo.getSelectedItem();
        if (option == null) {
            UiUtil.error(this, "Tidak ada buku dengan stok tersedia.");
            return;
        }
        if (cart.size() >= 3) {
            UiUtil.error(this, "Satu transaksi maksimal 3 buku.");
            return;
        }
        long alreadyAdded = cart.stream()
                .filter(book -> book.idBuku() == option.book().idBuku()).count();
        if (alreadyAdded >= option.book().stok()) {
            UiUtil.error(this, "Jumlah buku di keranjang melebihi stok tersedia.");
            return;
        }
        Buku book = option.book();
        cart.add(book);
        model.addRow(new Object[]{book.idBuku(), book.isbn(), book.judul(), book.pengarang()});
    }

    private void removeBook() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            UiUtil.error(this, "Pilih buku yang akan dihapus dari keranjang.");
            return;
        }
        int row = table.convertRowIndexToModel(selected);
        cart.remove(row);
        model.removeRow(row);
    }

    private void saveLoan() {
        Anggota member = (Anggota) memberCombo.getSelectedItem();
        if (member == null) {
            UiUtil.error(this, "Pilih anggota.");
            return;
        }
        if (cart.isEmpty()) {
            UiUtil.error(this, "Keranjang buku masih kosong.");
            return;
        }
        Petugas staff = Session.getPetugas();
        if (staff == null) {
            UiUtil.error(this, "Sesi petugas telah berakhir. Silakan login kembali.");
            return;
        }
        try {
            String transaction = peminjamanDAO.createLoan(member.idAnggota(), staff.idPetugas(),
                    cart.stream().map(Buku::idBuku).toList());
            String html = "<html><body style='font-family:sans-serif;padding:18px'>"
                    + "<h2>Bukti Peminjaman</h2><hr><p><b>No. Transaksi:</b> "
                    + UiUtil.escapeHtml(transaction) + "</p><p><b>Anggota:</b> "
                    + UiUtil.escapeHtml(member.noAnggota() + " - " + member.nama())
                    + "</p><p><b>Tanggal Pinjam:</b> " + LocalDate.now()
                    + "</p><p><b>Jatuh Tempo:</b> " + LocalDate.now().plusDays(7)
                    + "</p><ul>" + cart.stream().map(book -> "<li>"
                    + UiUtil.escapeHtml(book.judul()) + "</li>").reduce("", String::concat)
                    + "</ul><p>Petugas: " + UiUtil.escapeHtml(staff.nama())
                    + "</p></body></html>";
            if (javax.swing.JOptionPane.showConfirmDialog(this, "Peminjaman tersimpan. Cetak bukti?",
                    UiUtil.title("Cetak Bukti"), javax.swing.JOptionPane.YES_NO_OPTION)
                    == javax.swing.JOptionPane.YES_OPTION) {
                new CetakPreviewDialog(this, "Bukti Peminjaman", html).setVisible(true);
            }
            cart.clear();
            model.setRowCount(0);
            loadOptions();
        } catch (SQLException | IllegalArgumentException ex) {
            UiUtil.error(this, "Peminjaman gagal: " + ex.getMessage());
        }
    }
}
