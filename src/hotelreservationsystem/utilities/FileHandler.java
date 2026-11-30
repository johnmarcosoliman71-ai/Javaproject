package hotelreservationsystem.utilities;

import hotelreservationsystem.model.Room;
import java.io.*;
import java.util.ArrayList;

public class FileHandler {

    private static final String DATA_FOLDER = "data";

    public static void initializeFiles() {

        File folder = new File(DATA_FOLDER);

        if (!folder.exists()) {
            folder.mkdirs();
        }

        createFile("rooms.csv");
        createFile("customers.csv");
        createFile("reservations.csv");
        createFile("payments.csv");

        // Add default rooms only if rooms.csv is empty
        ArrayList<String> rooms = loadRecords("rooms.csv");

        if (rooms.isEmpty()) {
            ArrayList<String> defaults = new ArrayList<>();

            defaults.add(csv("101") + "," + csv("Standard Room") + "," + csv("1500") + "," + csv("Available"));
            defaults.add(csv("102") + "," + csv("Standard Room") + "," + csv("1500") + "," + csv("Occupied"));
            defaults.add(csv("103") + "," + csv("Standard Room") + "," + csv("1500") + "," + csv("Available"));
            defaults.add(csv("201") + "," + csv("Deluxe Room") + "," + csv("2500") + "," + csv("Available"));
            defaults.add(csv("202") + "," + csv("Deluxe Room") + "," + csv("2500") + "," + csv("Occupied"));
            defaults.add(csv("203") + "," + csv("Deluxe Room") + "," + csv("2500") + "," + csv("Maintenance"));
            defaults.add(csv("301") + "," + csv("Executive Suite") + "," + csv("4000") + "," + csv("Available"));
            defaults.add(csv("302") + "," + csv("Executive Suite") + "," + csv("4000") + "," + csv("Occupied"));

            saveRecords("rooms.csv", defaults);
        }
    }

    private static void createFile(String fileName) {

        File file = new File(DATA_FOLDER, fileName);

        try {
            file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void saveRecords(
            String fileName,
            ArrayList<String> records) {

        File folder = new File(DATA_FOLDER);

        if (!folder.exists()) {
            folder.mkdirs();
        }

        File file = new File(folder, fileName);

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(file))) {

            for (String record : records) {
                writer.write(record);
                writer.newLine();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<String> loadRecords(String fileName) {

        ArrayList<String> records = new ArrayList<>();

        File file = new File(DATA_FOLDER, fileName);

        if (!file.exists()) {
            return records;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                records.add(line);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return records;
    }

    public static void appendRecord(
            String fileName,
            String record) throws IOException {

        File folder = new File(DATA_FOLDER);

        if (!folder.exists()) {
            folder.mkdirs();
        }

        File file = new File(folder, fileName);

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(file, true))) {

            writer.write(record);
            writer.newLine();
        }
    }

    // CSV encoding
    public static String csv(String value) {

        if (value == null) {
            value = "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // CSV parsing
    public static String[] parseCSV(String line) {

        ArrayList<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char c = line.charAt(i);

            if (c == '"') {

                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    current.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (c == ',' && !insideQuotes) {

                fields.add(current.toString());
                current.setLength(0);

            } else {
                current.append(c);
            }
        }

        fields.add(current.toString());

        return fields.toArray(new String[0]);
    }

    // Room-specific methods
    public static ArrayList<Room> loadRooms() {

        initializeFiles();

        ArrayList<Room> rooms = new ArrayList<>();

        for (String record : loadRecords("rooms.csv")) {

            if (record.trim().isEmpty()) {
                continue;
            }

            String[] fields = parseCSV(record);

            if (fields.length >= 4) {

                try {
                    rooms.add(new Room(
                            fields[0],
                            fields[1],
                            Double.parseDouble(fields[2]),
                            fields[3]
                    ));
                } catch (Exception e) {
                    System.out.println("Invalid room record: " + record);
                }
            }
        }

        return rooms;
    }

    public static void saveRooms(ArrayList<Room> rooms) {

        ArrayList<String> records = new ArrayList<>();

        for (Room room : rooms) {

            records.add(
                    csv(room.getRoomNumber()) + "," +
                    csv(room.getRoomType()) + "," +
                    csv(String.valueOf(room.getPricePerNight())) + "," +
                    csv(room.getStatus())
            );
        }

        saveRecords("rooms.csv", records);
    }
}