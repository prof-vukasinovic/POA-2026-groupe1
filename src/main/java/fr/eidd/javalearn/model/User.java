package fr.eidd.javalearn.model;

/**
 * Compte utilisateur (P3). On ne stocke JAMAIS le mot de passe en clair :
 * seulement son hash et le sel utilise.
 */
public class User {

    private String id;
    private String username;
    private String passwordHash;
    private String salt;

    public User(String id, String username, String passwordHash, String salt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }
}
