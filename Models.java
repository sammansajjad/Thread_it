package threadit;

import java.io.*;
import java.util.*;

public class Models {

    // ── USER ─────────────────────────────────────────────────────
    public static class User implements Serializable {
        private static final long serialVersionUID = 1L;
        public String username;
        public String passwordHash;
        public long joinedTs;

        public User(String username, String passwordHash) {
            this.username    = username;
            this.passwordHash = passwordHash;
            this.joinedTs    = System.currentTimeMillis();
        }
    }

    // ── COMMENT ──────────────────────────────────────────────────
    public static class Comment implements Serializable {
        private static final long serialVersionUID = 1L;
        public String id;
        public String postId;
        public String author;
        public boolean isAnon;
        public String text;
        public long timestamp;
        public int votes;
        public Set<String> upvoters   = new HashSet<>();
        public Set<String> downvoters = new HashSet<>();

        public Comment(String postId, String author, boolean isAnon, String text) {
            this.id        = UUID.randomUUID().toString();
            this.postId    = postId;
            this.author    = author;
            this.isAnon    = isAnon;
            this.text      = text;
            this.timestamp = System.currentTimeMillis();
            this.votes     = 0;
        }

        public String displayAuthor() {
            return isAnon ? "Anonymous" : author;
        }
    }

    // ── POST ─────────────────────────────────────────────────────
    public static class Post implements Serializable {
        private static final long serialVersionUID = 1L;
        public String id;
        public String title;
        public String content;
        public String author;
        public boolean isAnon;
        public long timestamp;
        public int votes;
        public Set<String> upvoters   = new HashSet<>();
        public Set<String> downvoters = new HashSet<>();
        public List<Comment> comments = new ArrayList<>();

        public Post(String title, String content, String author, boolean isAnon) {
            this.id        = UUID.randomUUID().toString();
            this.title     = title;
            this.content   = content;
            this.author    = author;
            this.isAnon    = isAnon;
            this.timestamp = System.currentTimeMillis();
            this.votes     = 1;
        }

        public String displayAuthor() {
            return isAnon ? "Anonymous" : author;
        }

        public double hotScore() {
            long ageSeconds = (System.currentTimeMillis() - timestamp) / 1000;
            double order    = Math.log10(Math.max(Math.abs(votes), 1));
            double sign     = votes > 0 ? 1 : (votes < 0 ? -1 : 0);
            return sign * order - ageSeconds / 45000.0;
        }
    }
}
