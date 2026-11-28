package com.srs.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.io.File;
import java.util.Enumeration;

/**
 * Modern SaaS / Tailwind-shadcn inspired Swing UI theme with liquid glass cards,
 * bundled Poppins fonts, vector dropdown arrows, Framer-style hover animations,
 * and full Light / Dark mode support.
 */
public final class Theme {
    private static boolean darkMode = false;

    public static final Color SIDEBAR_BG = new Color(15, 23, 42);
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);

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

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static void setDarkMode(boolean dark) {
        darkMode = dark;
    }

    public static Color pageBg() {
        return darkMode ? new Color(9, 13, 22) : new Color(241, 245, 249);
    }

    public static Color pageBgAccent() {
        return darkMode ? new Color(17, 24, 39) : new Color(224, 231, 255);
    }

    public static Color cardBg() {
        return darkMode ? new Color(17, 24, 39) : Color.WHITE;
    }

    public static Color glassTopBg() {
        return darkMode ? new Color(30, 41, 59, 215) : new Color(255, 255, 255, 230);
    }

    public static Color glassBottomBg() {
        return darkMode ? new Color(15, 23, 42, 235) : new Color(248, 250, 252, 220);
    }

    public static Color topBarBg() {
        return darkMode ? new Color(15, 23, 42) : Color.WHITE;
    }

    public static Color borderColor() {
        return darkMode ? new Color(51, 65, 85) : new Color(226, 232, 240);
    }

    public static Color inputBorder() {
        return darkMode ? new Color(71, 85, 105) : new Color(203, 213, 225);
    }

    public static Color inputBg() {
        return darkMode ? new Color(30, 41, 59) : Color.WHITE;
    }

    public static Color textPrimary() {
        return darkMode ? new Color(248, 250, 252) : new Color(15, 23, 42);
    }

    public static Color textMuted() {
        return darkMode ? new Color(148, 163, 184) : new Color(100, 116, 139);
    }

    public static Color tableHeaderBg() {
        return darkMode ? new Color(30, 41, 59) : new Color(248, 250, 252);
    }

    public static Color tableAltRow() {
        return darkMode ? new Color(15, 23, 42) : new Color(248, 250, 252);
    }

    public static Color tableSelectBg() {
        return darkMode ? new Color(30, 58, 138) : new Color(219, 234, 254);
    }

    public static void init() {
        FONT_REGULAR = loadFont("resources/fonts/Poppins-Regular.ttf", 13f, Font.PLAIN);
        FONT_MEDIUM = loadFont("resources/fonts/Poppins-Medium.ttf", 13f, Font.PLAIN);
        FONT_SEMIBOLD = loadFont("resources/fonts/Poppins-SemiBold.ttf", 13f, Font.BOLD);
        FONT_BOLD = loadFont("resources/fonts/Poppins-Bold.ttf", 14f, Font.BOLD);
        FONT_TITLE = loadFont("resources/fonts/Poppins-Bold.ttf", 20f, Font.BOLD);
        FONT_SUBTITLE = loadFont("resources/fonts/Poppins-Regular.ttf", 12f, Font.PLAIN);

        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof Font) {
                UIManager.put(key, FONT_REGULAR);
            }
        }
        UIManager.put("Label.foreground", textPrimary());
        UIManager.put("Panel.background", pageBg());
        UIManager.put("ComboBox.background", inputBg());
        UIManager.put("ComboBox.foreground", textPrimary());
        UIManager.put("ComboBox.selectionBackground", PRIMARY_BTN);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("OptionPane.background", cardBg());
        UIManager.put("OptionPane.messageForeground", textPrimary());
        UIManager.put("ScrollPane.background", cardBg());
        UIManager.put("Viewport.background", cardBg());
        UIManager.put("TitledBorder.font", FONT_SEMIBOLD);
        UIManager.put("TitledBorder.titleColor", textPrimary());
        UIManager.put("ToolTip.background", SIDEBAR_BG);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", new CompoundBorder(
                new LineBorder(PRIMARY_BTN, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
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

    /**
     * Liquid-glass styled card container with subtle translucent gradient and crisp rim highlight.
     */
    public static JPanel createCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, glassTopBg(), 0, h, glassBottomBg());
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);

                // Subtle top liquid-glass rim highlight
                g2.setColor(darkMode ? new Color(255, 255, 255, 24) : new Color(255, 255, 255, 190));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 13, 13);

                // Outer border
                g2.setColor(borderColor());
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        return card;
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_REGULAR);
        field.setForeground(textPrimary());
        field.setCaretColor(textPrimary());
        field.setBackground(inputBg());
        field.setBorder(new CompoundBorder(
                new LineBorder(inputBorder(), 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_MEDIUM);
        lbl.setForeground(darkMode ? new Color(226, 232, 240) : new Color(51, 65, 85));
        return lbl;
    }

    public static void styleComboBox(JComboBox<String> combo) {
        combo.setFont(FONT_REGULAR);
        combo.setForeground(textPrimary());
        combo.setBackground(inputBg());
        combo.setBorder(new LineBorder(inputBorder(), 1, true));
        combo.setPreferredSize(new Dimension(Math.max(120, combo.getPreferredSize().width), 34));
        combo.setUI(new BasicComboBoxUI() {
            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(inputBg());
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
                ListCellRenderer<Object> renderer = comboBox.getRenderer();
                Component c = renderer.getListCellRendererComponent(
                        listBox, comboBox.getSelectedItem(), -1, false, false);
                c.setFont(comboBox.getFont());
                c.setForeground(textPrimary());
                c.setBackground(inputBg());
                boolean shouldValidate = c instanceof JPanel;
                currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, shouldValidate);
            }

            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(inputBg());
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        g2.setColor(textMuted());
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        Path2D p = new Path2D.Float();
                        p.moveTo(cx - 4, cy - 2);
                        p.lineTo(cx, cy + 3);
                        p.lineTo(cx + 4, cy - 2);
                        g2.draw(p);
                        g2.dispose();
                    }
                };
                arrow.setPreferredSize(new Dimension(28, 32));
                arrow.setBorder(new EmptyBorder(0, 0, 0, 4));
                arrow.setContentAreaFilled(false);
                arrow.setFocusPainted(false);
                arrow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                return arrow;
            }
        });
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(FONT_REGULAR);
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                if (isSelected) {
                    lbl.setBackground(PRIMARY_BTN);
                    lbl.setForeground(Color.WHITE);
                } else {
                    lbl.setBackground(inputBg());
                    lbl.setForeground(textPrimary());
                }
                return lbl;
            }
        });
        if (combo.isEditable() && combo.getEditor().getEditorComponent() instanceof JTextField editor) {
            editor.setFont(FONT_REGULAR);
            editor.setForeground(textPrimary());
            editor.setCaretColor(textPrimary());
            editor.setBackground(inputBg());
            editor.setBorder(new EmptyBorder(4, 10, 4, 4));
        }
    }

    public static JButton createButton(String text, Color bg, Color hoverBg) {
        return createButton(text, null, bg, hoverBg);
    }

    /**
     * Rounded button with optional crisp icon and smooth Framer-like hover color interpolation.
     */
    public static JButton createButton(String text, Icon icon, Color bg, Color hoverBg) {
        JButton btn = new JButton(text, icon) {
            private float hoverProgress = 0f;
            private boolean targetHover = false;
            private final Timer animTimer = new Timer(16, e -> {
                float step = 0.16f;
                if (targetHover && hoverProgress < 1f) {
                    hoverProgress = Math.min(1f, hoverProgress + step);
                    repaint();
                } else if (!targetHover && hoverProgress > 0f) {
                    hoverProgress = Math.max(0f, hoverProgress - step);
                    repaint();
                } else {
                    ((Timer) e.getSource()).stop();
                }
            });

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        targetHover = true;
                        if (!animTimer.isRunning()) animTimer.start();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        targetHover = false;
                        if (!animTimer.isRunning()) animTimer.start();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(lerpColor(bg, hoverBg, hoverProgress));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_SEMIBOLD);
        btn.setForeground(Color.WHITE);
        btn.setIconTextGap(7);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static Color lerpColor(Color c1, Color c2, float t) {
        int r = Math.round(c1.getRed() + (c2.getRed() - c1.getRed()) * t);
        int g = Math.round(c1.getGreen() + (c2.getGreen() - c1.getGreen()) * t);
        int b = Math.round(c1.getBlue() + (c2.getBlue() - c1.getBlue()) * t);
        return new Color(r, g, b);
    }

    public static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(FONT_REGULAR);
        table.setRowHeight(34);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setGridColor(borderColor());
        table.setBackground(cardBg());
        table.setForeground(textPrimary());
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(tableSelectBg());
        table.setSelectionForeground(textPrimary());

        // Custom TableHeader renderer so Dark Mode & Light Mode colors ALWAYS apply cleanly
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                lbl.setFont(FONT_SEMIBOLD);
                lbl.setBackground(tableHeaderBg());
                lbl.setForeground(darkMode ? new Color(241, 245, 249) : new Color(30, 41, 59));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, borderColor()),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                lbl.setFont(col == 0 ? FONT_SEMIBOLD : FONT_REGULAR);
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? cardBg() : tableAltRow());
                    lbl.setForeground(textPrimary());
                } else {
                    lbl.setBackground(tableSelectBg());
                    lbl.setForeground(textPrimary());
                }
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                return lbl;
            }
        });
        return table;
    }
}
