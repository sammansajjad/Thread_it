package threadit;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class PostDetailDialog {

    public static void show(JFrame parent, Models.Post post, Runnable onClose) {
        JDialog dlg = new JDialog(parent, post.title, true);
        dlg.setUndecorated(true);
        dlg.getRootPane().setBorder(BorderFactory.createLineBorder(Theme.BORDER2, 1));
        dlg.setSize(700, 600);
        dlg.setLocationRelativeTo(parent);

        JPanel root = Theme.panel(Theme.BG2);
        root.setLayout(new BorderLayout());

        // ── Header ───────────────────────────────────────────────
        JPanel header = Theme.panel(Theme.BG2);
        header.setLayout(new BorderLayout());
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            Theme.emptyBorder(12, 18, 12, 18)));
        JLabel titleLbl = Theme.label(
            "<html><body style='width:500px'>" + post.title + "</body></html>",
            Theme.HEAD(16), Theme.TEXT);
        JButton closeBtn = new JButton("✕");
        styleCloseBtn(closeBtn);
        closeBtn.addActionListener(e -> { dlg.dispose(); if (onClose != null) onClose.run(); });
        header.add(titleLbl,  BorderLayout.CENTER);
        header.add(closeBtn,  BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // ── Scrollable body ───────────────────────────────────────
        JPanel body = Theme.panel(Theme.BG2);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        // Post detail section
        JPanel postSection = buildPostSection(post, dlg, parent, onClose);
        body.add(postSection);

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        sep.setBackground(Theme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        body.add(sep);

        // Comments section
        JPanel commentsSection = buildCommentsSection(post, dlg, parent, onClose, body);
        body.add(commentsSection);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG2);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        styleScrollBar(scroll);
        root.add(scroll, BorderLayout.CENTER);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    // ── POST SECTION ──────────────────────────────────────────────
    private static JPanel buildPostSection(Models.Post post, JDialog dlg, JFrame parent, Runnable onClose) {
        JPanel p = Theme.panel(Theme.BG2);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(Theme.emptyBorder(18, 20, 16, 20));

        // Meta
        JPanel metaRow = Theme.panel(Theme.BG2);
        metaRow.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 0));
        if (!post.isAnon) metaRow.add(Theme.avatar(post.author, 22));
        metaRow.add(Theme.label(post.displayAuthor(), Theme.BODY_B(13), Theme.TEXT2));
        metaRow.add(Theme.label("·", Theme.BODY(12), Theme.TEXT3));
        metaRow.add(Theme.label(Store.timeAgo(post.timestamp), Theme.BODY(12), Theme.TEXT3));
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        p.add(metaRow);
        p.add(Box.createVerticalStrut(10));

        // Content
        if (post.content != null && !post.content.isEmpty()) {
            JTextArea content = new JTextArea(post.content);
            content.setFont(Theme.BODY(14));
            content.setForeground(Theme.TEXT2);
            content.setBackground(Theme.BG2);
            content.setEditable(false);
            content.setLineWrap(true);
            content.setWrapStyleWord(true);
            content.setBorder(Theme.emptyBorder(0, 0, 14, 0));
            content.setOpaque(true);
            p.add(content);
        }

        // Vote row
        JPanel voteRow = Theme.panel(Theme.BG2);
        voteRow.setLayout(new FlowLayout(FlowLayout.LEFT, 4, 0));

        JButton upBtn   = voteBtn2("▲  Upvote");
        JLabel  voteLbl = Theme.label(String.valueOf(post.votes), Theme.BODY_B(14),
                post.votes > 0 ? Theme.UP : (post.votes < 0 ? Theme.DOWN : Theme.TEXT2));
        JButton downBtn = voteBtn2("▼  Downvote");

        upBtn.addActionListener(e -> {
            if (!Store.get().hasSession()) { AuthDialogs.showLogin(parent, null); return; }
            Store.get().votePost(post.id, 1);
            voteLbl.setText(String.valueOf(post.votes));
            voteLbl.setForeground(post.votes > 0 ? Theme.UP : post.votes < 0 ? Theme.DOWN : Theme.TEXT2);
        });
        downBtn.addActionListener(e -> {
            if (!Store.get().hasSession()) { AuthDialogs.showLogin(parent, null); return; }
            Store.get().votePost(post.id, -1);
            voteLbl.setText(String.valueOf(post.votes));
            voteLbl.setForeground(post.votes > 0 ? Theme.UP : post.votes < 0 ? Theme.DOWN : Theme.TEXT2);
        });

        voteRow.add(upBtn);
        voteRow.add(voteLbl);
        voteRow.add(downBtn);
        voteRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        p.add(voteRow);

        return p;
    }

    // ── COMMENTS SECTION ─────────────────────────────────────────
    private static JPanel buildCommentsSection(Models.Post post, JDialog dlg, JFrame parent, Runnable onClose, JPanel bodyContainer) {
        JPanel p = Theme.panel(Theme.BG2);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(Theme.emptyBorder(16, 20, 20, 20));

        // Title
        JLabel commTitle = Theme.label(
            post.comments.size() + " Comment" + (post.comments.size() == 1 ? "" : "s"),
            Theme.BODY_B(12), Theme.TEXT2);
        commTitle.setFont(Theme.BODY_B(12));
        commTitle.setBorder(Theme.emptyBorder(0, 0, 14, 0));
        p.add(commTitle);

        // Comment input
        if (Store.get().hasSession()) {
            JPanel inputArea = buildCommentInput(post, parent, () -> {
                // Refresh comments
                int idx = -1;
                Component[] comps = bodyContainer.getComponents();
                for (int i = 0; i < comps.length; i++) {
                    if (comps[i] == p) { idx = i; break; }
                }
                bodyContainer.remove(p);
                JPanel fresh = buildCommentsSection(post, dlg, parent, onClose, bodyContainer);
                if (idx >= 0) bodyContainer.add(fresh, idx);
                else bodyContainer.add(fresh);
                bodyContainer.revalidate();
                bodyContainer.repaint();
            });
            p.add(inputArea);
            p.add(Box.createVerticalStrut(16));
        } else {
            JPanel loginPrompt = Theme.panel(Theme.BG3);
            loginPrompt.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 8));
            loginPrompt.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
            loginPrompt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            loginPrompt.add(Theme.label("Log in or register to comment", Theme.BODY(13), Theme.TEXT3));
            Theme.RoundButton loginBtn = Theme.primaryBtn("Log In");
            loginBtn.setBorder(Theme.emptyBorder(4, 12, 4, 12));
            loginBtn.addActionListener(e -> {
                dlg.dispose();
                AuthDialogs.showLogin(parent, null);
                if (onClose != null) onClose.run();
            });
            loginPrompt.add(loginBtn);
            loginPrompt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            p.add(loginPrompt);
            p.add(Box.createVerticalStrut(14));
        }

        // Comments list
        if (post.comments.isEmpty()) {
            JLabel empty = Theme.label("No comments yet. Be the first!", Theme.BODY(13), Theme.TEXT3);
            empty.setBorder(Theme.emptyBorder(8, 0, 8, 0));
            p.add(empty);
        } else {
            for (Models.Comment c : post.comments) {
                p.add(buildCommentRow(c, post, parent));
                p.add(Box.createVerticalStrut(2));
            }
        }

        return p;
    }

    private static JPanel buildCommentInput(Models.Post post, JFrame parent, Runnable onPosted) {
        JPanel p = Theme.panel(Theme.BG2);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JTextArea ta = Theme.textArea("Write a comment…");
        ta.setRows(3);
        ta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            Theme.emptyBorder(9, 13, 9, 13)));

        JScrollPane scroll = new JScrollPane(ta);
        scroll.setBorder(null);
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        scroll.getViewport().setBackground(Theme.BG3);
        p.add(scroll);
        p.add(Box.createVerticalStrut(8));

        JPanel btnRow = Theme.panel(Theme.BG2);
        btnRow.setLayout(new BorderLayout());
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        // Anon toggle
        JCheckBox anonBox = new JCheckBox("Post anonymously");
        anonBox.setFont(Theme.BODY(12));
        anonBox.setForeground(Theme.TEXT3);
        anonBox.setBackground(Theme.BG2);
        anonBox.setFocusPainted(false);
        if (Store.get().isAnon()) { anonBox.setSelected(true); anonBox.setEnabled(false); }

        Theme.RoundButton submitBtn = Theme.primaryBtn("Post Comment");
        submitBtn.setBorder(Theme.emptyBorder(6, 14, 6, 14));
        submitBtn.addActionListener(e -> {
            String txt = ta.getText().trim();
            if (txt.isEmpty()) return;
            Store.get().addComment(post.id, txt, anonBox.isSelected());
            ta.setText("");
            if (onPosted != null) onPosted.run();
        });

        btnRow.add(anonBox,   BorderLayout.WEST);
        btnRow.add(submitBtn, BorderLayout.EAST);
        p.add(btnRow);
        return p;
    }

    private static JPanel buildCommentRow(Models.Comment c, Models.Post post, JFrame parent) {
        JPanel p = Theme.panel(Theme.BG2);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
            Theme.emptyBorder(12, 0, 10, 0)));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Header
        JPanel headerRow = Theme.panel(Theme.BG2);
        headerRow.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 0));
        if (!c.isAnon) headerRow.add(Theme.avatar(c.author, 22));
        else {
            JLabel anon = Theme.label("👤", Theme.BODY(14), Theme.TEXT3);
            headerRow.add(anon);
        }
        headerRow.add(Theme.label(c.displayAuthor(), Theme.BODY_B(13), Theme.TEXT));
        headerRow.add(Theme.label("·", Theme.BODY(12), Theme.TEXT3));
        headerRow.add(Theme.label(Store.timeAgo(c.timestamp), Theme.BODY(12), Theme.TEXT3));
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        p.add(headerRow);
        p.add(Box.createVerticalStrut(6));

        // Text
        JTextArea txt = new JTextArea(c.text);
        txt.setFont(Theme.BODY(13));
        txt.setForeground(Theme.TEXT2);
        txt.setBackground(Theme.BG2);
        txt.setEditable(false);
        txt.setLineWrap(true);
        txt.setWrapStyleWord(true);
        txt.setBorder(Theme.emptyBorder(0, 28, 6, 0));
        txt.setOpaque(true);
        p.add(txt);

        // Vote row
        JPanel vRow = Theme.panel(Theme.BG2);
        vRow.setLayout(new FlowLayout(FlowLayout.LEFT, 2, 0));
        vRow.setBorder(Theme.emptyBorder(0, 26, 0, 0));

        JButton up   = miniVoteBtn("▲");
        JLabel  vlbl = Theme.label(String.valueOf(c.votes), Theme.BODY_B(12),
                c.votes > 0 ? Theme.UP : c.votes < 0 ? Theme.DOWN : Theme.TEXT3);
        JButton down = miniVoteBtn("▼");

        up.addActionListener(e -> {
            if (!Store.get().hasSession()) { AuthDialogs.showLogin(parent, null); return; }
            Store.get().voteComment(post.id, c.id, 1);
            vlbl.setText(String.valueOf(c.votes));
            vlbl.setForeground(c.votes > 0 ? Theme.UP : c.votes < 0 ? Theme.DOWN : Theme.TEXT3);
        });
        down.addActionListener(e -> {
            if (!Store.get().hasSession()) { AuthDialogs.showLogin(parent, null); return; }
            Store.get().voteComment(post.id, c.id, -1);
            vlbl.setText(String.valueOf(c.votes));
            vlbl.setForeground(c.votes > 0 ? Theme.UP : c.votes < 0 ? Theme.DOWN : Theme.TEXT3);
        });

        vRow.add(up);
        vRow.add(vlbl);
        vRow.add(down);
        vRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        p.add(vRow);

        return p;
    }

    private static JButton voteBtn2(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.BODY_B(12));
        b.setForeground(Theme.TEXT3);
        b.setBackground(null);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(Theme.emptyBorder(4, 10, 4, 10));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setForeground(Theme.TEXT); }
            @Override public void mouseExited(MouseEvent e)  { b.setForeground(Theme.TEXT3); }
        });
        return b;
    }

    private static JButton miniVoteBtn(String sym) {
        JButton b = new JButton(sym);
        b.setFont(Theme.BODY(11));
        b.setForeground(Theme.TEXT3);
        b.setBackground(null);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(Theme.emptyBorder(2, 4, 2, 4));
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

    private static void styleScrollBar(JScrollPane sp) {
        sp.getVerticalScrollBar().setBackground(Theme.BG2);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
    }
}
