package com.srs.ui;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.Path2D;

/**
 * Pure Java2D crisp vector icons for the modern SaaS University Portal UI.
 */
public final class Icons {
    public enum Type {
        LOGO, USERS, BOOK, CLIPBOARD, FILE_TEXT, SETTINGS,
        PLUS, EDIT, TRASH, SEARCH, PDF, MOON, SUN, DATABASE
    }

    private Icons() {
    }

    public static Icon of(Type type, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                g2.setColor(color);
                float stroke = Math.max(1.5f, size / 11f);
                g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int s = size;
                switch (type) {
                    case USERS -> {
                        g2.drawOval(s / 4, s / 6, s / 3, s / 3);
                        g2.drawArc(s / 8, s / 2 + 1, s / 2 + 2, s / 2, 0, 180);
                        g2.drawOval(s * 5 / 8, s / 4, s / 4, s / 4);
                    }
                    case BOOK -> {
                        g2.drawRoundRect(s / 5, s / 6, s * 3 / 5, s * 2 / 3, 4, 4);
                        g2.drawLine(s / 3, s / 6, s / 3, s * 5 / 6);
                    }
                    case CLIPBOARD -> {
                        g2.drawRoundRect(s / 5, s / 5, s * 3 / 5, s * 2 / 3, 4, 4);
                        g2.drawRoundRect(s / 3, s / 8, s / 3, s / 7, 2, 2);
                        g2.drawLine(s / 3, s / 2, s * 2 / 3, s / 2);
                        g2.drawLine(s / 3, s * 2 / 3, s * 3 / 5, s * 2 / 3);
                    }
                    case FILE_TEXT -> {
                        g2.drawRoundRect(s / 5, s / 8, s * 3 / 5, s * 3 / 4, 4, 4);
                        g2.drawLine(s / 3, s * 2 / 5, s * 2 / 3, s * 2 / 5);
                        g2.drawLine(s / 3, s * 3 / 5, s * 2 / 3, s * 3 / 5);
                    }
                    case SETTINGS -> {
                        g2.drawOval(s / 3, s / 3, s / 3, s / 3);
                        for (int i = 0; i < 8; i++) {
                            double ang = i * Math.PI / 4.0;
                            int x1 = (int) (s / 2.0 + Math.cos(ang) * (s * 0.28));
                            int y1 = (int) (s / 2.0 + Math.sin(ang) * (s * 0.28));
                            int x2 = (int) (s / 2.0 + Math.cos(ang) * (s * 0.40));
                            int y2 = (int) (s / 2.0 + Math.sin(ang) * (s * 0.40));
                            g2.drawLine(x1, y1, x2, y2);
                        }
                    }
                    case PLUS -> {
                        g2.drawLine(s / 2, s / 4, s / 2, s * 3 / 4);
                        g2.drawLine(s / 4, s / 2, s * 3 / 4, s / 2);
                    }
                    case EDIT -> {
                        g2.drawLine(s / 4, s * 3 / 4, s * 3 / 4, s / 4);
                        g2.drawLine(s / 4, s * 3 / 4, s / 4, s * 5 / 8);
                        g2.drawLine(s / 4, s * 3 / 4, s * 3 / 8, s * 3 / 4);
                    }
                    case TRASH -> {
                        g2.drawLine(s / 5, s / 4, s * 4 / 5, s / 4);
                        g2.drawRect(s / 4, s / 4, s / 2, s * 7 / 12);
                        g2.drawLine(s * 3 / 8, s / 6, s * 5 / 8, s / 6);
                    }
                    case SEARCH -> {
                        g2.drawOval(s / 5, s / 5, s / 2, s / 2);
                        g2.drawLine(s * 3 / 5, s * 3 / 5, s * 4 / 5, s * 4 / 5);
                    }
                    case PDF -> {
                        g2.drawRoundRect(s / 5, s / 7, s * 3 / 5, s * 5 / 7, 4, 4);
                        g2.drawLine(s / 2, s / 3, s / 2, s * 2 / 3);
                        g2.drawLine(s / 3, s / 2, s / 2, s * 2 / 3);
                        g2.drawLine(s * 2 / 3, s / 2, s / 2, s * 2 / 3);
                    }
                    case MOON -> {
                        g2.drawArc(s / 5, s / 5, s * 3 / 5, s * 3 / 5, 45, 230);
                        g2.drawArc(s * 2 / 5, s / 5, s * 2 / 5, s * 2 / 5, 65, 190);
                    }
                    case SUN -> {
                        g2.drawOval(s / 3, s / 3, s / 3, s / 3);
                        g2.drawLine(s / 2, s / 8, s / 2, s / 5);
                        g2.drawLine(s / 2, s * 4 / 5, s / 2, s * 7 / 8);
                        g2.drawLine(s / 8, s / 2, s / 5, s / 2);
                        g2.drawLine(s * 4 / 5, s / 2, s * 7 / 8, s / 2);
                    }
                    case DATABASE -> {
                        g2.drawOval(s / 5, s / 6, s * 3 / 5, s / 4);
                        g2.drawLine(s / 5, s * 7 / 24, s / 5, s * 3 / 4);
                        g2.drawLine(s * 4 / 5, s * 7 / 24, s * 4 / 5, s * 3 / 4);
                        g2.drawArc(s / 5, s * 5 / 8, s * 3 / 5, s / 4, 180, 180);
                    }
                    case LOGO -> {
                        Path2D cap = new Path2D.Float();
                        cap.moveTo(s / 2.0, s / 5.0);
                        cap.lineTo(s * 0.88, s * 0.42);
                        cap.lineTo(s / 2.0, s * 0.64);
                        cap.lineTo(s * 0.12, s * 0.42);
                        cap.closePath();
                        g2.fill(cap);
                        g2.drawArc(s / 4, s * 5 / 9, s / 2, s / 4, 180, 180);
                    }
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
}
