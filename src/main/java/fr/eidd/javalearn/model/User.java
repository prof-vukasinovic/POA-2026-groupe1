package fr.eidd.javalearn.model;

public class User {

    private String id;
    private String nom;
    private String passwordHash;
    private String salt;

    public User(String id, String nom) {
        this(id, nom, null, null);
    }

    public User(String id, String username, String passwordHash, String salt) {
        this.id = id;
        this.nom = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return this.nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getUsername() {
        return this.nom;
    }

    public void setUsername(String username) {
        this.nom = username;
    }

    public String getPasswordHash() {
        return this.passwordHash;
    }

    public String getSalt() {
        return this.salt;
    }
}