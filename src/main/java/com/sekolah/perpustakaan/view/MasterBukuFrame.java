package com.sekolah.perpustakaan.view;

import com.sekolah.perpustakaan.dao.BukuDAO;
import com.sekolah.perpustakaan.dao.KategoriDAO;
import com.sekolah.perpustakaan.model.Buku;
import com.sekolah.perpustakaan.model.Kategori;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

public class MasterBukuFrame extends JFrame {
    private final JTextField isbnField = new JTextField();
    private final JTextField titleField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField publisherField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JTextField stockField = new JTextField();
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<Kategori> categoryCombo = new JComboBox<>();
    private final DefaultTableModel model = UiUtil.tableModel(
            "ID", "ISBN", "Judul", "Pengarang", "Penerbit", "Tahun", "Kategori", "Stok");
    private final JTable table = new JTable(model);
    private final BukuDAO bukuDAO = new BukuDAO();
    private final KategoriDAO kategoriDAO = new KategoriDAO();

    public MasterBukuFrame() {
        super(UiUtil.title("Master Buku"));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1050, 620);
        setLocationRelativeTo(null);
        UiUtil.applyWindowStyle(this);
        UiUtil.prepareTable(table);

        JPanel fields = new JPanel(new GridLayout(3, 6, 6, 6));
        fields.setBorder(UiUtil.sectionBorder("Informasi Buku"));
        fields.add(new JLabel("ISBN"));
        fields.add(isbnField);
        fields.add(new JLabel("Judul"));
        fields.add(titleField);
        fields.add(new JLabel("Pengarang"));
        fields.add(authorField);
        fields.add(new JLabel("Penerbit"));
        fields.add(publisherField);
        fields.add(new JLabel("Tahun (4 digit)"));
        fields.add(yearField);
        fields.add(new JLabel("Stok"));
        fields.add(stockField);
        fields.add(new JLabel("Kategori"));
        fields.add(categoryCombo);
        JButton quickCategory = new JButton("+ Kategori");
        quickCategory.addActionListener(event -> quickAddCategory());
        fields.add(quickCategory);
        fields.add(new JLabel());

        JButton save = new JButton("Simpan");
        JButton clear = new JButton("Baru");
        JButton delete = new JButton("Hapus");
        JButton search = new JButton("Cari");
        JButton refresh = new JButton("Muat Ulang");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setBorder(UiUtil.sectionBorder("Aksi dan Pencarian"));
        actions.add(save);
        actions.add(clear);
        actions.add(delete);
        actions.add(new JLabel("Cari judul/pengarang/ISBN"));
        actions.add(searchField);
        actions.add(search);
        actions.add(refresh);
        JPanel top = new JPanel(new BorderLayout());
        top.add(fields, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);

        save.addActionListener(event -> save());
        clear.addActionListener(event -> clearForm());
        delete.addActionListener(event -> delete());
        search.addActionListener(event -> loadBooks());
        searchField.addActionListener(event -> loadBooks());
        refresh.addActionListener(event -> loadBooks());
        table.getSelectionModel().addListSelectionListener(this::selectRow);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadCategories();
        loadBooks();
    }

    private void loadCategories() {
        try {
            categoryCombo.removeAllItems();
            for (Kategori category : kategoriDAO.findAll()) {
                categoryCombo.addItem(category);
            }
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal memuat kategori: " + ex.getMessage());
        }
    }

    private void loadBooks() {
        try {
            model.setRowCount(0);
            for (Buku book : bukuDAO.findAll(searchField.getText(), null)) {
                model.addRow(new Object[]{book.idBuku(), book.isbn(), book.judul(),
                        book.pengarang(), book.penerbit(), book.tahun(),
                        book.namaKategori(), book.stok()});
            }
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal memuat buku: " + ex.getMessage());
        }
    }

    private void save() {
        Kategori category = (Kategori) categoryCombo.getSelectedItem();
        if (category == null) {
            UiUtil.error(this, "Tambahkan kategori terlebih dahulu.");
            return;
        }
        String isbn = isbnField.getText().trim();
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String publisher = publisherField.getText().trim();
        String yearText = yearField.getText().trim();
        String stockText = stockField.getText().trim();
        if (isbn.isEmpty() || title.isEmpty() || author.isEmpty() || publisher.isEmpty()
                || !yearText.matches("\\d{4}") || stockText.isEmpty()) {
            UiUtil.error(this, "Lengkapi data buku; tahun harus tepat 4 digit.");
            return;
        }
        int year;
        int stock;
        try {
            year = Integer.parseInt(yearText);
            stock = Integer.parseInt(stockText);
            if (stock < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            UiUtil.error(this, "Tahun dan stok harus angka yang valid; stok minimal 0.");
            return;
        }
        int selected = table.getSelectedRow();
        int id = selected < 0 ? 0
                : (int) model.getValueAt(table.convertRowIndexToModel(selected), 0);
        try {
            bukuDAO.save(new Buku(id, isbn, title, author, publisher, year,
                    category.idKategori(), category.namaKategori(), stock));
            clearForm();
            loadBooks();
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal menyimpan buku: " + ex.getMessage());
        }
    }

    private void quickAddCategory() {
        String name = JOptionPane.showInputDialog(this, "Nama kategori baru:",
                UiUtil.title("Tambah Kategori"), JOptionPane.QUESTION_MESSAGE);
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        try {
            kategoriDAO.save(new Kategori(0, name.trim()));
            loadCategories();
            for (int i = 0; i < categoryCombo.getItemCount(); i++) {
                if (categoryCombo.getItemAt(i).namaKategori().equalsIgnoreCase(name.trim())) {
                    categoryCombo.setSelectedIndex(i);
                    break;
                }
            }
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal menambahkan kategori: " + ex.getMessage());
        }
    }

    private void delete() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            UiUtil.error(this, "Pilih buku yang akan dihapus.");
            return;
        }
        if (!UiUtil.confirm(this, "Hapus buku yang dipilih?")) {
            return;
        }
        int id = (int) model.getValueAt(table.convertRowIndexToModel(selected), 0);
        try {
            bukuDAO.delete(id);
            clearForm();
            loadBooks();
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal menghapus buku: " + ex.getMessage());
        }
    }

    private void selectRow(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || table.getSelectedRow() < 0) {
            return;
        }
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        isbnField.setText(model.getValueAt(row, 1).toString());
        titleField.setText(model.getValueAt(row, 2).toString());
        authorField.setText(model.getValueAt(row, 3).toString());
        publisherField.setText(model.getValueAt(row, 4).toString());
        yearField.setText(model.getValueAt(row, 5).toString());
        stockField.setText(model.getValueAt(row, 7).toString());
        String categoryName = model.getValueAt(row, 6).toString();
        for (int i = 0; i < categoryCombo.getItemCount(); i++) {
            if (categoryCombo.getItemAt(i).namaKategori().equals(categoryName)) {
                categoryCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void clearForm() {
        table.clearSelection();
        isbnField.setText("");
        titleField.setText("");
        authorField.setText("");
        publisherField.setText("");
        yearField.setText("");
        stockField.setText("");
    }
}
