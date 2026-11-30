
package hotelreservationsystem.forms;

import hotelreservationsystem.model.Room;
import hotelreservationsystem.utilities.FileHandler;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class RoomForm extends JFrame {

    private final Color ORANGE = new Color(245, 158, 11);
    private final Color BACKGROUND = new Color(19, 21, 25);
    private final Color CARD = new Color(34, 37, 43);
    private final Color WHITE = new Color(245, 245, 245);
    private final Color GRAY = new Color(165, 170, 180);
    private final Color BORDER = new Color(55, 58, 65);

    private ArrayList<Room> rooms = new ArrayList<>();

    private JPanel roomGrid;
    private JPanel detailsPanel;
    private JTextField searchField;

    private JLabel totalLabel;
    private JLabel availableLabel;
    private JLabel occupiedLabel;
    private JLabel maintenanceLabel;

    private JLabel detailImage;
    private JLabel detailNumber;
    private JLabel detailType;
    private JLabel detailPrice;
    private JLabel detailStatus;

    private Room selectedRoom;
    private String currentFilter = "All Rooms";

    private final DecimalFormat money = new DecimalFormat("#,##0.00");

    public RoomForm() {

        setTitle("GrandStay - Room Management");
        setSize(1250, 780);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        FileHandler.initializeFiles();
        rooms = FileHandler.loadRooms();

        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        refreshRoomCards();
        updateStatistics();

        if (!rooms.isEmpty()) {
            selectRoom(rooms.get(0));
        }
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);
        header.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Room Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel("Manage your hotel rooms and availability");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton backButton = new JButton("BACK TO DASHBOARD");
        styleButton(backButton, CARD);
        backButton.setForeground(ORANGE);
        backButton.addActionListener(e -> dispose());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);

        return header;
    }

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(BACKGROUND);
        main.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        main.add(createStatistics(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(18, 15));
        center.setBackground(BACKGROUND);

        center.add(createRoomSection(), BorderLayout.CENTER);

        detailsPanel = createDetailsPanel();
        center.add(detailsPanel, BorderLayout.EAST);

        main.add(center, BorderLayout.CENTER);

        return main;
    }

    private JPanel createStatistics() {

        JPanel stats = new JPanel(new GridLayout(1, 4, 15, 0));
        stats.setBackground(BACKGROUND);
        stats.setPreferredSize(new Dimension(0, 100));

        totalLabel = new JLabel("0");
        availableLabel = new JLabel("0");
        occupiedLabel = new JLabel("0");
        maintenanceLabel = new JLabel("0");

        stats.add(createStatCard("TOTAL ROOMS", totalLabel, "All registered rooms"));
        stats.add(createStatCard("AVAILABLE", availableLabel, "Ready for booking"));
        stats.add(createStatCard("OCCUPIED", occupiedLabel, "Currently occupied"));
        stats.add(createStatCard("MAINTENANCE", maintenanceLabel, "Under maintenance"));

        return stats;
    }

    private JPanel createStatCard(String title, JLabel number, String description) {

        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 10));
        heading.setForeground(GRAY);

        number.setFont(new Font("Segoe UI", Font.BOLD, 27));
        number.setForeground(ORANGE);

        JLabel desc = new JLabel(description);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        desc.setForeground(GRAY);

        card.add(heading, BorderLayout.NORTH);
        card.add(number, BorderLayout.CENTER);
        card.add(desc, BorderLayout.SOUTH);
        

        return card;
    }

    private JPanel createRoomSection() {

        JPanel section = new JPanel(new BorderLayout(0, 15));
        section.setBackground(BACKGROUND);

        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        toolbar.setBackground(BACKGROUND);

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(CARD);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setForeground(WHITE);
        searchField.setCaretColor(ORANGE);
        searchField.setBackground(CARD);
        searchField.setBorder(null);
        searchField.setPreferredSize(new Dimension(200, 32));
        searchField.setToolTipText("Search room number or room type");

        JLabel searchIcon = new JLabel("SEARCH");
        searchIcon.setForeground(ORANGE);
        searchIcon.setFont(new Font("Segoe UI", Font.BOLD, 10));

        searchPanel.add(searchIcon, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JComboBox<String> filter = new JComboBox<>(
                new String[]{"All Rooms", "Available", "Occupied", "Maintenance"}
        );

        filter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filter.setBackground(CARD);
        filter.setForeground(WHITE);

        filter.addActionListener(e -> {
            currentFilter = String.valueOf(filter.getSelectedItem());
            refreshRoomCards();
        });

        JPanel searchAndFilter = new JPanel(new BorderLayout(10, 0));
        searchAndFilter.setBackground(BACKGROUND);
        searchAndFilter.add(searchPanel, BorderLayout.CENTER);
        searchAndFilter.add(filter, BorderLayout.EAST);

        JButton addButton = new JButton("+ ADD ROOM");
        styleButton(addButton, ORANGE);
        addButton.setForeground(Color.BLACK);
        addButton.addActionListener(e -> addRoom());

        toolbar.add(searchAndFilter, BorderLayout.CENTER);
        toolbar.add(addButton, BorderLayout.EAST);

        roomGrid = new JPanel(new GridLayout(0, 2, 14, 14));
        roomGrid.setBackground(BACKGROUND);
        roomGrid.setBorder(BorderFactory.createEmptyBorder(2, 2, 10, 2));

        JScrollPane scroll = new JScrollPane(roomGrid);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

                        
                    @Override
                        public void insertUpdate(javax.swing.event.DocumentEvent e) {
                refreshRoomCards();
            }

                    @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                refreshRoomCards();
            }

                    @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                refreshRoomCards();
            }
        });

        section.add(toolbar, BorderLayout.NORTH);
        section.add(scroll, BorderLayout.CENTER);

        return section;
    }

    private JPanel createRoomCard(Room room) {

        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 8, 10, 8)
        ));

        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel photo = new JLabel();
        photo.setHorizontalAlignment(SwingConstants.CENTER);
        photo.setPreferredSize(new Dimension(200, 115));

        loadRoomImage(photo, room.getRoomNumber(), 200, 115);

        JPanel info = new JPanel(new BorderLayout(3, 5));
        info.setBackground(CARD);

        JPanel namePanel = new JPanel();
        namePanel.setBackground(CARD);
        namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));

        JLabel number = new JLabel("ROOM " + room.getRoomNumber());
        number.setFont(new Font("Segoe UI", Font.BOLD, 15));
        number.setForeground(WHITE);

        JLabel type = new JLabel(room.getRoomType());
        type.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        type.setForeground(GRAY);

        namePanel.add(number);
        namePanel.add(Box.createVerticalStrut(3));
        namePanel.add(type);

        JLabel price = new JLabel(
                "₱" + money.format(room.getPricePerNight()) + " / night"
        );

        price.setFont(new Font("Segoe UI", Font.BOLD, 12));
        price.setForeground(ORANGE);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(CARD);
        bottom.add(price, BorderLayout.WEST);
        bottom.add(createStatusBadge(room.getStatus()), BorderLayout.EAST);

        info.add(namePanel, BorderLayout.CENTER);
        info.add(bottom, BorderLayout.SOUTH);

        card.add(photo, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);

        MouseAdapter click = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectRoom(room);
            }
        };

        card.addMouseListener(click);
        photo.addMouseListener(click);
        info.addMouseListener(click);
        namePanel.addMouseListener(click);
        bottom.addMouseListener(click);

        return card;
    }

    private JLabel createStatusBadge(String status) {

        JLabel badge = new JLabel(status);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

        if (status.equalsIgnoreCase("Available")) {
            badge.setForeground(new Color(100, 220, 145));
            badge.setBackground(new Color(35, 75, 55));
        } else if (status.equalsIgnoreCase("Occupied")) {
            badge.setForeground(new Color(255, 190, 75));
            badge.setBackground(new Color(85, 65, 30));
        } else {
            badge.setForeground(new Color(255, 120, 120));
            badge.setBackground(new Color(85, 40, 40));
        }

        return badge;
    }

    private JPanel createDetailsPanel() {

        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBackground(CARD);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel heading = new JLabel("ROOM DETAILS");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        heading.setForeground(ORANGE);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        detailImage = new JLabel();
        detailImage.setHorizontalAlignment(SwingConstants.CENTER);
        detailImage.setPreferredSize(new Dimension(270, 165));
        detailImage.setMaximumSize(new Dimension(270, 165));
        detailImage.setAlignmentX(Component.LEFT_ALIGNMENT);

        detailNumber = createDetailLabel("Select a room");
        detailType = createDetailLabel("-");
        detailPrice = createDetailLabel("-");
        detailStatus = createDetailLabel("-");

        panel.add(heading);
        panel.add(Box.createVerticalStrut(15));
        panel.add(detailImage);
        panel.add(Box.createVerticalStrut(18));

        panel.add(createDetailHeading("ROOM NUMBER"));
        panel.add(detailNumber);
        panel.add(Box.createVerticalStrut(12));

        panel.add(createDetailHeading("ROOM TYPE"));
        panel.add(detailType);
        panel.add(Box.createVerticalStrut(12));

        panel.add(createDetailHeading("PRICE PER NIGHT"));
        panel.add(detailPrice);
        panel.add(Box.createVerticalStrut(12));

        panel.add(createDetailHeading("ROOM STATUS"));
        panel.add(detailStatus);

        panel.add(Box.createVerticalGlue());

        JButton editButton = new JButton("EDIT ROOM");
        JButton deleteButton = new JButton("DELETE ROOM");

        styleButton(editButton, ORANGE);
        editButton.setForeground(Color.BLACK);
        styleButton(deleteButton, new Color(175, 55, 55));

        editButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        deleteButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        editButton.setMaximumSize(new Dimension(270, 40));
        deleteButton.setMaximumSize(new Dimension(270, 40));

        editButton.addActionListener(e -> editRoom());
        deleteButton.addActionListener(e -> deleteRoom());

        panel.add(editButton);
        panel.add(Box.createVerticalStrut(8));
        panel.add(deleteButton);

        return panel;
    }

    private JLabel createDetailHeading(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(GRAY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JLabel createDetailLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(WHITE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private void selectRoom(Room room) {

        selectedRoom = room;

        loadRoomImage(detailImage, room.getRoomNumber(), 270, 165);

        detailNumber.setText("Room " + room.getRoomNumber());
        detailType.setText(room.getRoomType());
        detailPrice.setText("₱" + money.format(room.getPricePerNight()));
        detailPrice.setForeground(ORANGE);
        detailStatus.setText(room.getStatus());

        if (room.getStatus().equalsIgnoreCase("Available")) {
            detailStatus.setForeground(new Color(100, 220, 145));
        } else if (room.getStatus().equalsIgnoreCase("Occupied")) {
            detailStatus.setForeground(new Color(255, 190, 75));
        } else {
            detailStatus.setForeground(new Color(255, 120, 120));
        }

        detailsPanel.repaint();
    }

    private void loadRoomImage(JLabel label, String roomNumber, int width, int height) {

        File file = new File(
                System.getProperty("user.dir")
                + File.separator + "images"
                + File.separator + "room"
                + roomNumber + ".jpg"
        );

        if (file.exists()) {
            try {
                BufferedImage image = javax.imageio.ImageIO.read(file);

                if (image != null) {
                    Image scaled = image.getScaledInstance(
                            width, height, Image.SCALE_SMOOTH
                    );

                    label.setIcon(new ImageIcon(scaled));
                    label.setText("");
                    label.setOpaque(false);
                    return;
                }
            } catch (Exception e) {
                System.out.println("Could not load room image: " + e.getMessage());
            }
        }

        label.setIcon(null);
        label.setText(
                "<html><center><font color='#F59E0B' size='5'>"
                + "&#127968;</font><br>"
                + "<font color='#F5F5F5' size='3'>ROOM "
                + roomNumber + "</font><br>"
                + "<font color='#A5AAB4' size='2'>PHOTO PLACEHOLDER"
                + "</font></center></html>"
        );

        label.setOpaque(true);
        label.setBackground(new Color(45, 48, 55));
    }

    private void refreshRoomCards() {

        if (roomGrid == null) {
            return;
        }

        roomGrid.removeAll();

        String search = searchField == null
                ? ""
                : searchField.getText().trim().toLowerCase();

        for (Room room : rooms) {

            boolean matchesSearch =
                    room.getRoomNumber().toLowerCase().contains(search)
                    || room.getRoomType().toLowerCase().contains(search);

            boolean matchesFilter =
                    currentFilter.equals("All Rooms")
                    || room.getStatus().equalsIgnoreCase(currentFilter);

            if (matchesSearch && matchesFilter) {
                roomGrid.add(createRoomCard(room));
            }
        }

        roomGrid.revalidate();
        roomGrid.repaint();

        updateStatistics();
    }

    private void updateStatistics() {

        if (totalLabel == null) {
            return;
        }

        int available = 0;
        int occupied = 0;
        int maintenance = 0;

        for (Room room : rooms) {

            if (room.getStatus().equalsIgnoreCase("Available")) {
                available++;
            } else if (room.getStatus().equalsIgnoreCase("Occupied")) {
                occupied++;
            } else if (room.getStatus().equalsIgnoreCase("Maintenance")) {
                maintenance++;
            }
        }

        totalLabel.setText(String.valueOf(rooms.size()));
        availableLabel.setText(String.valueOf(available));
        occupiedLabel.setText(String.valueOf(occupied));
        maintenanceLabel.setText(String.valueOf(maintenance));
    }

    private void addRoom() {

        JTextField number = new JTextField();
        JTextField type = new JTextField();
        JTextField price = new JTextField();

        JComboBox<String> status = new JComboBox<>(
                new String[]{"Available", "Occupied", "Maintenance"}
        );

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 10));
        form.setBackground(CARD);

        JLabel[] labels = {
            new JLabel("Room Number:"),
            new JLabel("Room Type:"),
            new JLabel("Price per Night:"),
            new JLabel("Status:")
        };

        for (JLabel label : labels) {
            label.setForeground(WHITE);
        }

        styleInput(number);
        styleInput(type);
        styleInput(price);
        styleCombo(status);

        form.add(labels[0]); form.add(number);
        form.add(labels[1]); form.add(type);
        form.add(labels[2]); form.add(price);
        form.add(labels[3]); form.add(status);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Add New Room",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String roomNumber = number.getText().trim();
            String roomType = type.getText().trim();
            double roomPrice = Double.parseDouble(price.getText().trim());

            if (roomNumber.isEmpty() || roomType.isEmpty() || roomPrice <= 0) {
                throw new IllegalArgumentException();
            }

            for (Room room : rooms) {
                if (room.getRoomNumber().equalsIgnoreCase(roomNumber)) {
                    JOptionPane.showMessageDialog(this, "Room number already exists.");
                    return;
                }
            }

            Room newRoom = new Room(
                    roomNumber,
                    roomType,
                    roomPrice,
                    String.valueOf(status.getSelectedItem())
            );

            rooms.add(newRoom);
            FileHandler.saveRooms(rooms);

            refreshRoomCards();
            selectRoom(newRoom);

            JOptionPane.showMessageDialog(this, "Room added successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid room information.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void editRoom() {

        if (selectedRoom == null) {
            JOptionPane.showMessageDialog(this, "Select a room first.");
            return;
        }

        JTextField number = new JTextField(selectedRoom.getRoomNumber());
        JTextField type = new JTextField(selectedRoom.getRoomType());
        JTextField price = new JTextField(String.valueOf(selectedRoom.getPricePerNight()));

        JComboBox<String> status = new JComboBox<>(
                new String[]{"Available", "Occupied", "Maintenance"}
        );

        status.setSelectedItem(selectedRoom.getStatus());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 10));
        form.setBackground(CARD);

        JLabel[] labels = {
            new JLabel("Room Number:"),
            new JLabel("Room Type:"),
            new JLabel("Price per Night:"),
            new JLabel("Status:")
        };

        for (JLabel label : labels) {
            label.setForeground(WHITE);
        }

        styleInput(number);
        styleInput(type);
        styleInput(price);
        styleCombo(status);

        form.add(labels[0]); form.add(number);
        form.add(labels[1]); form.add(type);
        form.add(labels[2]); form.add(price);
        form.add(labels[3]); form.add(status);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Edit Room",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String newNumber = number.getText().trim();
            String newType = type.getText().trim();
            double newPrice = Double.parseDouble(price.getText().trim());

            if (newNumber.isEmpty() || newType.isEmpty() || newPrice <= 0) {
                throw new IllegalArgumentException();
            }

            for (Room room : rooms) {
                if (room != selectedRoom
                        && room.getRoomNumber().equalsIgnoreCase(newNumber)) {
                    JOptionPane.showMessageDialog(this, "That room number already exists.");
                    return;
                }
            }

            Room updatedRoom = new Room(
                    newNumber,
                    newType,
                    newPrice,
                    String.valueOf(status.getSelectedItem())
            );

            int index = rooms.indexOf(selectedRoom);
            rooms.set(index, updatedRoom);

            FileHandler.saveRooms(rooms);

            selectedRoom = updatedRoom;

            refreshRoomCards();
            selectRoom(updatedRoom);

            JOptionPane.showMessageDialog(this, "Room updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid room information.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deleteRoom() {

        if (selectedRoom == null) {
            JOptionPane.showMessageDialog(this, "Select a room first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete Room "
                + selectedRoom.getRoomNumber() + "?",
                "Delete Room",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            rooms.remove(selectedRoom);
            FileHandler.saveRooms(rooms);

            selectedRoom = null;
            refreshRoomCards();

            detailImage.setIcon(null);
            detailImage.setText("No room selected");
            detailImage.setForeground(GRAY);
            detailImage.setOpaque(true);
            detailImage.setBackground(CARD);

            detailNumber.setText("Select a room");
            detailType.setText("-");
            detailPrice.setText("-");
            detailStatus.setText("-");
        }
    }

    private void styleInput(JTextField field) {

        field.setBackground(new Color(45, 48, 55));
        field.setForeground(WHITE);
        field.setCaretColor(ORANGE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 7, 5, 7)
        ));
    }

    private void styleCombo(JComboBox<String> combo) {

        combo.setBackground(CARD);
        combo.setForeground(WHITE);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }

    private void styleButton(JButton button, Color color) {

        button.setBackground(color);
        button.setForeground(WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 10));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
    }
}
