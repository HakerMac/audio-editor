package audioeditor.model;

public class User {
    private int id;
    private String passwordHash;
    private String username;

    public User(int id, String passwordHash, String username) {
        this.id = id;
        this.passwordHash = passwordHash;
        this.username = username;
    }

    public int getId() { return id; }
    public String getPasswordHash() { return passwordHash; }
    public String getUsername() { return username; }
}
