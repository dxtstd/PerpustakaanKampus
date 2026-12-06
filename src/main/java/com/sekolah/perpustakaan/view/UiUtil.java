package com.sekolah.perpustakaan.view;

import java.awt.Component;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.RootPaneContainer;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

final class UiUtil {
    static final String STUDENT = "25210093 - Ceria Debora Suoth";

    private UiUtil() {
    }

    static String title(String page) {
        return page + " - " + STUDENT;
    }

    static void applyWindowStyle(RootPaneContainer window) {
        JComponent content = (JComponent) window.getContentPane();
        content.setBorder(new EmptyBorder(16, 18, 16, 18));
        if (content.getLayout() instanceof BorderLayout layout) {
            layout.setHgap(12);
            layout.setVgap(12);
        }
    }

    static TitledBorder sectionBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(title);
        border.setTitleFont(border.getTitleFont().deriveFont(Font.BOLD));
        return border;
    }

    static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));
        return label;
    }

    static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    static void prepareTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(26);
        table.setIntercellSpacing(new java.awt.Dimension(8, 2));
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.getTableHeader().setReorderingAllowed(false);
    }

    static void error(Component owner, String message) {
        JOptionPane.showMessageDialog(owner, message, title("Kesalahan"),
                JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component owner, String message) {
        JOptionPane.showMessageDialog(owner, message, title("Informasi"),
                JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirm(Component owner, String message) {
        return JOptionPane.showConfirmDialog(owner, message, title("Konfirmasi"),
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
