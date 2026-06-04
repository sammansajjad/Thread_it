package threadit;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class AuthDialogs {

    // ── LOGIN DIALOG ──────────────────────────────────────────────
    public static boolean showLogin(JFrame parent, Runnable onSuccess) {
        JDialog dlg = new JDialog(parent, "Log In", true);
        dlg.setUndecorated(true);
        dlg.getRootPane().setBorder(BorderFactory.createLineBorder(Theme.BORDER2, 1));

        JPanel root = Theme.panel(Theme.BG2);
        root.setLayout(new BorderLayout());

        // Header
        JPanel header = Theme.panel(Theme.BG2);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            Theme.emptyBorder(14, 20, 14, 20)));
        header.setLayout(new BorderLayout());
        header.add(Theme.label("Log in to Threadit", Theme.HEAD(17), Theme.TEXT), BorderLayout.CENTER);
        JButton close = new JButton("✕");
        styleCloseBtn(close);
        close.addActionListener(e -> dlg.dispose());
        header.add(close, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Body
        JPanel body = Theme.panel(Theme.BG2);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(Theme.emptyBorder(20, 20, 4, 20));

        JTextField      userField = Theme.textField();
        JPasswordField  passField = Theme.passwordField();
        JLabel          errLabel  = Theme.label("", Theme.BODY(12), Theme.ERROR_COL);
        errLabel.setBorder(Theme.emptyBorder(4, 0, 0, 0));

        body.add(formGroup("Username", userField));
        body.add(Box.createVerticalStrut(12));
        body.add(formGroup("Password", passField));
        body.add(errLabel);
        body.add(Box.createVerticalStrut(16));
        root.add(body, BorderLayout.CENTER);

        // Footer
        JPanel footer = Theme.panel(Theme.BG2);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
            Theme.emptyBorder(14, 20, 18, 20)));
        footer.setLayout(new BorderLayout(10, 0));

        JPanel switchP = Theme.panel(Theme.BG2);
        switchP.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        switchP.add(Theme.label("No account? ", Theme.BODY(13), Theme.TEXT3));
        JButton regLink = linkButton("Register");
        switchP.add(regLink);
        footer.add(switchP, BorderLayout.WEST);

        JPanel btns = Theme.panel(Theme.BG2);
        btns.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        Theme.RoundButton cancelBtn = Theme.ghostBtn("Cancel");
        Theme.RoundButton loginBtn  = Theme.primaryBtn("Log In");
        btns.add(cancelBtn);
        btns.add(loginBtn);
        footer.add(btns, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        // Anon option
        JPanel anonP = buildAnonOption(dlg, onSuccess);
        body.add(Box.createVerticalStrut(4));
        body.add(anonP);

        // Actions
        cancelBtn.addActionListener(e -> dlg.dispose());
        loginBtn.addActionListener(e -> {
            String err = Store.get().login(userField.getText(), new String(passField.getPassword()));
            if (err != null) { errLabel.setText(err); return; }
            dlg.dispose();
            if (onSuccess != null) onSuccess.run();
        });
        regLink.addActionListener(e -> {
            dlg.dispose();
            showRegister(parent, onSuccess);
        });

        getRootPane(dlg).setDefaultButton(loginBtn);
        userField.addActionListener(e -> passField.requestFocus());
        passField.addActionListener(e -> loginBtn.doClick());

        dlg.setContentPane(root);
        dlg.pack();
        dlg.setMinimumSize(new Dimension(420, dlg.getPreferredSize().height));
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);
        return Store.get().hasSession();
    }

    // ── REGISTER DIALOG ───────────────────────────────────────────
    public static boolean showRegister(JFrame parent, Runnable onSuccess) {
        JDialog dlg = new JDialog(parent, "Create Account", true);
        dlg.setUndecorated(true);
        dlg.getRootPane().setBorder(BorderFactory.createLineBorder(Theme.BORDER2, 1));

        JPanel root = Theme.panel(Theme.BG2);
        root.setLayout(new BorderLayout());

        // Header
        JPanel header = Theme.panel(Theme.BG2);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            Theme.emptyBorder(14, 20, 14, 20)));
        header.setLayout(new BorderLayout());
        header.add(Theme.label("Create an Account", Theme.HEAD(17), Theme.TEXT), BorderLayout.CENTER);
        JButton close = new JButton("✕");
        styleCloseBtn(close);
        close.addActionListener(e -> dlg.dispose());
        header.add(close, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel body = Theme.panel(Theme.BG2);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(Theme.emptyBorder(20, 20, 4, 20));

        JTextField     userField  = Theme.textField();
        JPasswordField passField  = Theme.passwordField();
        JPasswordField pass2Field = Theme.passwordField();
        JLabel         errLabel   = Theme.label("", Theme.BODY(12), Theme.ERROR_COL);
        errLabel.setBorder(Theme.emptyBorder(4, 0, 0, 0));

        // Password strength bars
        JPanel strengthRow = Theme.panel(Theme.BG2);
        strengthRow.setLayout(new GridLayout(1, 4, 4, 0));
        strengthRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        JPanel[] bars = new JPanel[4];
        for (int i = 0; i < 4; i++) {
            bars[i] = Theme.panel(Theme.BG3);
            bars[i].setPreferredSize(new Dimension(0, 4));
            strengthRow.add(bars[i]);
        }

        passField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            void update() {
                String pw = new String(passField.getPassword());
                int strength = 0;
                if (pw.length() >= 6)  strength++;
                if (pw.length() >= 10) strength++;
                if (pw.matches(".*[A-Z].*") && pw.matches(".*[0-9].*")) strength++;
                if (pw.matches(".*[^a-zA-Z0-9].*")) strength++;
                Color[] colors = { Theme.ERROR_COL, Theme.ACCENT2, Theme.ACCENT2, Theme.GREEN };
                for (int i = 0; i < 4; i++) {
                    bars[i].setBackground(i < strength ? colors[Math.min(strength - 1, 3)] : Theme.BG3);
                }
                strengthRow.repaint();
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
        });

        body.add(formGroup("Username", userField));
        body.add(Box.createVerticalStrut(12));
        body.add(formGroupWithExtra("Password", passField, strengthRow));
        body.add(Box.createVerticalStrut(12));
        body.add(formGroup("Confirm Password", pass2Field));
        body.add(errLabel);

        // Anon option
        body.add(Box.createVerticalStrut(14));
        body.add(buildAnonOption(dlg, onSuccess));

        root.add(body, BorderLayout.CENTER);

        // Footer
        JPanel footer = Theme.panel(Theme.BG2);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
            Theme.emptyBorder(14, 20, 18, 20)));
        footer.setLayout(new BorderLayout(10, 0));

        JPanel switchP = Theme.panel(Theme.BG2);
        switchP.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        switchP.add(Theme.label("Already a member? ", Theme.BODY(13), Theme.TEXT3));
        JButton loginLink = linkButton("Log in");
        switchP.add(loginLink);
        footer.add(switchP, BorderLayout.WEST);

        JPanel btns = Theme.panel(Theme.BG2);
        btns.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        Theme.RoundButton cancelBtn   = Theme.ghostBtn("Cancel");
        Theme.RoundButton registerBtn = Theme.primaryBtn("Create Account");
        btns.add(cancelBtn);
        btns.add(registerBtn);
        footer.add(btns, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        cancelBtn.addActionListener(e -> dlg.dispose());
        registerBtn.addActionListener(e -> {
            String pw  = new String(passField.getPassword());
            String pw2 = new String(pass2Field.getPassword());
            if (!pw.equals(pw2)) { errLabel.setText("Passwords do not match."); return; }
            String err = Store.get().register(userField.getText(), pw);
            if (err != null) { errLabel.setText(err); return; }
            dlg.dispose();
            if (onSuccess != null) onSuccess.run();
        });
        loginLink.addActionListener(e -> {
            dlg.dispose();
            showLogin(parent, onSuccess);
        });

        getRootPane(dlg).setDefaultButton(registerBtn);

        dlg.setContentPane(root);
        dlg.pack();
        dlg.setMinimumSize(new Dimension(420, dlg.getPreferredSize().height));
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);
        return Store.get().hasSession();
    }

    // ── ANON OPTION ───────────────────────────────────────────────
    private static JPanel buildAnonOption(JDialog dlg, Runnable onSuccess) {
        JPanel p = Theme.panel(Theme.BG3);
        p.setLayout(new BorderLayout(12, 0));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            Theme.emptyBorder(12, 14, 12, 14)
        ));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel icon = Theme.label("👤", Theme.BODY(20), Theme.TEXT);
        JPanel textP = Theme.panel(Theme.BG3);
        textP.setLayout(new BoxLayout(textP, BoxLayout.Y_AXIS));
        textP.add(Theme.label("Continue Anonymously", Theme.BODY_B(13), Theme.TEXT));
        textP.add(Theme.label("No account needed — post without identity", Theme.BODY(12), Theme.TEXT3));
        JLabel arrow = Theme.label("→", Theme.HEAD(16), Theme.TEXT3);

        p.add(icon,  BorderLayout.WEST);
        p.add(textP, BorderLayout.CENTER);
        p.add(arrow, BorderLayout.EAST);

        p.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                Store.get().loginAnon();
                dlg.dispose();
                if (onSuccess != null) onSuccess.run();
            }
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                p.setBackground(new Color(0x25, 0x25, 0x2a));
                textP.setBackground(new Color(0x25, 0x25, 0x2a));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                p.setBackground(Theme.BG3);
                textP.setBackground(Theme.BG3);
            }
        });
        return p;
    }

    // ── FORM GROUP HELPERS ────────────────────────────────────────
    private static JPanel formGroup(String label, JComponent input) {
        JPanel p = Theme.panel(Theme.BG2);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        JLabel lbl = Theme.label(label.toUpperCase(), Theme.BODY_B(11), Theme.TEXT2);
        lbl.setBorder(Theme.emptyBorder(0, 0, 6, 0));
        lbl.setAlignmentX(0f);
        input.setAlignmentX(0f);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(lbl);
        p.add(input);
        return p;
    }

    private static JPanel formGroupWithExtra(String label, JComponent input, JComponent extra) {
        JPanel p = Theme.panel(Theme.BG2);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        JLabel lbl = Theme.label(label.toUpperCase(), Theme.BODY_B(11), Theme.TEXT2);
        lbl.setBorder(Theme.emptyBorder(0, 0, 6, 0));
        lbl.setAlignmentX(0f);
        input.setAlignmentX(0f);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        extra.setAlignmentX(0f);
        extra.setBorder(Theme.emptyBorder(5, 0, 0, 0));
        p.add(lbl);
        p.add(input);
        p.add(extra);
        return p;
    }

    private static JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.BODY_B(13));
        b.setForeground(Theme.ACCENT2);
        b.setBackground(null);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(Theme.emptyBorder(0, 2, 0, 0));
        return b;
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

    private static JRootPane getRootPane(JDialog dlg) { return dlg.getRootPane(); }
}
