package com.sekolah.perpustakaan.view;

import java.awt.Component;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.RootPaneContainer;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.text.JTextComponent;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

final class UiUtil {
    static final String STUDENT = "25210093 - Ceria Debora Suoth";
    static final Color PAGE = new Color(243, 247, 248);
    static final Color SURFACE = Color.WHITE;
    static final Color PRIMARY = new Color(35, 91, 99);
    static final Color PRIMARY_DARK = new Color(28, 73, 80);
    static final Color TEXT = new Color(37, 51, 61);
    static final Color MUTED = new Color(98, 115, 124);
    static final Color BORDER = new Color(216, 226, 229);
    private static final Color TABLE_HEADER = new Color(226, 237, 238);
    private static final Color SELECTED = new Color(222, 239, 238);
    private static final Color DANGER = new Color(248, 231, 231);
    private static final Color SECONDARY = new Color(232, 239, 241);
    private static final Color PRIMARY_BUTTON = new Color(222, 239, 238);

    private UiUtil() {
    }

    static String title(String page) {
        return page + " - " + STUDENT;
    }

    static void applyWindowStyle(RootPaneContainer window) {
        JComponent content = (JComponent) window.getContentPane();
        content.setBorder(new EmptyBorder(16, 18, 16, 18));
        content.setBackground(PAGE);
        if (content.getLayout() instanceof BorderLayout layout) {
            layout.setHgap(12);
            layout.setVgap(12);
        }
        styleComponents(content);
    }

    private static void styleComponents(Component component) {
        if (component instanceof JPanel panel) {
            panel.setBackground(PAGE);
        }
        if (component instanceof JLabel label) {
            label.setForeground(TEXT);
        }
        if (component instanceof JButton button) {
            styleButton(button);
        }
        if (component instanceof JTextComponent text) {
            text.setBackground(SURFACE);
            text.setForeground(TEXT);
            text.setCaretColor(PRIMARY);
            text.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BORDER), new EmptyBorder(5, 8, 5, 8)));
        }
        if (component instanceof JComboBox<?> combo) {
            combo.setBackground(SURFACE);
            combo.setForeground(TEXT);
        }
        if (component instanceof JTable table) {
            styleTable(table);
        }
        if (component instanceof JScrollPane scrollPane) {
            scrollPane.getViewport().setBackground(SURFACE);
        }
        if (component instanceof JTabbedPane tabs) {
            tabs.setBackground(PAGE);
            tabs.setForeground(TEXT);
        }
        if (component instanceof JComponent swingComponent
                && swingComponent.getBorder() instanceof TitledBorder border) {
            border.setTitleColor(PRIMARY);
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                styleComponents(child);
            }
        }
    }

    private static void styleButton(JButton button) {
        String text = button.getText() == null ? "" : button.getText();
        boolean danger = text.equalsIgnoreCase("Hapus");
        boolean secondary = text.equalsIgnoreCase("Baru")
                || text.equalsIgnoreCase("Tutup")
                || text.equalsIgnoreCase("Muat Ulang")
                || text.equalsIgnoreCase("Tampilkan Semua")
                || text.equalsIgnoreCase("Logout")
                || text.equalsIgnoreCase("Hapus dari Keranjang");
        Color background = danger ? DANGER : secondary ? SECONDARY : PRIMARY_BUTTON;
        button.setBackground(background);
        button.setForeground(danger ? new Color(135, 49, 49) : TEXT);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(danger ? new Color(232, 199, 199)
                        : secondary ? BORDER : PRIMARY),
                new EmptyBorder(7, 12, 7, 12)));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private static void styleTable(JTable table) {
        table.setBackground(SURFACE);
        table.setForeground(TEXT);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(TEXT);
        table.setGridColor(BORDER);
        table.getTableHeader().setBackground(TABLE_HEADER);
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setOpaque(true);
    }

    static TitledBorder sectionBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(title);
        border.setTitleFont(border.getTitleFont().deriveFont(Font.BOLD));
        border.setTitleColor(PRIMARY);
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
        styleTable(table);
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
