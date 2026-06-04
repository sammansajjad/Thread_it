package threadit;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class CreatePostDialog {

    public static Models.Post show(JFrame parent) {
        JDialog dlg = new JDialog(parent, "Create Post", true);
        dlg.setUndecorated(true);
        dlg.getRootPane().setBorder(BorderFactory.createLineBorder(Theme.BORDER2, 1));

        JPanel root = Theme.panel(Theme.BG2);
        root.setLayout(new BorderLayout());

       
        JPanel header = Theme.panel(Theme.BG2);
        header.setLayout(new BorderLayout());
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            Theme.emptyBorder(14, 20, 14, 20)));
        header.add(Theme.label("Create a Post", Theme.HEAD(17), Theme.TEXT), BorderLayout.CENTER);
        JButton closeBtn = new JButton("✕");
        styleCloseBtn(closeBtn);
        closeBtn.addActionListener(e -> dlg.dispose());
        header.add(closeBtn, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        
        JPanel body = Theme.panel(Theme.BG2);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(Theme.emptyBorder(20, 20, 8, 20));

        JTextField titleField = Theme.textField();
        titleField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JTextArea contentArea = Theme.textArea("What's on your mind? (optional)");
        contentArea.setRows(6);
        contentArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            Theme.emptyBorder(9, 13, 9, 13)));
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setBorder(null);
        contentScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        contentScroll.getViewport().setBackground(Theme.BG3);

        JLabel errLabel = Theme.label("", Theme.BODY(12), Theme.ERROR_COL);
        errLabel.setBorder(Theme.emptyBorder(4, 0, 0, 0));

        
        JLabel charCount = Theme.label("0 / 200", Theme.BODY(11), Theme.TEXT3);
        charCount.setHorizontalAlignment(SwingConstants.RIGHT);
        charCount.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));

        titleField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            void update() {
                int len = titleField.getText().length();
                charCount.setText(len + " / 200");
                charCount.setForeground(len > 180 ? Theme.ACCENT : Theme.TEXT3);
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { update(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { update(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
        });

       
        JPanel anonPanel = Theme.panel(Theme.BG3);
        anonPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        anonPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        anonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JCheckBox anonBox = new JCheckBox();
        anonBox.setFont(Theme.BODY(13));
        anonBox.setForeground(Theme.TEXT2);
        anonBox.setBackground(Theme.BG3);
        anonBox.setFocusPainted(false);
        if (Store.get().isAnon()) { anonBox.setSelected(true); anonBox.setEnabled(false); }

        JPanel anonText = Theme.panel(Theme.BG3);
        anonText.setLayout(new BoxLayout(anonText, BoxLayout.Y_AXIS));
        anonText.add(Theme.label("Post anonymously", Theme.BODY_B(13), Theme.TEXT));
        anonText.add(Theme.label("Your username won't be shown", Theme.BODY(11), Theme.TEXT3));

        anonPanel.add(anonBox);
        anonPanel.add(Theme.label("👤", Theme.BODY(16), Theme.TEXT3));
        anonPanel.add(anonText);

        
        anonPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        anonPanel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (anonBox.isEnabled()) anonBox.setSelected(!anonBox.isSelected());
            }
        });

        body.add(formLabel("Title"));
        body.add(Box.createVerticalStrut(6));
        body.add(titleField);
        body.add(charCount);
        body.add(Box.createVerticalStrut(14));
        body.add(formLabel("Body"));
        body.add(Box.createVerticalStrut(6));
        body.add(contentScroll);
        body.add(Box.createVerticalStrut(14));
        body.add(anonPanel);
        body.add(errLabel);
        root.add(body, BorderLayout.CENTER);

        
        JPanel footer = Theme.panel(Theme.BG2);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
            Theme.emptyBorder(14, 20, 18, 20)));
        footer.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        Theme.RoundButton cancelBtn = Theme.ghostBtn("Cancel");
        Theme.RoundButton postBtn   = Theme.primaryBtn("Post");

        final Models.Post[] result = { null };

        cancelBtn.addActionListener(e -> dlg.dispose());
        postBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            if (title.isEmpty()) { errLabel.setText("Title is required."); return; }
            if (title.length() > 200) { errLabel.setText("Title too long (max 200)."); return; }
            result[0] = Store.get().createPost(title, contentArea.getText().trim(), anonBox.isSelected());
            dlg.dispose();
        });

        footer.add(cancelBtn);
        footer.add(postBtn);
        root.add(footer, BorderLayout.SOUTH);

        dlg.getRootPane().setDefaultButton(postBtn);

        dlg.setContentPane(root);
        dlg.pack();
        dlg.setMinimumSize(new Dimension(500, dlg.getPreferredSize().height));
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);

        return result[0];
    }

    private static JLabel formLabel(String text) {
        JLabel l = Theme.label(text.toUpperCase(), Theme.BODY_B(11), Theme.TEXT2);
        l.setAlignmentX(0f);
        return l;
    }

    private static void styleCloseBtn(JButton b) {
        b.setFont(Theme.BODY(14));
        b.setForeground(Theme.TEXT3);
        b.setBackground(null);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(Theme.emptyBorder(2, 8, 2, 0));
    }
}
