package threadit;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import javax.swing.*;

public class PostCard extends JPanel {

    private final Models.Post post;
    private final Runnable    onRefresh;
    private final JFrame      mainFrame;
    private       JLabel      voteLabel;

    public PostCard(Models.Post post, JFrame mainFrame, Runnable onRefresh) {
        this.post      = post;
        this.mainFrame = mainFrame;
        this.onRefresh = onRefresh;

        setLayout(new BorderLayout());
        setBackground(Theme.BG2);
        setOpaque(true);
        setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));


        JPanel voteCol = Theme.panel(Theme.BG3);
        voteCol.setLayout(new BoxLayout(voteCol, BoxLayout.Y_AXIS));
        voteCol.setBorder(Theme.emptyBorder(12, 8, 12, 8));
        voteCol.setPreferredSize(new Dimension(44, 0));

        JButton upBtn   = makeVoteBtn("▲", 1);
        voteLabel        = Theme.label(String.valueOf(post.votes), Theme.BODY_B(13), voteColor());
        voteLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton downBtn = makeVoteBtn("▼", -1);

        voteCol.add(upBtn);
        voteCol.add(Box.createVerticalStrut(2));
        voteCol.add(voteLabel);
        voteCol.add(Box.createVerticalStrut(2));
        voteCol.add(downBtn);

        JPanel content = Theme.panel(Theme.BG2);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(Theme.emptyBorder(12, 15, 10, 15));


        JPanel metaRow = Theme.panel(Theme.BG2);
        metaRow.setLayout(new FlowLayout(FlowLayout.LEFT, 4, 0));
        if (post.isAnon) {
            JLabel anonBadge = Theme.label("👤 anon", Theme.BODY(10), Theme.TEXT3);
            anonBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER2, 1),
                Theme.emptyBorder(1, 5, 1, 5)));
            metaRow.add(anonBadge);
        } else {
            metaRow.add(Theme.avatar(post.author, 18));
        }
        metaRow.add(Theme.label(post.displayAuthor(), Theme.BODY_B(12), Theme.TEXT2));
        metaRow.add(Theme.label("·", Theme.BODY(12), Theme.TEXT3));
        metaRow.add(Theme.label(Store.timeAgo(post.timestamp), Theme.BODY(12), Theme.TEXT3));
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        content.add(metaRow);
        content.add(Box.createVerticalStrut(5));

    
        JLabel title = Theme.label(
            "<html><body style='width:460px'>" + post.title + "</body></html>",
            Theme.HEAD(15), Theme.TEXT);
        title.setAlignmentX(0f);
        content.add(title);


        if (post.content != null && !post.content.isEmpty()) {
            String preview = post.content.length() > 150 ? post.content.substring(0, 147) + "…" : post.content;
            JLabel prevLbl = Theme.label(
                "<html><body style='width:460px'>" + preview + "</body></html>",
                Theme.BODY(13), Theme.TEXT2);
            prevLbl.setBorder(Theme.emptyBorder(5, 0, 7, 0));
            prevLbl.setAlignmentX(0f);
            content.add(prevLbl);
        }

        content.add(Box.createVerticalStrut(6));

    
        JPanel actionRow = Theme.panel(Theme.BG2);
        actionRow.setLayout(new FlowLayout(FlowLayout.LEFT, 4, 0));
        actionRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        int cCount = post.comments.size();
        JButton commentsBtn = actionBtn("💬  " + cCount + " comment" + (cCount == 1 ? "" : "s"));
        JButton shareBtn    = actionBtn("⤷  Share");
        actionRow.add(commentsBtn);
        actionRow.add(shareBtn);
        content.add(actionRow);

        add(voteCol,  BorderLayout.WEST);
        add(content,  BorderLayout.CENTER);

    
        MouseAdapter hover = new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                setBorder(BorderFactory.createLineBorder(Theme.BORDER2, 1));
            }
            @Override public void mouseExited(MouseEvent e) {
                setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
            }
            @Override public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) openDetail();
            }
        };
        addMouseListener(hover);
        content.addMouseListener(hover);
        content.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        commentsBtn.addActionListener(e -> openDetail());
        shareBtn.addActionListener(e -> {
            StringSelection ss = new StringSelection("Threadit — " + post.title);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(ss, ss);
            Toast.show(mainFrame, "Link copied!");
        });
    }

    private JButton makeVoteBtn(String sym, int dir) {
        JButton b = new JButton(sym);
        b.setFont(Theme.BODY(14));
        b.setForeground(Theme.TEXT3);
        b.setBackground(null);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(30, 28));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                b.setForeground(dir == 1 ? Theme.UP : Theme.DOWN);
            }
            @Override public void mouseExited(MouseEvent e) {
                b.setForeground(Theme.TEXT3);
            }
        });
        b.addActionListener(e -> {
            if (!Store.get().hasSession()) {
                AuthDialogs.showLogin(mainFrame, () -> performVote(dir));
                return;
            }
            performVote(dir);
        });
        return b;
    }

    private void performVote(int dir) {
        Store.get().votePost(post.id, dir);
        voteLabel.setText(String.valueOf(post.votes));
        voteLabel.setForeground(voteColor());
        if (onRefresh != null) onRefresh.run();
    }

    private Color voteColor() {
        if (post.votes > 0) return Theme.UP;
        if (post.votes < 0) return Theme.DOWN;
        return Theme.TEXT2;
    }

    private JButton actionBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.BODY(12));
        b.setForeground(Theme.TEXT3);
        b.setBackground(null);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(Theme.emptyBorder(3, 8, 3, 8));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setForeground(Theme.TEXT2); }
            @Override public void mouseExited(MouseEvent e)  { b.setForeground(Theme.TEXT3); }
        });
        return b;
    }

    private void openDetail() {
        PostDetailDialog.show(mainFrame, post, onRefresh);
    }
}
