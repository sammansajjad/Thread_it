package threadit;

import java.io.*;
import java.util.*;
import java.util.stream.*;

public class Store {

    private static final String DATA_FILE = "threadit_data.ser";

    private Map<String, Models.User> users  = new LinkedHashMap<>();
    private List<Models.Post>        posts  = new ArrayList<>();
    private Models.User              currentUser = null;
    private boolean                  isAnon = false;

    private static Store instance;
    public static Store get() {
        if (instance == null) instance = new Store();
        return instance;
    }

    private Store() {
        load();
        if (posts.isEmpty()) seed();
    }

    @SuppressWarnings("unchecked")
    public void load() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            users = (Map<String, Models.User>) in.readObject();
            posts = (List<Models.Post>) in.readObject();
        } catch (Exception e) {
            users = new LinkedHashMap<>();
            posts = new ArrayList<>();
        }
    }

    public void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(users);
            out.writeObject(posts);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

   
    private void seed() {
       
        users.put("alice",   new Models.User("alice",   simpleHash("alice123"   + "alice")));
        users.put("bob",     new Models.User("bob",     simpleHash("bob456"     + "bob")));
        users.put("charlie", new Models.User("charlie", simpleHash("charlie789" + "charlie")));

        
        Models.Post p1 = new Models.Post(
            "What's everyone's favourite programming language right now?",
            "I've been getting into Rust lately and I'm genuinely impressed by how much the compiler guides you. Curious what everyone else is using day to day.",
            "alice", false);
        p1.votes = 42;

        Models.Post p2 = new Models.Post(
            "Hot take: Dark mode is actually harder to read for long sessions",
            "I switched back to light mode after 3 years of dark mode and my eye strain is basically gone. Anyone else had this experience?",
            "Anonymous", true);
        p2.votes = 87;

        Models.Post p3 = new Models.Post(
            "Built a mini compiler over the weekend — it was way more achievable than I expected",
            "Just wanted to share for anyone who's been putting it off. Started with a simple expression parser, got to bytecode in about 600 lines of Java. Resources linked in comments.",
            "bob", false);
        p3.votes = 134;

        Models.Post p4 = new Models.Post(
            "Is caffeine actually making us less productive overall?",
            "Hear me out — we're all running on caffeine to fix the sleep debt that caffeine caused. What if the baseline is just... better?",
            "Anonymous", true);
        p4.votes = 29;

        Models.Post p5 = new Models.Post(
            "Appreciation post for plain text files",
            "No proprietary formats, no cloud dependency, still readable in 30 years. .txt and .md are genuinely underrated.",
            "charlie", false);
        p5.votes = 61;

       
        Models.Comment c1 = new Models.Comment(p1.id, "bob", false, "Rust is great for systems stuff but I keep reaching for Go for anything networky. The simplicity wins.");
        Models.Comment c2 = new Models.Comment(p1.id, "Anonymous", true, "Python forever, the ecosystem is just unbeatable for data work.");
        p1.comments.add(c1);
        p1.comments.add(c2);

        Models.Comment c3 = new Models.Comment(p3.id, "alice", false, "This is so motivating. Do you have a repo link?");
        Models.Comment c4 = new Models.Comment(p3.id, "charlie", false, "Crafting Interpreters is the best resource for this, highly recommend.");
        p3.comments.add(c3);
        p3.comments.add(c4);

        posts.addAll(Arrays.asList(p1, p2, p3, p4, p5));

        posts.get(0).timestamp -= 3600_000L * 5;
        posts.get(1).timestamp -= 3600_000L * 2;
        posts.get(2).timestamp -= 3600_000L * 8;
        posts.get(3).timestamp -= 3600_000L * 1;
        posts.get(4).timestamp -= 3600_000L * 12;

        save();
    }
    public String register(String username, String password) {
        username = username.trim();
        if (username.length() < 3)  return "Username must be at least 3 characters.";
        if (username.length() > 30) return "Username too long (max 30).";
        if (!username.matches("[a-zA-Z0-9_\\-]+")) return "Only letters, numbers, _ and - allowed.";
        if (users.containsKey(username.toLowerCase())) return "Username already taken.";
        if (password.length() < 6)  return "Password must be at least 6 characters.";
        String key = username.toLowerCase();
        users.put(key, new Models.User(username, simpleHash(password + key)));
        currentUser = users.get(key);
        isAnon = false;
        save();
        return null;
    }

    public String login(String username, String password) {
        String key = username.trim().toLowerCase();
        Models.User u = users.get(key);
        if (u == null) return "No account found with that username.";
        if (!u.passwordHash.equals(simpleHash(password + key))) return "Incorrect password.";
        currentUser = u;
        isAnon = false;
        return null;
    }

    public void loginAnon() {
        currentUser = new Models.User("Anonymous", "");
        isAnon = true;
    }

    public void logout() {
        currentUser = null;
        isAnon = false;
    }

    public boolean isLoggedIn()  { return currentUser != null && !isAnon; }
    public boolean isAnon()      { return isAnon; }
    public boolean hasSession()  { return currentUser != null; }
    public String  currentName() { return currentUser != null ? currentUser.username : null; }
    public String  displayName() { return isAnon ? "Anonymous" : (currentUser != null ? currentUser.username : null); }

    public List<Models.Post> getPosts(String sort) {
        List<Models.Post> list = new ArrayList<>(posts);
        switch (sort) {
            case "new" -> list.sort((a, b) -> Long.compare(b.timestamp, a.timestamp));
            case "top" -> list.sort((a, b) -> Integer.compare(b.votes, a.votes));
            default    -> list.sort((a, b) -> Double.compare(b.hotScore(), a.hotScore()));
        }
        return list;
    }

    public Models.Post getPost(String id) {
        return posts.stream().filter(p -> p.id.equals(id)).findFirst().orElse(null);
    }

    public Models.Post createPost(String title, String content, boolean anon) {
        String author = anon ? "Anonymous" : currentName();
        Models.Post p = new Models.Post(title, content, author, anon);
        if (isLoggedIn()) p.upvoters.add(currentName());
        posts.add(0, p);
        save();
        return p;
    }

    public void votePost(String postId, int direction) {
        if (!hasSession()) return;
        String voter = isAnon ? "anon_" + System.identityHashCode(currentUser) : currentName();
        Models.Post p = getPost(postId);
        if (p == null) return;
        if (direction == 1) {
            if (p.upvoters.contains(voter)) { p.upvoters.remove(voter); p.votes--; }
            else { if (p.downvoters.remove(voter)) p.votes++; p.upvoters.add(voter); p.votes++; }
        } else {
            if (p.downvoters.contains(voter)) { p.downvoters.remove(voter); p.votes++; }
            else { if (p.upvoters.remove(voter)) p.votes--; p.downvoters.add(voter); p.votes--; }
        }
        save();
    }

    public void voteComment(String postId, String commentId, int direction) {
        if (!hasSession()) return;
        String voter = isAnon ? "anon_" + System.identityHashCode(currentUser) : currentName();
        Models.Post p = getPost(postId);
        if (p == null) return;
        p.comments.stream().filter(c -> c.id.equals(commentId)).findFirst().ifPresent(c -> {
            if (direction == 1) {
                if (c.upvoters.contains(voter)) { c.upvoters.remove(voter); c.votes--; }
                else { if (c.downvoters.remove(voter)) c.votes++; c.upvoters.add(voter); c.votes++; }
            } else {
                if (c.downvoters.contains(voter)) { c.downvoters.remove(voter); c.votes++; }
                else { if (c.upvoters.remove(voter)) c.votes--; c.downvoters.add(voter); c.votes--; }
            }
        });
        save();
    }

    public Models.Comment addComment(String postId, String text, boolean anon) {
        Models.Post p = getPost(postId);
        if (p == null) return null;
        String author = anon ? "Anonymous" : currentName();
        Models.Comment c = new Models.Comment(postId, author, anon, text);
        p.comments.add(c);
        save();
        return c;
    }

    public int getTotalUsers()    { return users.size(); }
    public int getTotalPosts()    { return posts.size(); }
    public int getTotalComments() { return posts.stream().mapToInt(p -> p.comments.size()).sum(); }

    public static String simpleHash(String s) {
        long h = 0x811c9dc5L;
        for (char c : s.toCharArray()) { h ^= c; h = (h * 0x01000193L) & 0xFFFFFFFFL; }
        return Long.toHexString(h);
    }

    public static String timeAgo(long ts) {
        long diff = System.currentTimeMillis() - ts;
        if (diff < 60_000)           return "just now";
        if (diff < 3_600_000)        return (diff / 60_000)   + "m ago";
        if (diff < 86_400_000)       return (diff / 3_600_000) + "h ago";
        return (diff / 86_400_000) + "d ago";
    }
}
