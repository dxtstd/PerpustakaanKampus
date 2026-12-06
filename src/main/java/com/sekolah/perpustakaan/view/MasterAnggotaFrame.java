package com.sekolah.perpustakaan.view;

import com.sekolah.perpustakaan.dao.AnggotaDAO;
import com.sekolah.perpustakaan.model.Anggota;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

public class MasterAnggotaFrame extends JFrame {
    private final JTextField nameField = new JTextField();
    private final JComboBox<String> genderCombo = new JComboBox<>(
            new String[]{"Laki-laki", "Perempuan"});
    private final JTextArea addressField = new JTextArea(2, 20);
    private final JTextField phoneField = new JTextField();
    private final JComboBox<String> statusCombo = new JComboBox<>(
            new String[]{"Aktif", "Nonaktif"});
    private final JTextField searchField = new JTextField(18);
    private final DefaultTableModel model = UiUtil.tableModel(
            "ID", "No. Anggota", "Nama", "Jenis Kelamin", "Alamat", "No. HP", "Status", "Tgl Daftar");
    private final JTable table = new JTable(model);
    private final AnggotaDAO dao = new AnggotaDAO();

    public MasterAnggotaFrame() {
        super(UiUtil.title("Master Anggota"));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 620);
        setLocationRelativeTo(null);
        UiUtil.prepareTable(table);

        JPanel fields = new JPanel(new GridLayout(2, 6, 6, 6));
        fields.setBorder(UiUtil.sectionBorder("Informasi Anggota"));
        fields.add(new JLabel("Nama"));
        fields.add(nameField);
        fields.add(new JLabel("Jenis Kelamin"));
        fields.add(genderCombo);
        fields.add(new JLabel("No. HP (0xxxxxxxxx)"));
        fields.add(phoneField);
        fields.add(new JLabel("Alamat"));
        fields.add(new JScrollPane(addressField));
        fields.add(new JLabel("Status"));
        fields.add(statusCombo);
        fields.add(new JLabel("No. Anggota"));
        fields.add(new JLabel("Dibuat otomatis: AGT093-xxxx"));
        JButton save = new JButton("Simpan");
        JButton clear = new JButton("Baru");
        JButton delete = new JButton("Hapus");
        JButton printCard = new JButton("Cetak Kartu Anggota");
        JButton search = new JButton("Cari");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setBorder(UiUtil.sectionBorder("Aksi dan Pencarian"));
        actions.add(save);
        actions.add(clear);
        actions.add(delete);
        actions.add(printCard);
        actions.add(new JLabel("Cari nama/no anggota"));
        actions.add(searchField);
        actions.add(search);
        JPanel top = new JPanel(new BorderLayout());
        top.add(fields, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);

        save.addActionListener(event -> save());
        clear.addActionListener(event -> clearForm());
        delete.addActionListener(event -> delete());
        printCard.addActionListener(event -> printCard());
        search.addActionListener(event -> load());
        searchField.addActionListener(event -> load());
        table.getSelectionModel().addListSelectionListener(this::selectRow);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        UiUtil.applyWindowStyle(this);
        load();
    }

    private void load() {
        try {
            model.setRowCount(0);
            for (Anggota member : dao.findAll(searchField.getText())) {
                model.addRow(new Object[]{member.idAnggota(), member.noAnggota(),
                        member.nama(), member.jenisKelamin(), member.alamat(), member.noHp(),
                        member.status(), member.tglDaftar()});
            }
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal memuat anggota: " + ex.getMessage());
        }
    }

    private void save() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        if (name.isEmpty() || phone.isEmpty() || addressField.getText().trim().isEmpty()) {
            UiUtil.error(this, "Nama, alamat, dan nomor HP wajib diisi.");
            return;
        }
        if (!phone.matches("0\\d{9,12}")) {
            UiUtil.error(this, "Nomor HP harus diawali 0 dan berisi 10-13 digit.");
            return;
        }
        int selected = table.getSelectedRow();
        int id = selected < 0 ? 0
                : (int) model.getValueAt(table.convertRowIndexToModel(selected), 0);
        try {
            dao.save(new Anggota(id, "", name, genderCombo.getSelectedItem().toString(),
                    addressField.getText().trim(), phone, statusCombo.getSelectedItem().toString(), null));
            clearForm();
            load();
        } catch (SQLException | IllegalArgumentException ex) {
            UiUtil.error(this, "Gagal menyimpan anggota: " + ex.getMessage());
        }
    }

    private void delete() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            UiUtil.error(this, "Pilih anggota yang akan dihapus.");
            return;
        }
        if (!UiUtil.confirm(this, "Hapus anggota yang dipilih?")) {
            return;
        }
        int id = (int) model.getValueAt(table.convertRowIndexToModel(selected), 0);
        try {
            dao.delete(id);
            clearForm();
            load();
        } catch (SQLException ex) {
            UiUtil.error(this, "Gagal menghapus anggota: " + ex.getMessage());
        }
    }

    private void printCard() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            UiUtil.error(this, "Pilih anggota untuk mencetak kartu.");
            return;
        }
        int row = table.convertRowIndexToModel(selected);
        String html = "<html><body style='font-family:sans-serif;padding:18px'>"
                + "<h2>Kartu Anggota Perpustakaan Sekolah</h2><hr>"
                + "<p><b>No. Anggota:</b> " + UiUtil.escapeHtml(model.getValueAt(row, 1).toString()) + "</p>"
                + "<p><b>Nama:</b> " + UiUtil.escapeHtml(model.getValueAt(row, 2).toString()) + "</p>"
                + "<p><b>Jenis Kelamin:</b> " + UiUtil.escapeHtml(model.getValueAt(row, 3).toString()) + "</p>"
                + "<p><b>Status:</b> " + UiUtil.escapeHtml(model.getValueAt(row, 6).toString()) + "</p>"
                + "<p>" + UiUtil.STUDENT + "</p></body></html>";
        new CetakPreviewDialog(this, "Cetak Kartu Anggota", html).setVisible(true);
    }

    private void selectRow(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || table.getSelectedRow() < 0) {
            return;
        }
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        nameField.setText(model.getValueAt(row, 2).toString());
        genderCombo.setSelectedItem(model.getValueAt(row, 3).toString());
        addressField.setText(model.getValueAt(row, 4).toString());
        phoneField.setText(model.getValueAt(row, 5).toString());
        statusCombo.setSelectedItem(model.getValueAt(row, 6).toString());
    }

    private void clearForm() {
        table.clearSelection();
        nameField.setText("");
        genderCombo.setSelectedIndex(0);
        addressField.setText("");
        phoneField.setText("");
        statusCombo.setSelectedItem("Aktif");
    }
}
