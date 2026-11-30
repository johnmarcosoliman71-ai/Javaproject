package hotelreservationsystem.forms;

import hotelreservationsystem.utilities.FileHandler;
import hotelreservationsystem.model.Room;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

public class ReservationForm extends JFrame {

    private final Color BACKGROUND = new Color(19, 21, 25);
    private final Color SIDEBAR = new Color(25, 27, 32);
    private final Color CARD = new Color(34, 37, 43);
    private final Color ORANGE = new Color(245, 158, 11);
    private final Color WHITE = new Color(245, 245, 245);
    private final Color GRAY = new Color(165, 170, 180);

    private JComboBox<String> customerBox;
    private JComboBox<String> roomBox;
    private JComboBox<String> paymentBox;

    private DatePickerField checkInPicker;
    private DatePickerField checkOutPicker;

    private JLabel nightsLabel;
    private JLabel priceLabel;
    private JLabel totalLabel;

    private double roomPrice = 0;

    public ReservationForm() {

        FileHandler.initializeFiles();

        setTitle("GrandStay - Room Reservation");
        setSize(1250, 780);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());
        add(createMainContent(), BorderLayout.CENTER);

        updatePrice();
    }
    

    

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(0, 20));

        main.setBackground(BACKGROUND);
        main.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        main.add(createHeader(), BorderLayout.NORTH);
        main.add(createReservationContent(), BorderLayout.CENTER);

        return main;
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);
        header.setPreferredSize(new Dimension(0, 65));

        JLabel title = new JLabel("Room Reservation");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                "Create and manage hotel room bookings"
        );

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(GRAY);

        JPanel heading = new JPanel();
        heading.setBackground(BACKGROUND);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        header.add(heading, BorderLayout.WEST);

        JButton backButton = new JButton("BACK TO DASHBOARD");
        styleButton(backButton, ORANGE, Color.BLACK);
        backButton.setPreferredSize(new Dimension(185, 40));
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> dispose());

        // Wrapper keeps the button at its set size instead of stretching
        JPanel backWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        backWrapper.setBackground(BACKGROUND);
        backWrapper.add(backButton);

        header.add(backWrapper, BorderLayout.EAST);

        return header;
    }

    private JPanel createReservationContent() {

        JPanel content = new JPanel();
        content.setBackground(BACKGROUND);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(createFormPanel());
        content.add(Box.createVerticalStrut(18));
        content.add(createSummaryPanel());
        content.add(Box.createVerticalStrut(18));
        content.add(createButtons());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setBackground(BACKGROUND);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BACKGROUND);
        wrapper.add(scroll, BorderLayout.CENTER);

        return wrapper;
    }

    // ================= CUSTOMER LOADING =================

    private void loadCustomersIntoComboBox() {

        customerBox.removeAllItems();
        customerBox.addItem("Select Customer");

        ArrayList<String> records =
                FileHandler.loadRecords("customers.csv");

        for (String record : records) {

            if (record.trim().isEmpty()) {
                continue;
            }

            String[] fields = FileHandler.parseCSV(record);

            // Customer ID, Full Name, Contact, Email, Address, Date Registered

            if (fields.length >= 2) {

                if (fields[0].trim().equalsIgnoreCase("Customer ID")) {
                    continue;
                }

                String name = fields[1].trim();

                if (!name.isEmpty()) {
                    customerBox.addItem(name);
                }
            }
        }
    }

    // ================= ROOM LOADING =================

    private void loadRoomsIntoComboBox() {

        roomBox.removeAllItems();
        roomBox.addItem("Select Room");

        ArrayList<Room> rooms = FileHandler.loadRooms();

        for (Room room : rooms) {

            if (room.getStatus().equalsIgnoreCase("Available")) {

                roomBox.addItem(
                        room.getRoomNumber() + " - " + room.getRoomType()
                );
            }
        }
    }

    // ================= FORM =================

    private JPanel createFormPanel() {

        JPanel panel = new JPanel(new GridLayout(3, 2, 20, 20));

        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(55, 58, 65)),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        customerBox = new JComboBox<>();
        loadCustomersIntoComboBox();

        roomBox = new JComboBox<>();
        loadRoomsIntoComboBox();

        styleComboBox(customerBox);
        styleComboBox(roomBox);

        checkInPicker = new DatePickerField(LocalDate.now());

        checkOutPicker = new DatePickerField(
                LocalDate.now().plusDays(1)
        );

        checkInPicker.setOnDateChanged(() -> {

            LocalDate checkIn = checkInPicker.getDate();

            if (!checkOutPicker.getDate().isAfter(checkIn)) {
                checkOutPicker.setDate(checkIn.plusDays(1));
            }

            calculateTotal(false);
        });

        checkOutPicker.setOnDateChanged(() ->
                calculateTotal(false)
        );

        panel.add(createField("CUSTOMER NAME", customerBox));
        panel.add(createField("ROOM NUMBER / TYPE", roomBox));

        panel.add(createField("CHECK-IN DATE", checkInPicker));
        panel.add(createField("CHECK-OUT DATE", checkOutPicker));

        panel.add(createField("RESERVATION STATUS", createStatusLabel()));

        paymentBox = createPaymentMethod();
        panel.add(createField("PAYMENT METHOD", paymentBox));

        roomBox.addActionListener(e -> updatePrice());

        return panel;
    }

    private JPanel createField(String title, JComponent component) {

        JPanel field = new JPanel();
        field.setBackground(CARD);
        field.setLayout(new BoxLayout(field, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(GRAY);

        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        component.setPreferredSize(new Dimension(250, 38));

        field.add(label);
        field.add(Box.createVerticalStrut(9));
        field.add(component);

        return field;
    }

    private JLabel createStatusLabel() {

        JLabel status = new JLabel("  PENDING");
        status.setOpaque(true);
        status.setBackground(new Color(75, 58, 35));
        status.setForeground(ORANGE);
        status.setFont(new Font("Segoe UI", Font.BOLD, 12));
        status.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        return status;
    }

    private JComboBox<String> createPaymentMethod() {

        JComboBox<String> payment = new JComboBox<>(
                new String[]{"Cash", "GCash", "Maya"}
        );

        styleComboBox(payment);

        return payment;
    }

    // ================= SUMMARY =================

    private JPanel createSummaryPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 3, 15, 0));

        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        nightsLabel = new JLabel("1 Night");
        priceLabel = new JLabel("₱0.00");
        totalLabel = new JLabel("₱0.00");

        panel.add(createSummaryCard("TOTAL NIGHTS", nightsLabel));
        panel.add(createSummaryCard("PRICE PER NIGHT", priceLabel));
        panel.add(createSummaryCard("TOTAL AMOUNT", totalLabel));

        return panel;
    }

    private JPanel createSummaryCard(String title, JLabel value) {

        JPanel card = new JPanel();
        card.setBackground(CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 10));
        heading.setForeground(GRAY);

        value.setFont(new Font("Segoe UI", Font.BOLD, 22));
        value.setForeground(ORANGE);

        card.add(heading);
        card.add(Box.createVerticalStrut(12));
        card.add(value);

        return card;
    }

    // ================= BUTTONS =================

    private JPanel createButtons() {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 5));
        panel.setBackground(BACKGROUND);

        JButton calculate = new JButton("CALCULATE");
        JButton clear = new JButton("CLEAR");
        JButton save = new JButton("SAVE RESERVATION");

        styleButton(calculate, CARD, ORANGE);
        styleButton(clear, new Color(75, 43, 35), WHITE);
        styleButton(save, ORANGE, Color.BLACK);

        calculate.addActionListener(e -> calculateTotal(true));
        clear.addActionListener(e -> clearForm());
        save.addActionListener(e -> saveReservation());

        panel.add(calculate);
        panel.add(clear);
        panel.add(save);

        return panel;
    }

    private void styleButton(JButton button, Color background, Color foreground) {

        button.setPreferredSize(new Dimension(165, 43));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
    }

    private void styleComboBox(JComboBox<String> combo) {

        combo.setBackground(CARD);
        combo.setForeground(WHITE);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }

    // ================= ROOM PRICE =================

    private void updatePrice() {

        if (roomBox == null || roomBox.getSelectedIndex() <= 0) {

            roomPrice = 0;

            if (priceLabel != null) {
                priceLabel.setText("₱0.00");
            }

            if (totalLabel != null) {
                totalLabel.setText("₱0.00");
            }

            return;
        }

        String selectedRoom = String.valueOf(roomBox.getSelectedItem());
        String roomNumber = selectedRoom.split(" - ")[0].trim();

        ArrayList<Room> rooms = FileHandler.loadRooms();

        roomPrice = 0;

        for (Room room : rooms) {

            if (room.getRoomNumber().equals(roomNumber)) {
                roomPrice = room.getPricePerNight();
                break;
            }
        }

        priceLabel.setText(String.format("₱%,.2f", roomPrice));

        calculateTotal(false);
    }

    // ================= AVAILABILITY =================

    private boolean isRoomAvailable(
            String selectedRoom,
            LocalDate newCheckIn,
            LocalDate newCheckOut) {

        String roomNumber = selectedRoom.split(" - ")[0].trim();

        // Confirm room exists and is currently Available
        ArrayList<Room> rooms = FileHandler.loadRooms();

        boolean foundRoom = false;

        for (Room room : rooms) {

            if (room.getRoomNumber().equals(roomNumber)) {

                foundRoom = true;

                if (!room.getStatus().equalsIgnoreCase("Available")) {
                    return false;
                }

                break;
            }
        }

        if (!foundRoom) {
            return false;
        }

        // Check existing reservations
        ArrayList<String> reservations =
                FileHandler.loadRecords("reservations.csv");

        for (String record : reservations) {

            if (record.trim().isEmpty()) {
                continue;
            }

            String[] fields = FileHandler.parseCSV(record);

            if (fields.length < 9) {
                continue;
            }

            // Skip header
            if (fields[0].trim().equalsIgnoreCase("Reservation ID")) {
                continue;
            }

            String existingRoom = fields[2].trim();
            String existingStatus = fields[8].trim();

            if (existingStatus.equalsIgnoreCase("Cancelled")) {
                continue;
            }

            String existingRoomNumber =
                    existingRoom.split(" - ")[0].trim();

            if (!existingRoomNumber.equals(roomNumber)) {
                continue;
            }

            try {

                LocalDate existingCheckIn = LocalDate.parse(fields[3].trim());
                LocalDate existingCheckOut = LocalDate.parse(fields[4].trim());

                boolean overlap =
                        newCheckIn.isBefore(existingCheckOut)
                        && newCheckOut.isAfter(existingCheckIn);

                if (overlap) {
                    return false;
                }

            } catch (Exception ignored) {
            }
        }

        return true;
    }

    // ================= CALCULATION =================

    private boolean calculateTotal(boolean showMessage) {

        LocalDate checkIn = checkInPicker.getDate();
        LocalDate checkOut = checkOutPicker.getDate();

        if (checkIn == null || checkOut == null) {
            return false;
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

        if (nights <= 0) {

            nightsLabel.setText("0 Nights");
            totalLabel.setText("₱0.00");

            if (showMessage) {
                JOptionPane.showMessageDialog(
                        this,
                        "Check-out date must be later than check-in date."
                );
            }

            return false;
        }

        nightsLabel.setText(
                nights + (nights == 1 ? " Night" : " Nights")
        );

        double total = nights * roomPrice;

        totalLabel.setText(String.format("₱%,.2f", total));

        return true;
    }

    // ================= SAVE RESERVATION =================

    private void saveReservation() {

        String customer = (String) customerBox.getSelectedItem();
        String room = (String) roomBox.getSelectedItem();

        if (customerBox.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer.");
            return;
        }

        if (roomBox.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a room.");
            return;
        }

        LocalDate checkIn = checkInPicker.getDate();
        LocalDate checkOut = checkOutPicker.getDate();

        if (checkIn == null || checkOut == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select both reservation dates."
            );
            return;
        }

        if (checkIn.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Check-in date cannot be in the past."
            );
            return;
        }

        if (!checkOut.isAfter(checkIn)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Check-out date must be after check-in."
            );
            return;
        }

        if (!calculateTotal(true)) {
            return;
        }

        if (!isRoomAvailable(room, checkIn, checkOut)) {

            JOptionPane.showMessageDialog(
                    this,
                    "This room is unavailable for the selected dates.\n"
                    + "Please choose another room or date.",
                    "Room Unavailable",
                    JOptionPane.WARNING_MESSAGE
            );

            loadRoomsIntoComboBox();
            updatePrice();
            return;
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double total = nights * roomPrice;

        String paymentMethod = (String) paymentBox.getSelectedItem();

        try {

            ArrayList<String> records =
                    FileHandler.loadRecords("reservations.csv");

            int highestID = 0;

            for (String existing : records) {

                if (existing.trim().isEmpty()) {
                    continue;
                }

                String[] fields = FileHandler.parseCSV(existing);

                if (fields.length == 0) {
                    continue;
                }

                if (fields[0].trim().equalsIgnoreCase("Reservation ID")) {
                    continue;
                }

                String id = fields[0].trim();

                if (id.startsWith("RES-")) {
                    try {
                        int number = Integer.parseInt(id.substring(4));

                        if (number > highestID) {
                            highestID = number;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            String reservationID = String.format("RES-%04d", highestID + 1);

            String record =
                    csv(reservationID) + "," +
                    csv(customer) + "," +
                    csv(room) + "," +
                    csv(checkIn.toString()) + "," +
                    csv(checkOut.toString()) + "," +
                    csv(String.valueOf(nights)) + "," +
                    csv(String.valueOf(roomPrice)) + "," +
                    csv(String.valueOf(total)) + "," +
                    csv("Pending") + "," +
                    csv(paymentMethod);

            FileHandler.appendRecord("reservations.csv", record);

            JOptionPane.showMessageDialog(
                    this,
                    "Reservation saved successfully!\n\n"
                    + "Reservation ID: " + reservationID
                    + "\nCustomer: " + customer
                    + "\nRoom: " + room
                    + "\nCheck-in: " + checkIn
                    + "\nCheck-out: " + checkOut
                    + "\nTotal Nights: " + nights
                    + "\nTotal Amount: " + String.format("₱%,.2f", total)
                    + "\nStatus: Pending",
                    "Reservation Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to save reservation.\n" + e.getMessage(),
                    "Saving Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    private String csv(String value) {

        if (value == null) {
            value = "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // ================= CLEAR FORM =================

    private void clearForm() {

        if (customerBox.getItemCount() > 0) {
            customerBox.setSelectedIndex(0);
        }

        if (roomBox.getItemCount() > 0) {
            roomBox.setSelectedIndex(0);
        }

        if (paymentBox.getItemCount() > 0) {
            paymentBox.setSelectedIndex(0);
        }

        checkInPicker.setDate(LocalDate.now());
        checkOutPicker.setDate(LocalDate.now().plusDays(1));

        updatePrice();
    }

    // ================= DATE PICKER =================

    private class DatePickerField extends JPanel {

        private final JTextField dateField;
        private LocalDate selectedDate;
        private Runnable dateChanged;

        public DatePickerField(LocalDate initialDate) {

            setLayout(new BorderLayout(5, 0));
            setBackground(CARD);

            selectedDate = initialDate;

            dateField = new JTextField(selectedDate.toString());
            dateField.setEditable(false);
            dateField.setBackground(new Color(45, 48, 55));
            dateField.setForeground(WHITE);
            dateField.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            dateField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(65, 68, 75)),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));

            JButton calendarButton = new JButton("SELECT");

            calendarButton.setBackground(ORANGE);
            calendarButton.setForeground(Color.BLACK);
            calendarButton.setFont(new Font("Segoe UI", Font.BOLD, 10));
            calendarButton.setFocusPainted(false);
            calendarButton.setBorderPainted(false);

            calendarButton.addActionListener(e -> openCalendar());

            add(dateField, BorderLayout.CENTER);
            add(calendarButton, BorderLayout.EAST);
        }

        public LocalDate getDate() {
            return selectedDate;
        }

        public void setDate(LocalDate date) {

            selectedDate = date;
            dateField.setText(date.toString());

            if (dateChanged != null) {
                dateChanged.run();
            }
        }

        public void setOnDateChanged(Runnable action) {
            dateChanged = action;
        }

        private void openCalendar() {

            LocalDate minimumDate = LocalDate.now();

            if (this == checkOutPicker) {
                minimumDate = checkInPicker.getDate().plusDays(1);
            }

            showCalendar(this, minimumDate);
        }
    }

    private void showCalendar(
            DatePickerField picker,
            LocalDate minimumDate) {

        LocalDate currentDate = picker.getDate();

        final YearMonth[] displayedMonth = {
            YearMonth.from(currentDate)
        };

        JDialog dialog = new JDialog(this, "Select Date", true);

        dialog.setSize(400, 460);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel calendar = new JPanel(new BorderLayout(5, 10));

        calendar.setBackground(CARD);
        calendar.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel monthHeader = new JPanel(new BorderLayout());
        monthHeader.setBackground(CARD);

        JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setForeground(WHITE);
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));

        JButton previous = new JButton("<");
        JButton next = new JButton(">");

        styleCalendarButton(previous);
        styleCalendarButton(next);

        previous.addActionListener(e -> {

            YearMonth previousMonth = displayedMonth[0].minusMonths(1);

            if (!previousMonth.atEndOfMonth().isBefore(minimumDate)) {

                displayedMonth[0] = previousMonth;

                refreshCalendar(
                        calendar, monthLabel, displayedMonth[0],
                        picker, minimumDate, dialog
                );
            }
        });

        next.addActionListener(e -> {

            displayedMonth[0] = displayedMonth[0].plusMonths(1);

            refreshCalendar(
                    calendar, monthLabel, displayedMonth[0],
                    picker, minimumDate, dialog
            );
        });

        monthHeader.add(previous, BorderLayout.WEST);
        monthHeader.add(monthLabel, BorderLayout.CENTER);
        monthHeader.add(next, BorderLayout.EAST);

        calendar.add(monthHeader, BorderLayout.NORTH);

        refreshCalendar(
                calendar, monthLabel, displayedMonth[0],
                picker, minimumDate, dialog
        );

        dialog.add(calendar, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void refreshCalendar(
            JPanel calendar,
            JLabel monthLabel,
            YearMonth month,
            DatePickerField picker,
            LocalDate minimumDate,
            JDialog dialog) {

        monthLabel.setText(month.getMonth().toString() + " " + month.getYear());

        Component oldCalendar = calendar.getComponentCount() > 1
                ? calendar.getComponent(1) : null;

        if (oldCalendar != null) {
            calendar.remove(oldCalendar);
        }

        JPanel daysPanel = new JPanel(new GridLayout(7, 7, 5, 5));

        daysPanel.setBackground(CARD);
        daysPanel.setPreferredSize(new Dimension(350, 300));

        String[] weekdays = {
            "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"
        };

        for (String day : weekdays) {

            JLabel label = new JLabel(day, SwingConstants.CENTER);
            label.setForeground(ORANGE);
            label.setFont(new Font("Segoe UI", Font.BOLD, 11));

            daysPanel.add(label);
        }

        LocalDate firstDay = month.atDay(1);
        int startDay = firstDay.getDayOfWeek().getValue();

        for (int i = 1; i < startDay; i++) {
            daysPanel.add(new JLabel(""));
        }

        for (int day = 1; day <= month.lengthOfMonth(); day++) {

            LocalDate date = month.atDay(day);

            JButton dateButton = new JButton(String.valueOf(day));

            dateButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            dateButton.setFocusPainted(false);
            dateButton.setBorderPainted(false);

            boolean disabled = date.isBefore(minimumDate);
            dateButton.setEnabled(!disabled);

            if (date.equals(picker.getDate())) {
                dateButton.setBackground(ORANGE);
                dateButton.setForeground(Color.BLACK);
            } else {
                dateButton.setBackground(new Color(45, 48, 55));
                dateButton.setForeground(disabled ? Color.GRAY : WHITE);
            }

            dateButton.addActionListener(e -> {
                picker.setDate(date);
                dialog.dispose();
            });

            daysPanel.add(dateButton);
        }

        calendar.add(daysPanel, BorderLayout.CENTER);
        calendar.revalidate();
        calendar.repaint();
    }

    private void styleCalendarButton(JButton button) {

        button.setBackground(new Color(75, 43, 35));
        button.setForeground(ORANGE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ReservationForm().setVisible(true);
        });
    }
}