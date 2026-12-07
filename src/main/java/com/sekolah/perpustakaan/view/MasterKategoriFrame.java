package com.sekolah.perpustakaan.view;

import com.sekolah.perpustakaan.dao.KategoriDAO;
import com.sekolah.perpustakaan.model.Kategori;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

public class MasterKategoriFrame extends JFrame {
    private final JTextField nameField = new JTextField(22);
    private final DefaultTableModel model = UiUtil.tableModel("ID", "Nama Kategori");
    private final JTable table = new JTable(model);
    private final KategoriDAO dao = new KategoriDAO();

    public MasterKategoriFrame() {
        super(UiUtil.title("Master Kategori"));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(540, 420);
        setLocationRelativeTo(null);
        UiUtil.prepareTable(table);

        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.setBorder(UiUtil.sectionBorder("Informasi Kategori"));
        JPanel input = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        input.add(new JLabel("Nama kategori"));
        input.add(nameField);
        JButton save = new JButton("Simpan");
        JButton clear = new JButton("Baru");
        JButton delete = new JButton("Hapus");
        JButton refresh = new JButton("Muat Ulang");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.add(save);
        actions.add(clear);
        actions.add(delete);
        actions.add(refresh);
        form.add(input, BorderLayout.NORTH);
        form.add(actions, BorderLayout.SOUTH);
        save.addActionListener(event -> save());
        clear.addActionListener(event -> clearForm());
        delete.addActionListener(event -> delete());
        refresh.addActionListener(event -> load());
        table.getSelectionModel().addListSelectionListener(this::selectRow);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        UiUtil.applyWindowStyle(this);
        load();
    }

    private void load() {
        try {
            model.setRowCount(0);
            for (Kategori category : dao.findAll()) {
                model.addRow(new Object[]{category.idKategori(), category.namaKategori()});
            }
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal memuat kategori: " + ex.getMessage());
        }
    }

    private void save() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            UiUtil.error(this, "Nama kategori wajib diisi.");
            return;
        }
        int selected = table.getSelectedRow();
        int id = selected < 0 ? 0 : (int) model.getValueAt(table.convertRowIndexToModel(selected), 0);
        try {
            dao.save(new Kategori(id, name));
            clearForm();
            load();
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal menyimpan kategori: " + ex.getMessage());
        }
    }

    private void delete() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            UiUtil.error(this, "Pilih kategori yang akan dihapus.");
            return;
        }
        if (!UiUtil.confirm(this, "Hapus kategori yang dipilih? Kategori yang digunakan buku tidak dapat dihapus.")) {
            return;
        }
        int id = (int) model.getValueAt(table.convertRowIndexToModel(selected), 0);
        try {
            dao.delete(id);
            clearForm();
            load();
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal menghapus kategori: " + ex.getMessage());
        }
    }

    private void selectRow(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || table.getSelectedRow() < 0) {
            return;
        }
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        nameField.setText(model.getValueAt(row, 1).toString());
    }

    private void clearForm() {
        table.clearSelection();
        nameField.setText("");
    }
}
