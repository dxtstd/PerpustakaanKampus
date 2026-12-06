package com.sekolah.perpustakaan;

import com.sekolah.perpustakaan.view.LoginFrame;
import java.awt.Insets;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Button.margin", new Insets(8, 14, 8, 14));
            UIManager.put("Table.rowHeight", 26);
        } catch (Exception ex) {
            System.err.println("Tidak dapat menggunakan tampilan sistem: " + ex.getMessage());
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
