package com.sekolah.perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.print.PrinterException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class CetakPreviewDialog extends JDialog {
    private final JEditorPane editor = new JEditorPane();

    public CetakPreviewDialog(JFrame owner, String documentTitle, String html) {
        super(owner, UiUtil.title("Pratinjau " + documentTitle), true);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(650, 540);
        setLocationRelativeTo(owner);
        UiUtil.applyWindowStyle(this);
        editor.setContentType("text/html");
        editor.setEditable(false);
        editor.setText(html);
        editor.setCaretPosition(0);
        editor.setPreferredSize(new Dimension(560, 440));

        JButton print = new JButton("Cetak");
        JButton close = new JButton("Tutup");
        print.addActionListener(event -> printDocument());
        close.addActionListener(event -> dispose());
        JPanel buttons = new JPanel();
        buttons.add(print);
        buttons.add(close);

        JScrollPane preview = new JScrollPane(editor);
        preview.setBorder(UiUtil.sectionBorder("Pratinjau Dokumen"));
        add(preview, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void printDocument() {
        try {
            editor.print();
        } catch (PrinterException ex) {
            UiUtil.error(this, "Gagal mencetak: " + ex.getMessage());
        }
    }
}
