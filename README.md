# 🧵 Threadit

A Reddit-style desktop discussion board built with Java Swing. Create posts, vote, comment, and browse a live feed — all in a polished dark-themed desktop app with no internet connection required.

---

## ✨ Features

- 🔐 **User accounts** — Register, log in, or continue anonymously
- 📝 **Create posts** — Title + optional body, with a live character counter
- 💬 **Comments** — Threaded comments with per-comment voting
- 🗳️ **Voting** — Upvote/downvote posts and comments (toggle support)
- 🔥 **Sort modes** — Hot (Reddit-style score), New, and Top
- 👤 **Anonymous posting** — Post or comment without revealing your identity
- 📊 **Community stats** sidebar — Live member, post, and comment counts
- 🔔 **Toast notifications** — Fade-in/out popups for actions
- 💾 **Persistent storage** — All data saved to `threadit_data.ser` via Java serialization
- 🎨 **Custom dark theme** — Fully hand-crafted UI with rounded buttons, avatars, and smooth interactions

---

## 📁 Project Structure

```
threadit/
├── App.java                # Entry point — sets up UIManager and launches MainWindow
├── MainWindow.java         # Main window: nav bar, feed, sidebar, sort controls
├── AuthDialogs.java        # Login and Register dialogs (with password strength meter)
├── CreatePostDialog.java   # Create post dialog with anon toggle and char counter
├── PostDetailDialog.java   # Full post view with comments, voting, and comment input
├── PostCard.java           # Individual post card shown in the feed
├── Models.java             # Data models: User, Post, Comment (Serializable)
├── Store.java              # Singleton state manager — auth, posts, votes, persistence
├── Theme.java              # Full design system: colors, fonts, components, avatars
├── Toast.java              # Animated toast notification overlay
└── threadit_data.ser       # Auto-generated data file (created on first run)
```

---

## 🛠️ How to Run

### Requirements
- Java 11 or higher (JDK)

### Compile

```bash
javac threadit/*.java
```

### Run

```bash
java threadit.App
```

The app will launch a desktop window. On first run it seeds sample posts and users automatically.

---

## 👥 Seed Accounts

The app comes pre-loaded with sample posts and three demo accounts:

| Username | Password    |
|----------|-------------|
| alice    | alice123    |
| bob      | bob456      |
| charlie  | charlie789  |

You can also register a new account or browse/post anonymously without signing up.

---

## 🧠 How It Works

### Architecture

The app follows a simple **singleton store pattern**:

- `Store.get()` is the single source of truth for all data (users, posts, session)
- UI components call `Store` methods to read or mutate state, then call `refresh()` on the main window to re-render

### Voting System

Votes are tracked per-user using `Set<String> upvoters` and `Set<String> downvoters` on each post/comment. Clicking the same direction twice **removes** the vote (toggle); switching direction adjusts the count correctly.

### Hot Score Algorithm

Inspired by Reddit's ranking formula:

```java
public double hotScore() {
    long ageSeconds = (System.currentTimeMillis() - timestamp) / 1000;
    double order    = Math.log10(Math.max(Math.abs(votes), 1));
    double sign     = votes > 0 ? 1 : (votes < 0 ? -1 : 0);
    return sign * order - ageSeconds / 45000.0;
}
```

Higher votes + newer posts rank higher. Posts decay over time.

### Persistence

All data is serialized to `threadit_data.ser` using Java's `ObjectOutputStream`. On startup, `Store` loads the file if it exists, or seeds default data if not.

### Password Hashing

Passwords are hashed using a simple FNV-1a-style hash with the username as salt:

```java
public static String simpleHash(String s) {
    long h = 0x811c9dc5L;
    for (char c : s.toCharArray()) { h ^= c; h = (h * 0x01000193L) & 0xFFFFFFFFL; }
    return Long.toHexString(h);
}
```

> ⚠️ This is a learning project — not suitable for production use without a proper password hashing library like BCrypt.

---

## ⚙️ Technologies Used

| Technology         | Purpose                                  |
|--------------------|------------------------------------------|
| Java 11+           | Core language                            |
| Java Swing         | Desktop GUI framework                    |
| Java Serialization | Persistent data storage                  |
| Java AWT Graphics2D| Custom rendering (buttons, avatars, etc.)|

---

## 🎨 Design System (`Theme.java`)

All UI is built from a centralized theme:

- **Colors** — Dark background layers (`BG`, `BG2`, `BG3`), orange accent, text hierarchy
- **Fonts** — Helper methods `HEAD()`, `BODY()`, `BODY_B()`, `MONO()` for consistent sizing
- **Components** — `RoundButton`, `RoundPanel`, avatar circles, styled text fields
- **Toast** — Transparent rounded overlay with fade-out animation

---

## 🔮 Possible Improvements

- Replace serialization with a proper database (SQLite via JDBC)
- Add BCrypt for secure password hashing
- Add post categories / subreddits
- Add image/link post types
- Add edit and delete for own posts/comments
- Add user profiles with post history
- Add search functionality

---

## 📄 License

This project is open source and free to use for learning purposes.
