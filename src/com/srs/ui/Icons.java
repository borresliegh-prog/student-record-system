package com.srs.ui;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Crisp Java2D modern SaaS vector icons (Lucide/Heroicons style).
 */
public final class Icons {
    public enum Type {
        LOGO, USERS, BOOK, CLIPBOARD, FILE_TEXT, SETTINGS, SHIELD,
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
                float sw = Math.max(1.6f, size / 10.5f);
                g2.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                double s = size;
                switch (type) {
                    case USERS -> {
                        // Primary person head + shoulders
                        g2.drawOval((int) (s * 0.22), (int) (s * 0.16), (int) (s * 0.28), (int) (s * 0.28));
                        g2.draw(new Arc2D.Double(s * 0.10, s * 0.54, s * 0.52, s * 0.42, 0, 180, Arc2D.OPEN));
                        // Secondary person
                        g2.draw(new Arc2D.Double(s * 0.56, s * 0.18, s * 0.22, s * 0.24, -60, 160, Arc2D.OPEN));
                        g2.draw(new Arc2D.Double(s * 0.62, s * 0.56, s * 0.26, s * 0.34, 0, 110, Arc2D.OPEN));
                    }
                    case BOOK -> {
                        // Open modern book
                        Path2D left = new Path2D.Double();
                        left.moveTo(s * 0.50, s * 0.26);
                        left.quadTo(s * 0.30, s * 0.16, s * 0.12, s * 0.22);
                        left.lineTo(s * 0.12, s * 0.78);
                        left.quadTo(s * 0.30, s * 0.72, s * 0.50, s * 0.82);
                        left.closePath();
                        g2.draw(left);

                        Path2D right = new Path2D.Double();
                        right.moveTo(s * 0.50, s * 0.26);
                        right.quadTo(s * 0.70, s * 0.16, s * 0.88, s * 0.22);
                        right.lineTo(s * 0.88, s * 0.78);
                        right.quadTo(s * 0.70, s * 0.72, s * 0.50, s * 0.82);
                        right.closePath();
                        g2.draw(right);
                    }
                    case CLIPBOARD -> {
                        g2.draw(new RoundRectangle2D.Double(s * 0.20, s * 0.20, s * 0.60, s * 0.68, 4, 4));
                        g2.draw(new RoundRectangle2D.Double(s * 0.36, s * 0.11, s * 0.28, s * 0.14, 3, 3));
                        // Checkmark inside clipboard
                        Path2D chk = new Path2D.Double();
                        chk.moveTo(s * 0.34, s * 0.54);
                        chk.lineTo(s * 0.46, s * 0.66);
                        chk.lineTo(s * 0.68, s * 0.42);
                        g2.draw(chk);
                    }
                    case FILE_TEXT -> {
                        Path2D doc = new Path2D.Double();
                        doc.moveTo(s * 0.22, s * 0.12);
                        doc.lineTo(s * 0.60, s * 0.12);
                        doc.lineTo(s * 0.78, s * 0.30);
                        doc.lineTo(s * 0.78, s * 0.88);
                        doc.lineTo(s * 0.22, s * 0.88);
                        doc.closePath();
                        g2.draw(doc);
                        g2.drawLine((int) (s * 0.60), (int) (s * 0.12), (int) (s * 0.60), (int) (s * 0.30));
                        g2.drawLine((int) (s * 0.60), (int) (s * 0.30), (int) (s * 0.78), (int) (s * 0.30));
                        g2.drawLine((int) (s * 0.34), (int) (s * 0.50), (int) (s * 0.66), (int) (s * 0.50));
                        g2.drawLine((int) (s * 0.34), (int) (s * 0.66), (int) (s * 0.60), (int) (s * 0.66));
                    }
                    case SETTINGS -> {
                        g2.drawOval((int) (s * 0.34), (int) (s * 0.34), (int) (s * 0.32), (int) (s * 0.32));
                        for (int i = 0; i < 8; i++) {
                            double ang = i * Math.PI / 4.0;
                            int x1 = (int) Math.round(s * 0.5 + Math.cos(ang) * (s * 0.27));
                            int y1 = (int) Math.round(s * 0.5 + Math.sin(ang) * (s * 0.27));
                            int x2 = (int) Math.round(s * 0.5 + Math.cos(ang) * (s * 0.40));
                            int y2 = (int) Math.round(s * 0.5 + Math.sin(ang) * (s * 0.40));
                            g2.drawLine(x1, y1, x2, y2);
                        }
                    }
                    case SHIELD -> {
                        Path2D sh = new Path2D.Double();
                        sh.moveTo(s * 0.50, s * 0.12);
                        sh.lineTo(s * 0.82, s * 0.24);
                        sh.lineTo(s * 0.82, s * 0.52);
                        sh.quadTo(s * 0.82, s * 0.76, s * 0.50, s * 0.88);
                        sh.quadTo(s * 0.18, s * 0.76, s * 0.18, s * 0.52);
                        sh.lineTo(s * 0.18, s * 0.24);
                        sh.closePath();
                        g2.draw(sh);
                    }
                    case PLUS -> {
                        g2.drawLine((int) (s * 0.5), (int) (s * 0.22), (int) (s * 0.5), (int) (s * 0.78));
                        g2.drawLine((int) (s * 0.22), (int) (s * 0.5), (int) (s * 0.78), (int) (s * 0.5));
                    }
                    case EDIT -> {
                        Path2D pen = new Path2D.Double();
                        pen.moveTo(s * 0.20, s * 0.80);
                        pen.lineTo(s * 0.26, s * 0.58);
                        pen.lineTo(s * 0.70, s * 0.14);
                        pen.lineTo(s * 0.86, s * 0.30);
                        pen.lineTo(s * 0.42, s * 0.74);
                        pen.closePath();
                        g2.draw(pen);
                    }
                    case TRASH -> {
                        g2.drawLine((int) (s * 0.18), (int) (s * 0.26), (int) (s * 0.82), (int) (s * 0.26));
                        g2.draw(new RoundRectangle2D.Double(s * 0.26, s * 0.26, s * 0.48, s * 0.58, 3, 3));
                        g2.drawLine((int) (s * 0.38), (int) (s * 0.15), (int) (s * 0.62), (int) (s * 0.15));
                    }
                    case SEARCH -> {
                        g2.drawOval((int) (s * 0.16), (int) (s * 0.16), (int) (s * 0.50), (int) (s * 0.50));
                        g2.drawLine((int) (s * 0.60), (int) (s * 0.60), (int) (s * 0.84), (int) (s * 0.84));
                    }
                    case PDF -> {
                        g2.draw(new RoundRectangle2D.Double(s * 0.20, s * 0.14, s * 0.60, s * 0.72, 4, 4));
                        g2.drawLine((int) (s * 0.50), (int) (s * 0.32), (int) (s * 0.50), (int) (s * 0.66));
                        g2.drawLine((int) (s * 0.36), (int) (s * 0.52), (int) (s * 0.50), (int) (s * 0.66));
                        g2.drawLine((int) (s * 0.64), (int) (s * 0.52), (int) (s * 0.50), (int) (s * 0.66));
                    }
                    case MOON -> {
                        g2.draw(new Arc2D.Double(s * 0.20, s * 0.20, s * 0.60, s * 0.60, 40, 230, Arc2D.OPEN));
                        g2.draw(new Arc2D.Double(s * 0.36, s * 0.18, s * 0.44, s * 0.44, 65, 190, Arc2D.OPEN));
                    }
                    case SUN -> {
                        g2.drawOval((int) (s * 0.32), (int) (s * 0.32), (int) (s * 0.36), (int) (s * 0.36));
                        g2.drawLine((int) (s * 0.50), (int) (s * 0.12), (int) (s * 0.50), (int) (s * 0.20));
                        g2.drawLine((int) (s * 0.50), (int) (s * 0.80), (int) (s * 0.50), (int) (s * 0.88));
                        g2.drawLine((int) (s * 0.12), (int) (s * 0.50), (int) (s * 0.20), (int) (s * 0.50));
                        g2.drawLine((int) (s * 0.80), (int) (s * 0.50), (int) (s * 0.88), (int) (s * 0.50));
                    }
                    case DATABASE -> {
                        g2.drawOval((int) (s * 0.20), (int) (s * 0.16), (int) (s * 0.60), (int) (s * 0.22));
                        g2.drawLine((int) (s * 0.20), (int) (s * 0.27), (int) (s * 0.20), (int) (s * 0.74));
                        g2.drawLine((int) (s * 0.80), (int) (s * 0.27), (int) (s * 0.80), (int) (s * 0.74));
                        g2.draw(new Arc2D.Double(s * 0.20, s * 0.62, s * 0.60, s * 0.22, 180, 180, Arc2D.OPEN));
                    }
                    case LOGO -> {
                        Path2D cap = new Path2D.Double();
                        cap.moveTo(s * 0.50, s * 0.20);
                        cap.lineTo(s * 0.88, s * 0.42);
                        cap.lineTo(s * 0.50, s * 0.64);
                        cap.lineTo(s * 0.12, s * 0.42);
                        cap.closePath();
                        g2.fill(cap);
                        g2.draw(new Arc2D.Double(s * 0.26, s * 0.54, s * 0.48, s * 0.24, 180, 180, Arc2D.OPEN));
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
