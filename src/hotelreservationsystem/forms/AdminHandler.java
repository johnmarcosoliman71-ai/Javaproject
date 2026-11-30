package hotelreservationsystem.forms;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Handles admin accounts. Saved in data/admins.txt as:
 * username,salt,hashedPassword
 * (passwords are never stored as plain text)
 */
public class AdminHandler {

    private static final Path FILE = Paths.get("data", "admins.txt");

    public static boolean adminExists(String username) {
        return findAdmin(username) != null;
    }

    public static boolean saveAdmin(String username, String password) {
        try {
            Files.createDirectories(FILE.getParent());

            byte[] saltBytes = new byte[16];
            new SecureRandom().nextBytes(saltBytes);
            String salt = Base64.getEncoder().encodeToString(saltBytes);

            String line = username + "," + salt + ","
                    + hash(password, salt) + System.lineSeparator();

            Files.write(FILE, line.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return true;

        } catch (IOException e) {
            return false;
        }
    }

    public static boolean login(String username, String password) {
        String[] admin = findAdmin(username);
        if (admin == null) {
            return false;
        }
        return hash(password, admin[1]).equals(admin[2]);
    }

    public static List<String> listAdmins() {
        List<String> names = new ArrayList<>();
        if (!Files.exists(FILE)) {
            return names;
        }
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    names.add(parts[0]);
                }
            }
        } catch (IOException e) {
            // treat an unreadable file as "no admins found"
        }
        return names;
    }

    public static boolean deleteAdmin(String username) {
        if (!Files.exists(FILE)) {
            return false;
        }
        try {
            List<String> kept = new ArrayList<>();
            boolean removed = false;

            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] parts = line.split(",");
                if (parts.length == 3 && parts[0].equalsIgnoreCase(username)) {
                    removed = true;
                } else {
                    kept.add(line);
                }
            }

            if (removed) {
                Files.write(FILE, kept, StandardCharsets.UTF_8);
            }
            return removed;

        } catch (IOException e) {
            return false;
        }
    }

    private static String[] findAdmin(String username) {
        if (!Files.exists(FILE)) {
            return null;
        }
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] parts = line.split(",");
                if (parts.length == 3 && parts[0].equalsIgnoreCase(username)) {
                    return parts;
                }
            }
        } catch (IOException e) {
            // treat an unreadable file as "no admins found"
        }
        return null;
    }

    private static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.getDecoder().decode(salt));
            byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
