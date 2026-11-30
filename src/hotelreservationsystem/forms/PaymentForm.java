
package hotelreservationsystem.forms;

import hotelreservationsystem.model.Payment;
import hotelreservationsystem.utilities.FileHandler;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

public class PaymentForm extends JFrame {

    private final Color BACKGROUND = new Color(19, 21, 25);
    private final Color CARD = new Color(34, 37, 43);
    private final Color ORANGE = new Color(245, 158, 11);
    private final Color WHITE = Color.WHITE;
    private final Color GRAY = new Color(170, 170, 170);

    private JComboBox<ReservationItem> reservationBox;
    private JComboBox<String> methodBox;

    private JTextField customerField;
    private JTextField roomField;
    private JTextField totalField;
    private JTextField amountField;
    private JTextField balanceField;
    private JTextField dateField;

    private JLabel statusLabel;

    private double reservationTotal = 0;
    private double amountAlreadyPaid = 0;
    private double remainingBalance = 0;

    public PaymentForm() {

        FileHandler.initializeFiles();

        setTitle("GrandStay - Payment Recording");
        setSize(850, 900);
        setMinimumSize(new Dimension(750, 750));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initializeComponents();
        loadReservations();
    }

    private void initializeComponents() {

        JPanel mainPanel = new JPanel();

        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(35, 45, 30, 45));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("PAYMENT RECORDING");

        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(ORANGE);

