package threadit;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MainWindow extends JFrame {

    private String    sortMode   = "hot";
    private JPanel    postsPanel;
    private JPanel    statsBody;
    private JPanel    navRight;
    private JPopupMenu userMenu;

    public MainWindow() {
        super("Threadit");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 780);
        setMinimumSize(new Dimension(720, 500));
        setBackground(Theme.BG);

    
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        setContentPane(buildRoot());
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel buildRoot() {
        JPanel root = Theme.panel(Theme.BG);
        root.setLayout(new BorderLayout());
        root.add(buildNav(),    BorderLayout.NORTH);
        root.add(buildLayout(), BorderLayout.CENTER);
        return root;
    }

    // ── NAV ───────────────────────────────────────────────────────
    private JPanel buildNav() {
        JPanel nav = Theme.panel(Theme.BG2);
        nav.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            Theme.emptyBorder(0, 24, 0, 24)));
        nav.setLayout(new BorderLayout());
        nav.setPreferredSize(new Dimension(0, 52));

        // Logo
        JPanel logoPanel = Theme.panel(Theme.BG2);
        logoPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JLabel logo1 = Theme.label("thread", Theme.HEAD(20), Theme.ACCENT2);
        JLabel logo2 = Theme.label("it",     Theme.HEAD(20), Theme.TEXT);
        logoPanel.add(logo1);
        logoPanel.add(logo2);

        // Right side auth area
        navRight = Theme.panel(Theme.BG2);
        navRight.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        refreshNav();

        nav.add(logoPanel, BorderLayout.WEST);
        nav.add(navRight,  BorderLayout.EAST);
        return nav;
    }

    public void refreshNav() {
        navRight.removeAll();
        Store s = Store.get();
        if (!s.hasSession()) {
            Theme.RoundButton loginBtn = Theme.ghostBtn("Log In");
            loginBtn.addActionListener(e -> {
                AuthDialogs.showLogin(this, this::refresh);
            });
            Theme.RoundButton regBtn = Theme.primaryBtn("Register");
            regBtn.addActionListener(e -> {
                AuthDialogs.showRegister(this, this::refresh);
            });
            navRight.add(loginBtn);
            navRight.add(regBtn);
        } else {
            Theme.RoundButton newPostBtn = Theme.primaryBtn("+ New Post");
            newPostBtn.addActionListener(e -> openCreatePost());
            navRight.add(newPostBtn);

            // User chip
            JPanel chip = buildUserChip();
            navRight.add(chip);
        }
        navRight.revalidate();
        navRight.repaint();
    }

    private JPanel buildUserChip() {
        JPanel chip = Theme.panel(Theme.BG3);
        chip.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 4));
        chip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            Theme.emptyBorder(0, 6, 0, 6)));

        String name = Store.get().displayName();
        if (!Store.get().isAnon()) chip.add(Theme.avatar(name, 22));

        JLabel nameLbl = Theme.label(Store.get().isAnon() ? "Anonymous" : name, Theme.BODY_B(13),
                Store.get().isAnon() ? Theme.TEXT2 : Theme.TEXT);
        JLabel caret   = Theme.label("▾", Theme.BODY(10), Theme.TEXT3);
        chip.add(nameLbl);
        chip.add(caret);

        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { showUserMenu(chip); }
            @Override public void mouseEntered(MouseEvent e) { chip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER2, 1), Theme.emptyBorder(0, 6, 0, 6))); }
            @Override public void mouseExited(MouseEvent e)  { chip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1), Theme.emptyBorder(0, 6, 0, 6))); }
        });
        return chip;
    }

    private void showUserMenu(JComponent anchor) {
        userMenu = new JPopupMenu();
        userMenu.setBackground(Theme.BG2);
        userMenu.setBorder(BorderFactory.createLineBorder(Theme.BORDER2, 1));

        // Header
        JPanel menuHeader = Theme.panel(Theme.BG2);
        menuHeader.setLayout(new BoxLayout(menuHeader, BoxLayout.Y_AXIS));
        menuHeader.setBorder(Theme.emptyBorder(10, 14, 10, 14));
        menuHeader.add(Theme.label(Store.get().displayName(), Theme.BODY_B(14), Theme.TEXT));
        menuHeader.add(Theme.label(Store.get().isAnon() ? "Anonymous session" : "Member", Theme.BODY(11), Theme.TEXT3));
        userMenu.add(menuHeader);
        userMenu.addSeparator();

        JMenuItem profileItem = menuItem("👤  My Profile");
        profileItem.addActionListener(e -> Toast.show(this, "Profile coming soon!"));
        userMenu.add(profileItem);

        JMenuItem createItem = menuItem("✏  Create Post");
        createItem.addActionListener(e -> openCreatePost());
        userMenu.add(createItem);

        userMenu.addSeparator();

        JMenuItem logoutItem = menuItem("⏻  Log Out");
        logoutItem.setForeground(Theme.ERROR_COL);
        logoutItem.addActionListener(e -> {
            Store.get().logout();
            refreshNav();
            refreshFeed();
        });
        userMenu.add(logoutItem);

        userMenu.show(anchor, 0, anchor.getHeight() + 4);
    }

    private JMenuItem menuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(Theme.BODY(13));
        item.setForeground(Theme.TEXT2);
        item.setBackground(Theme.BG2);
        item.setBorder(Theme.emptyBorder(8, 14, 8, 14));
        item.setOpaque(true);
        return item;
    }

    // ── LAYOUT ────────────────────────────────────────────────────
    private JSplitPane buildLayout() {
        JPanel feedPanel = buildFeedPanel();
        JPanel sidePanel = buildSidebar();

        sidePanel.setMinimumSize(new Dimension(240, 0));
        sidePanel.setPreferredSize(new Dimension(260, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, feedPanel, sidePanel);
        split.setDividerLocation(740);
        split.setDividerSize(0);
        split.setBorder(null);
        split.setBackground(Theme.BG);
        split.setContinuousLayout(true);
        return split;
    }

    // ── FEED ──────────────────────────────────────────────────────
    private JPanel buildFeedPanel() {
        JPanel panel = Theme.panel(Theme.BG);
        panel.setLayout(new BorderLayout());
        panel.setBorder(Theme.emptyBorder(20, 20, 20, 10));

        panel.add(buildSortBar(), BorderLayout.NORTH);

        postsPanel = Theme.panel(Theme.BG);
        postsPanel.setLayout(new BoxLayout(postsPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(postsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));

        panel.add(scroll, BorderLayout.CENTER);
        refreshFeed();
        return panel;
    }

    private JPanel buildSortBar() {
        JPanel bar = Theme.panel(Theme.BG2);
        bar.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 8));
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            Theme.emptyBorder(4, 8, 4, 8)));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        String[] modes   = { "hot", "new", "top" };
        String[] labels  = { "🔥  Hot", "✨  New", "📈  Top" };

        JButton[] btns = new JButton[3];
        for (int i = 0; i < 3; i++) {
            final String mode = modes[i];
            btns[i] = sortBtn(labels[i], mode.equals(sortMode));
            final JButton[] finalBtns = btns;
            final int       finalI    = i;
            btns[i].addActionListener(e -> {
                sortMode = mode;
                for (JButton b : finalBtns) styleSortBtn(b, false);
                styleSortBtn(finalBtns[finalI], true);
                refreshFeed();
            });
            bar.add(btns[i]);
        }
        return bar;
    }

    private JButton sortBtn(String text, boolean active) {
        JButton b = new JButton(text);
        styleSortBtn(b, active);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        b.setBorderPainted(true);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        return b;
    }

    private void styleSortBtn(JButton b, boolean active) {
        b.setFont(Theme.BODY_B(13));
        b.setForeground(active ? Theme.ACCENT2 : Theme.TEXT2);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(active ? Theme.BORDER2 : new Color(0, 0, 0, 0), 1),
            Theme.emptyBorder(5, 12, 5, 12)));
        if (active) b.setOpaque(true);
        b.setBackground(active ? Theme.BG3 : Theme.BG2);
    }

    public void refreshFeed() {
        postsPanel.removeAll();
        List<Models.Post> list = Store.get().getPosts(sortMode);

        if (list.isEmpty()) {
            JPanel empty = Theme.panel(Theme.BG);
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setBorder(Theme.emptyBorder(60, 0, 0, 0));
            JLabel h = Theme.label("Nothing here yet", Theme.HEAD(18), Theme.TEXT2);
            JLabel s = Theme.label("Be the first to post something!", Theme.BODY(14), Theme.TEXT3);
            h.setAlignmentX(CENTER_ALIGNMENT);
            s.setAlignmentX(CENTER_ALIGNMENT);
            empty.add(h);
            empty.add(Box.createVerticalStrut(8));
            empty.add(s);
            postsPanel.add(empty);
        } else {
            for (Models.Post p : list) {
                PostCard card = new PostCard(p, this, this::refresh);
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
                postsPanel.add(card);
                postsPanel.add(Box.createVerticalStrut(10));
            }
        }

        postsPanel.revalidate();
        postsPanel.repaint();
        updateStats();
    }

    // ── SIDEBAR ───────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel side = Theme.panel(Theme.BG);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(Theme.emptyBorder(20, 10, 20, 20));

        // About card
        JPanel about = sideCard();
        about.add(sideTitle("About Threadit"));
        JTextArea desc = new JTextArea("A place for everything. Share posts, vote, and discuss. Register to keep your identity — or post anonymously anytime.");
        desc.setFont(Theme.BODY(13));
        desc.setForeground(Theme.TEXT2);
        desc.setBackground(Theme.BG2);
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setBorder(Theme.emptyBorder(0, 0, 14, 0));
        about.add(desc);

        Theme.RoundButton createBtn = Theme.primaryBtn("Create Post");
        createBtn.setAlignmentX(0f);
        createBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        createBtn.addActionListener(e -> openCreatePost());
        about.add(createBtn);
        side.add(about);
        side.add(Box.createVerticalStrut(14));

        // Stats card
        JPanel statsCard = sideCard();
        statsCard.add(sideTitle("Community Stats"));
        statsBody = Theme.panel(Theme.BG2);
        statsBody.setLayout(new BoxLayout(statsBody, BoxLayout.Y_AXIS));
        statsCard.add(statsBody);
        updateStats();
        side.add(statsCard);
        side.add(Box.createVerticalGlue());

        return side;
    }

    private JPanel sideCard() {
        JPanel p = Theme.panel(Theme.BG2);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            Theme.emptyBorder(16, 16, 16, 16)));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return p;
    }

    private JLabel sideTitle(String text) {
        JLabel l = Theme.label(text.toUpperCase(), Theme.BODY_B(11), Theme.TEXT2);
        l.setBorder(Theme.emptyBorder(0, 0, 12, 0));
        return l;
    }

    private void updateStats() {
        if (statsBody == null) return;
        statsBody.removeAll();
        int[][] stats = {
            { Store.get().getTotalUsers(),    0 },
            { Store.get().getTotalPosts(),    0 },
            { Store.get().getTotalComments(), 0 }
        };
        String[] labels = { "Members", "Posts", "Comments" };
        int[] values    = { Store.get().getTotalUsers(), Store.get().getTotalPosts(), Store.get().getTotalComments() };

        for (int i = 0; i < 3; i++) {
            JPanel row = Theme.panel(Theme.BG2);
            row.setLayout(new BorderLayout());
            row.setBorder(i < 2 ? BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER) : Theme.emptyBorder(0,0,0,0));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            row.add(Theme.label(labels[i], Theme.BODY(13), Theme.TEXT2), BorderLayout.WEST);
            row.add(Theme.label(String.valueOf(values[i]), Theme.BODY_B(13), Theme.TEXT), BorderLayout.EAST);
            statsBody.add(row);
            statsBody.add(Box.createVerticalStrut(i < 2 ? 0 : 0));
        }
        statsBody.revalidate();
        statsBody.repaint();
    }

    // ── ACTIONS ───────────────────────────────────────────────────
    private void openCreatePost() {
        if (!Store.get().hasSession()) {
            AuthDialogs.showLogin(this, this::openCreatePost);
            return;
        }
        Models.Post post = CreatePostDialog.show(this);
        if (post != null) {
            refresh();
            Toast.show(this, "Post created!");
        }
    }

    public void refresh() {
        refreshNav();
        refreshFeed();
    }
}
