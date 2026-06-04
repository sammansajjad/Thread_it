package threadit;

import javax.swing.*;
import java.awt.*;

public class Toast {

    public static void show(JFrame parent, String message) {
        JWindow win = new JWindow(parent);
        win.setBackground(new Color(0, 0, 0, 0));

        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG3);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(Theme.BORDER2);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setLayout(new FlowLayout(FlowLayout.CENTER, 14, 8));
        p.add(Theme.label(message, Theme.BODY_B(13), Theme.TEXT));

        win.setContentPane(p);
        win.pack();

        // Position bottom-right of parent
        Rectangle bounds = parent.getBounds();
        int x = bounds.x + bounds.width  - win.getWidth()  - 24;
        int y = bounds.y + bounds.height - win.getHeight() - 24;
        win.setLocation(x, y);
        win.setVisible(true);

        // Auto-dismiss after 2.5s with fade
        new Thread(() -> {
            try {
                Thread.sleep(2000);
                for (float a = 1f; a >= 0f; a -= 0.08f) {
                    final float alpha = a;
                    SwingUtilities.invokeLater(() -> win.setOpacity(Math.max(0, alpha)));
                    Thread.sleep(30);
                }
                SwingUtilities.invokeLater(win::dispose);
            } catch (InterruptedException ignored) {}
        }).start();
    }
}
