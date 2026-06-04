package threadit;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;

public class Theme {

    // ── COLORS ────────────────────────────────────────────────────
    public static final Color BG       = new Color(0x0d, 0x0d, 0x0f);
    public static final Color BG2      = new Color(0x14, 0x14, 0x17);
    public static final Color BG3      = new Color(0x1c, 0x1c, 0x21);
    public static final Color BORDER   = new Color(255, 255, 255, 20);
    public static final Color BORDER2  = new Color(255, 255, 255, 35);
    public static final Color TEXT      = new Color(0xf0, 0xed, 0xe8);
    public static final Color TEXT2     = new Color(0x9b, 0x98, 0x95);
    public static final Color TEXT3     = new Color(0x5e, 0x5c, 0x5a);
    public static final Color ACCENT    = new Color(0xe8, 0x52, 0x2a);
    public static final Color ACCENT2   = new Color(0xff, 0x6b, 0x3d);
    public static final Color UP        = new Color(0xe8, 0x52, 0x2a);
    public static final Color DOWN      = new Color(0x6b, 0x7e, 0xe8);
    public static final Color GREEN     = new Color(0x3b, 0xbf, 0x7e);
    public static final Color GREEN_BG  = new Color(59, 191, 126, 30);
    public static final Color ERROR_COL = new Color(0xe8, 0x6b, 0x6b);

    // ── FONTS ─────────────────────────────────────────────────────
    public static Font HEAD(float size)  { return new Font("Dialog",  Font.BOLD,  (int) size); }
    public static Font BODY(float size)  { return new Font("Dialog",  Font.PLAIN, (int) size); }
    public static Font BODY_B(float size){ return new Font("Dialog",  Font.BOLD,  (int) size); }
    public static Font MONO(float size)  { return new Font("Monospaced", Font.PLAIN, (int) size); }

    // ── BORDERS ───────────────────────────────────────────────────
    public static Border cardBorder()   { return BorderFactory.createLineBorder(BORDER,  1); }
    public static Border card2Border()  { return BorderFactory.createLineBorder(BORDER2, 1); }
    public static Border emptyBorder(int t, int l, int b, int r) { return BorderFactory.createEmptyBorder(t, l, b, r); }

    // ── HELPERS ───────────────────────────────────────────────────
    public static JPanel panel(Color bg) {
        JPanel p = new JPanel();
        p.setBackground(bg);
        p.setOpaque(true);
        return p;
    }

    public static JLabel label(String text, Font f, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }

    public static JTextArea textArea(String placeholder) {
        JTextArea ta = new JTextArea();
        ta.setFont(BODY(13));
        ta.setBackground(BG3);
        ta.setForeground(TEXT);
        ta.setCaretColor(TEXT);
        ta.setBorder(emptyBorder(9, 13, 9, 13));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setOpaque(true);
        return ta;
    }

    public static JTextField textField() {
        JTextField tf = new JTextField();
        tf.setFont(BODY(14));
        tf.setBackground(BG3);
        tf.setForeground(TEXT);
        tf.setCaretColor(TEXT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            emptyBorder(9, 13, 9, 13)
        ));
        tf.setOpaque(true);
        return tf;
    }

    public static JPasswordField passwordField() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(BODY(14));
        pf.setBackground(BG3);
        pf.setForeground(TEXT);
        pf.setCaretColor(TEXT);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            emptyBorder(9, 13, 9, 13)
        ));
        pf.setOpaque(true);
        return pf;
    }

    public static RoundButton primaryBtn(String text) {
        return new RoundButton(text, ACCENT, Color.WHITE, 8);
    }

    public static RoundButton ghostBtn(String text) {
        return new RoundButton(text, BG3, TEXT2, 8);
    }

    public static RoundButton dangerBtn(String text) {
        return new RoundButton(text, new Color(80, 25, 25), ERROR_COL, 8);
    }

    public static String voteSymbol(int dir) {
        return dir == 1 ? "▲" : "▼";
    }

    // ── COLOR UTILS ───────────────────────────────────────────────
    public static Color avatarColor(String name) {
        int h = Math.abs(name.hashCode());
        float hue = (h % 360) / 360f;
        return Color.getHSBColor(hue, 0.55f, 0.55f);
    }

    public static String initials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    // ── ROUND BUTTON ─────────────────────────────────────────────
    public static class RoundButton extends JButton {
        private final Color bgColor;
        private final int   arc;

        public RoundButton(String text, Color bg, Color fg, int arc) {
            super(text);
            this.bgColor = bg;
            this.arc     = arc;
            setFont(BODY_B(13));
            setForeground(fg);
            setBackground(bg);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(emptyBorder(8, 18, 8, 18));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = getModel().isRollover() ? bgColor.brighter() : bgColor;
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc * 2, arc * 2);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ── ROUNDED PANEL ─────────────────────────────────────────────
    public static class RoundPanel extends JPanel {
        private final int    arc;
        private       Color  borderColor;

        public RoundPanel(int arc) {
            this.arc = arc;
            setOpaque(false);
        }

        public void setBorderColor(Color c) { this.borderColor = c; }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            }
            g2.dispose();
        }
    }

    // ── AVATAR ────────────────────────────────────────────────────
    public static JPanel avatar(String name, int size) {
        Color bg   = avatarColor(name);
        String txt = initials(name);
        JPanel p   = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillOval(0, 0, size - 1, size - 1);
                g2.setColor(Color.WHITE);
                g2.setFont(BODY_B(size / 2.5f));
                FontMetrics fm = g2.getFontMetrics();
                int x = (size - fm.stringWidth(txt)) / 2;
                int y = (size - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(txt, x, y);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(size, size));
        p.setMinimumSize(new Dimension(size, size));
        p.setMaximumSize(new Dimension(size, size));
        return p;
    }
}
