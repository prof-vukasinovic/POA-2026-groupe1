package fr.eidd.javalearn.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import fr.eidd.javalearn.model.User;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;

public class JsonAuthService implements AuthService {

    // Règle P3 : Stockage dans le dossier système de l'utilisateur (~/.javalearn)
    private static final String DATA_DIR = System.getProperty("user.home") + File.separator + ".javalearn";
    private static final String FILE_PATH = DATA_DIR + File.separator + "users.json";

    private final Gson gson;

    // Record interne pour sauvegarder les mots de passe dans le JSON sans polluer le modèle User
    private record UserCredentials(String id, String username, String salt, String hash) {}

    public JsonAuthService() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        ensureDataDirectoryExists();
    }

    private void ensureDataDirectoryExists() {
        try {
            Path path = Paths.get(DATA_DIR);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Impossible de créer le dossier de données : " + DATA_DIR, e);
        }
    }

    private List<UserCredentials> loadUsers() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return new ArrayList<>();

        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<UserCredentials>>(){}.getType();
            List<UserCredentials> users = gson.fromJson(reader, listType);
            return users == null ? new ArrayList<>() : users;
        } catch (IOException e) {
            System.err.println("Erreur de lecture : " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void saveUsers(List<UserCredentials> users) {
        try (Writer writer = new FileWriter(FILE_PATH)) {
            gson.toJson(users, writer);
        } catch (IOException e) {
            throw new RuntimeException("Erreur de sauvegarde des utilisateurs", e);
        }
    }

    @Override
    public User register(String username, char[] password) {
        List<UserCredentials> users = loadUsers();

        // Règle du cahier des charges : exception si le nom existe
        if (users.stream().anyMatch(u -> u.username().equalsIgnoreCase(username))) {
            throw new IllegalArgumentException("Ce nom d'utilisateur existe déjà.");
        }

        String salt = generateSalt();
        String hash = hashPassword(password, salt);
        String id = UUID.randomUUID().toString(); // Identifiant unique (String)

        users.add(new UserCredentials(id, username, salt, hash));
        saveUsers(users);

        return new User(id, username);
    }

    @Override
    public Optional<User> login(String username, char[] password) {
        List<UserCredentials> users = loadUsers();

        return users.stream()
                .filter(u -> u.username().equalsIgnoreCase(username))
                .filter(u -> u.hash().equals(hashPassword(password, u.salt())))
                .map(u -> new User(u.id(), u.username()))
                .findFirst(); // Retourne Optional.empty() si introuvable ou mot de passe faux
    }

    // --- Utilitaires de sécurité ---

    private String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    private String hashPassword(char[] password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.getDecoder().decode(salt));
            byte[] hashedPassword = md.digest(new String(password).getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(hashedPassword);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du hachage du mot de passe", e);
        }
    }
}