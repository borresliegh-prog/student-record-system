package com.srs.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.Enumeration;

/**
 * Centralized University Portal UI Theme with bundled Poppins fonts,
 * smooth anti-aliasing, rounded buttons, and card containers.
 */
public final class Theme {
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);        // Deep University Navy
    public static final Color SIDEBAR_ACTIVE = new Color(30, 58, 138);   // Royal Indigo
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);     // Slate Hover
    public static final Color PAGE_BG = new Color(241, 245, 249);        // Soft Cool Gray
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(226, 232, 240);   // Subtle Divider
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    public static final Color PRIMARY_BTN = new Color(37, 99, 235);
    public static final Color PRIMARY_HOVER = new Color(29, 78, 216);
    public static final Color SECONDARY_BTN = new Color(71, 85, 105);
    public static final Color SECONDARY_HOVER = new Color(51, 65, 85);
    public static final Color DANGER_BTN = new Color(220, 38, 38);
    public static final Color DANGER_HOVER = new Color(185, 28, 28);
    public static final Color SUCCESS_BTN = new Color(5, 150, 105);
    public static final Color SUCCESS_HOVER = new Color(4, 120, 87);

    public static Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static Font FONT_MEDIUM = new Font("Segoe UI", Font.PLAIN, 13);
    public static Font FONT_SEMIBOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);

    private Theme() {
    }

    public static void init() {
        FONT_REGULAR = loadFont("resources/fonts/Poppins-Regular.ttf", 13f, Font.PLAIN);
        FONT_MEDIUM = loadFont("resources/fonts/Poppins-Medium.ttf", 13f, Font.PLAIN);
        FONT_SEMIBOLD = loadFont("resources/fonts/Poppins-SemiBold.ttf", 13f, Font.BOLD);
        FONT_BOLD = loadFont("resources/fonts/Poppins-Bold.ttf", 14f, Font.BOLD);
        FONT_TITLE = loadFont("resources/fonts/Poppins-Bold.ttf", 20f, Font.BOLD);
        FONT_SUBTITLE = loadFont("resources/fonts/Poppins-Regular.ttf", 12f, Font.PLAIN);

        // Apply globally to Swing UIManager defaults
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof Font) {
                UIManager.put(key, FONT_REGULAR);
            }
        }
        UIManager.put("TitledBorder.font", FONT_SEMIBOLD);
        UIManager.put("TitledBorder.titleColor", TEXT_PRIMARY);
    }

    private static Font loadFont(String path, float size, int fallbackStyle) {
        try {
            File file = new File(path);
            if (file.exists()) {
                Font f = Font.createFont(Font.TRUETYPE_FONT, file);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
                return f.deriveFont(size);
            }
        } catch (Exception ignored) {
        }
        return new Font("Segoe UI", fallbackStyle, Math.round(size));
    }

    public static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        Border line = new LineBorder(BORDER_COLOR, 1, true);
        Border pad = new EmptyBorder(14, 16, 14, 16);
        card.setBorder(new CompoundBorder(line, pad));
        return card;
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_REGULAR);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_MEDIUM);
        lbl.setForeground(new Color(51, 65, 85));
        return lbl;
    }

    public static void styleComboBox(JComboBox<String> combo) {
        combo.setFont(FONT_REGULAR);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
        combo.setBorder(new LineBorder(new Color(203, 213, 225), 1, true));
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 34));
        if (combo.isEditable() && combo.getEditor().getEditorComponent() instanceof JTextField editor) {
            editor.setFont(FONT_REGULAR);
            editor.setForeground(TEXT_PRIMARY);
            editor.setBackground(Color.WHITE);
            editor.setBorder(new EmptyBorder(4, 8, 4, 8));
        }
    }

    public static JButton createButton(String text, Color bg, Color hoverBg) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(hovered ? hoverBg : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_SEMIBOLD);
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(FONT_REGULAR);
        table.setRowHeight(32);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setGridColor(BORDER_COLOR);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SEMIBOLD);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(new Color(51, 65, 85));
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    c.setForeground(TEXT_PRIMARY);
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
        return table;
    }
}
