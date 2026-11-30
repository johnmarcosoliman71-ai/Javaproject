package hotelreservationsystem.utilities;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Lists and deletes regular (staff) user accounts.
 * Assumes each account is one line in the file: username,password
 * If your AccountHandler saves to a different file, change FILE below.
 */
public class UserFileHandler {

    public static final Path FILE = Paths.get("data", "accounts.txt");

    public static boolean fileExists() {
        return Files.exists(FILE);
    }

    public static List<String> listUsers() {
        List<String> names = new ArrayList<>();
        if (!Files.exists(FILE)) {
            return names;
        }
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                names.add(line.split(",", 2)[0].trim());
            }
        } catch (IOException e) {
            // treat an unreadable file as "no users found"
        }
        return names;
    }

    public static boolean deleteUser(String username) {
        if (!Files.exists(FILE)) {
            return false;
        }
        try {
            List<String> kept = new ArrayList<>();
            boolean removed = false;

            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                if (!line.trim().isEmpty()
                        && line.split(",", 2)[0].trim().equals(username)) {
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
}
