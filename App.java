package threadit;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // Enable system anti-aliasing
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}

            
            UIManager.put("PopupMenu.background",        Theme.BG2);
            UIManager.put("PopupMenu.foreground",        Theme.TEXT);
            UIManager.put("PopupMenu.border",            BorderFactory.createLineBorder(Theme.BORDER2, 1));
            UIManager.put("MenuItem.background",         Theme.BG2);
            UIManager.put("MenuItem.foreground",         Theme.TEXT2);
            UIManager.put("MenuItem.selectionBackground",Theme.BG3);
            UIManager.put("MenuItem.selectionForeground",Theme.TEXT);
            UIManager.put("Separator.background",        Theme.BORDER);
            UIManager.put("Separator.foreground",        Theme.BORDER);
            UIManager.put("ScrollBar.thumb",             Theme.BG3);
            UIManager.put("ScrollBar.track",             Theme.BG2);
            UIManager.put("ScrollBar.thumbDarkShadow",   Theme.BG3);
            UIManager.put("ScrollBar.thumbHighlight",    Theme.BG3);
            UIManager.put("ScrollBar.thumbShadow",       Theme.BG3);
            UIManager.put("CheckBox.background",         Theme.BG3);
            UIManager.put("CheckBox.foreground",         Theme.TEXT2);
            UIManager.put("TextField.caretForeground",   Theme.TEXT);

            new MainWindow();
        });
    }
}