        JLabel subtitle = new JLabel(
                "Record customer payments and balances"
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(GRAY);

        mainPanel.add(title);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(subtitle);
        mainPanel.add(Box.createVerticalStrut(25));

        reservationBox = new JComboBox<>();

        customerField = createField();
        roomField = createField();
        totalField = createField();
        amountField = createField();
        balanceField = createField();
        dateField = createField();

        customerField.setEditable(false);
        roomField.setEditable(false);
        totalField.setEditable(false);
        balanceField.setEditable(false);
        dateField.setEditable(false);

        dateField.setText(LocalDate.now().toString());

        methodBox = new JComboBox<>(
                new String[]{
                    "Select Payment Method",
                    "Cash",
                    "GCash",
                    "Maya"
                }
        );

        methodBox.setFont(new Font("Arial", Font.PLAIN, 16));
        methodBox.setBackground(CARD);
        methodBox.setForeground(WHITE);

        statusLabel = new JLabel("Unpaid");

        statusLabel.setFont(new Font("Arial", Font.BOLD, 22));
        statusLabel.setForeground(new Color(255, 90, 90));

        addField(mainPanel, "SELECT RESERVATION", reservationBox);

        JButton refreshButton = new JButton("REFRESH RESERVATIONS");
        refreshButton.setBackground(ORANGE);
        refreshButton.setForeground(Color.BLACK);
        refreshButton.setFocusPainted(false);

        refreshButton.addActionListener(e -> loadReservations());

        refreshButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPanel.add(refreshButton);
        mainPanel.add(Box.createVerticalStrut(20));

        addField(mainPanel, "CUSTOMER NAME", customerField);
        addField(mainPanel, "ROOM NUMBER", roomField);
        addField(mainPanel, "TOTAL RESERVATION AMOUNT", totalField);
        addField(mainPanel, "AMOUNT PAID", amountField);
        addField(mainPanel, "REMAINING BALANCE", balanceField);
        addField(mainPanel, "PAYMENT METHOD", methodBox);
        addField(mainPanel, "PAYMENT DATE", dateField);

        JLabel statusTitle = createLabel("PAYMENT STATUS");

        statusTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPanel.add(statusTitle);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(statusLabel);
        mainPanel.add(Box.createVerticalStrut(25));

        JScrollPane scrollPane = new JScrollPane(mainPanel);

        scrollPane.setBorder(null);
        scrollPane.setBackground(BACKGROUND);
        scrollPane.getViewport().setBackground(BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);

        JButton saveButton = new JButton("SAVE PAYMENT");

        saveButton.setFont(new Font("Arial", Font.BOLD, 18));
        saveButton.setForeground(Color.BLACK);
        saveButton.setBackground(ORANGE);
        saveButton.setFocusPainted(false);
        saveButton.setBorderPainted(false);
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveButton.setPreferredSize(new Dimension(300, 55));

        JPanel footer = new JPanel(new BorderLayout());

        footer.setBackground(BACKGROUND);
        footer.setBorder(new EmptyBorder(15, 45, 20, 45));
        footer.add(saveButton, BorderLayout.CENTER);

        setLayout(new BorderLayout());

        add(scrollPane, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        reservationBox.addActionListener(
                e -> updateReservationDetails()
        );

        amountField.getDocument().addDocumentListener(
                new DocumentListener() {

            public void insertUpdate(DocumentEvent e) {
                updatePaymentStatus();
            }

            public void removeUpdate(DocumentEvent e) {
                updatePaymentStatus();
            }

            public void changedUpdate(DocumentEvent e) {
                updatePaymentStatus();
            }
        });

        saveButton.addActionListener(e -> savePayment());
    }

    private JTextField createField() {

        JTextField field = new JTextField();

        field.setFont(new Font("Arial", Font.PLAIN, 17));
        field.setBackground(CARD);
        field.setForeground(WHITE);
        field.setCaretColor(WHITE);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(65, 68, 75)
                        ),
                        new EmptyBorder(12, 15, 12, 15)
                )
        );

        field.setPreferredSize(new Dimension(500, 50));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        return field;
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(GRAY);

        return label;
    }

    private void addField(
            JPanel panel,
            String title,
            JComponent component) {

        JLabel label = createLabel(title);

        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        component.setPreferredSize(new Dimension(500, 50));
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        if (component instanceof JComboBox) {
            component.setFont(new Font("Arial", Font.PLAIN, 16));
        }

        panel.add(label);
        panel.add(Box.createVerticalStrut(9));
        panel.add(component);
        panel.add(Box.createVerticalStrut(22));
    }

    // LOAD RESERVATIONS

    private void loadReservations() {

        String previouslySelectedId = null;

        ReservationItem previous =
                (ReservationItem) reservationBox.getSelectedItem();

        if (previous != null) {
            previouslySelectedId = previous.id;
        }

        reservationBox.removeAllItems();

        try {

            ArrayList<String> records =
                    FileHandler.loadRecords("reservations.csv");

            for (String line : records) {

                ArrayList<String> data = parseCSV(line);

                if (data.size() < 10) {
                    continue;
                }

                String reservationId = data.get(0);
                String customer = data.get(1);
                String room = data.get(2);

                double total;

                try {
                    total = Double.parseDouble(data.get(7));
                } catch (NumberFormatException e) {
                    continue;
                }

                ReservationItem item = new ReservationItem(
                        reservationId,
                        customer,
                        room,
                        total
                );

                reservationBox.addItem(item);
            }

            if (previouslySelectedId != null) {

                for (int i = 0; i < reservationBox.getItemCount(); i++) {

                    ReservationItem item = reservationBox.getItemAt(i);

                    if (item.id.equals(previouslySelectedId)) {
                        reservationBox.setSelectedIndex(i);
                        break;
                    }
                }
            }

            if (reservationBox.getItemCount() > 0) {
                updateReservationDetails();
            } else {
                clearFields();

                JOptionPane.showMessageDialog(
                        this,
                        "No reservations found.\nPlease save a reservation first.",
                        "No Reservations",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load reservations: " + e.getMessage()
            );
        }
    }

    // CSV PARSER - SUPPORTS QUOTED VALUES

    private ArrayList<String> parseCSV(String line) {

        ArrayList<String> values = new ArrayList<>();

        StringBuilder value = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char current = line.charAt(i);

            if (current == '"') {

                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    value.append('"');
                    i++;

                } else {

                    insideQuotes = !insideQuotes;
                }

            } else if (current == ',' && !insideQuotes) {

                values.add(value.toString().trim());
                value.setLength(0);

            } else {

                value.append(current);
            }
        }

        values.add(value.toString().trim());

        return values;
    }

    // UPDATE RESERVATION DETAILS

    private void updateReservationDetails() {

        ReservationItem selected =
                (ReservationItem) reservationBox.getSelectedItem();

        if (selected == null) {
            clearFields();
            return;
        }

        customerField.setText(selected.customer);
        roomField.setText(selected.room);

        totalField.setText(
                String.format("PHP %.2f", selected.total)
        );

        reservationTotal = selected.total;

        calculateAmountAlreadyPaid(selected.id);

        remainingBalance =
                reservationTotal - amountAlreadyPaid;

        if (remainingBalance < 0) {
            remainingBalance = 0;
        }

        balanceField.setText(
                String.format("PHP %.2f", remainingBalance)
        );

        amountField.setText("");

        updatePaymentStatus();
    }

    // CALCULATE PREVIOUS PAYMENTS

    private void calculateAmountAlreadyPaid(String reservationId) {

        amountAlreadyPaid = 0;

        try {

            for (String line :
                    FileHandler.loadRecords("payments.csv")) {

                ArrayList<String> data = parseCSV(line);

                if (data.size() < 7) {
                    continue;
                }

                String savedReservationId = data.get(1);

                if (savedReservationId.equals(reservationId)) {

                    double paid = Double.parseDouble(data.get(4));

                    amountAlreadyPaid += paid;
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to calculate previous payments: "
                    + e.getMessage()
            );
        }
    }

    // PAYMENT STATUS

    private void updatePaymentStatus() {

        String amountText = amountField.getText().trim();

        double newPayment = 0;

        try {

            if (!amountText.isEmpty()) {
                newPayment = Double.parseDouble(amountText);
            }

        } catch (NumberFormatException e) {

            statusLabel.setText("Invalid Amount");
            statusLabel.setForeground(Color.RED);

            return;
        }

        double totalPaid = amountAlreadyPaid + newPayment;

        double balance = reservationTotal - totalPaid;

        if (totalPaid <= 0) {

            statusLabel.setText("Unpaid");
            statusLabel.setForeground(new Color(255, 90, 90));

        } else if (balance > 0.009) {

            statusLabel.setText("Partially Paid");
            statusLabel.setForeground(ORANGE);

        } else {

            statusLabel.setText("Paid");
            statusLabel.setForeground(new Color(70, 200, 120));
        }
    }

    // SAVE PAYMENT

    private void savePayment() {

        ReservationItem selected =
                (ReservationItem) reservationBox.getSelectedItem();

        if (selected == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a reservation."
            );

            return;
        }

        String amountText = amountField.getText().trim();

        if (amountText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter the amount paid."
            );

            return;
        }

        double amount;

        try {

            amount = Double.parseDouble(amountText);

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid payment amount."
            );

            return;
        }

        if (amount <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Payment amount must be greater than zero."
            );

            return;
        }

        remainingBalance =
                reservationTotal - amountAlreadyPaid;

        if (remainingBalance <= 0.009) {

            JOptionPane.showMessageDialog(
                    this,
                    "This reservation is already fully paid."
            );

            return;
        }

        if (amount > remainingBalance + 0.009) {

            JOptionPane.showMessageDialog(
                    this,
                    String.format(
                            "Payment exceeds the remaining balance.\nRemaining balance: PHP %.2f",
                            remainingBalance
                    )
            );

            return;
        }

        String method = (String) methodBox.getSelectedItem();

        if (method == null
                || method.equals("Select Payment Method")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a payment method."
            );

            return;
        }

        String paymentId = "PAY-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();

        String paymentDate = LocalDate.now().toString();

        Payment payment = new Payment(
                paymentId,
                selected.id,
                selected.customer,
                selected.room,
                amount,
                method,
                paymentDate
        );

        String record =
                csv(payment.getPaymentId()) + "," +
                csv(payment.getReservationId()) + "," +
                csv(payment.getCustomerName()) + "," +
                csv(payment.getRoomNumber()) + "," +
                payment.getAmountPaid() + "," +
                csv(payment.getPaymentMethod()) + "," +
                csv(payment.getPaymentDate());

        try {

            FileHandler.appendRecord("payments.csv", record);

            // Generate the receipt for this payment
            String receiptFile = saveReceipt(
                    paymentId,
                    selected.id,
                    selected.customer,
                    selected.room,
                    method,
                    paymentDate,
                    reservationTotal,
                    amountAlreadyPaid,
                    amount
            );

            JOptionPane.showMessageDialog(
                    this,
                    "PAYMENT SUCCESSFUL!\n\n" +
                    "Payment ID: " + paymentId +
                    "\nReservation ID: " + selected.id +
                    "\nCustomer: " + selected.customer +
                    "\nRoom: " + selected.room +
                    "\nAmount Paid: PHP " +
                    String.format("%.2f", amount) +
                    "\nPayment Method: " + method +
                    "\nPayment Date: " + paymentDate +
                    "\n\nReceipt: " + (receiptFile != null
                            ? "saved as " + receiptFile
                            : "could not be saved")
            );

            updateReservationDetails();

            methodBox.setSelectedIndex(0);

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to save payment: " + e.getMessage()
            );
        }
    }

    // RECEIPT GENERATOR
    // Saves data/receipts/<paymentId>.txt so it appears in Receipt Management

    private String saveReceipt(
            String paymentId,
            String reservationId,
            String customer,
            String room,
            String method,
            String paymentDate,
            double total,
            double previouslyPaid,
            double amount) {

        double newBalance = total - previouslyPaid - amount;

        if (newBalance < 0) {
            newBalance = 0;
        }

        String status = newBalance > 0.009 ? "Partially Paid" : "Paid";

        String content =
                "Payment ID        : " + paymentId + "\n" +
                "Reservation ID    : " + reservationId + "\n" +
                "Customer          : " + customer + "\n" +
                "Room              : " + room + "\n" +
                "Payment Date      : " + paymentDate + "\n" +
                "Payment Method    : " + method + "\n" +
                "\n" +
                String.format("Reservation Total : PHP %.2f%n", total) +
                String.format("Previously Paid   : PHP %.2f%n", previouslyPaid) +
                String.format("Amount Paid       : PHP %.2f%n", amount) +
                String.format("Remaining Balance : PHP %.2f%n", newBalance) +
                "Status            : " + status + "\n";

        try {

            File folder = new File("data/receipts");

            if (!folder.exists()) {
                folder.mkdirs();
            }

            File file = new File(folder, paymentId + ".txt");

            Files.writeString(file.toPath(), content);

            return file.getName();

        } catch (IOException e) {

            return null;
        }
    }

    // CSV WRITER

    private String csv(String value) {

        if (value == null) {
            value = "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // CLEAR FIELDS

    private void clearFields() {

        customerField.setText("");
        roomField.setText("");
        totalField.setText("");
        amountField.setText("");
        balanceField.setText("");

        statusLabel.setText("Unpaid");
        statusLabel.setForeground(WHITE);

        reservationTotal = 0;
        amountAlreadyPaid = 0;
        remainingBalance = 0;
    }

    // RESERVATION ITEM

    private static class ReservationItem {

        String id;
        String customer;
        String room;
        double total;

        ReservationItem(
                String id,
                String customer,
                String room,
                double total) {

            this.id = id;
            this.customer = customer;
            this.room = room;
            this.total = total;
        }

        @Override
        public String toString() {

            return id + " - " + customer + " - " + room;
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new PaymentForm().setVisible(true);
        });
    }
}
