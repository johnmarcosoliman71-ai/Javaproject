package hotelreservationsystem.forms;

import hotelreservationsystem.model.Customer;
import hotelreservationsystem.utilities.FileHandler;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class CustomerForm extends JFrame {

    private final Color BACKGROUND = new Color(19, 21, 25);
    private final Color SIDEBAR = new Color(25, 27, 32);
    private final Color CARD = new Color(34, 37, 43);
    private final Color ORANGE = new Color(245, 158, 11);
    private final Color WHITE = new Color(245, 245, 245);
    private final Color GRAY = new Color(165, 170, 180);

    private ArrayList<Customer> customers = new ArrayList<>();

    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JLabel totalCustomersLabel;
    private JTextField searchField;

    private static final String FILE_NAME = "customers.csv";

    public CustomerForm() {

        setTitle("GrandStay Hotel - Customer Management");
        setSize(1250, 780);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        loadCustomers();

        add(createMainContent(), BorderLayout.CENTER);

        refreshTable();
    }

    // LOAD CUSTOMERS FROM CSV

    private void loadCustomers() {

        customers.clear();

        ArrayList<String> records =
                FileHandler.loadRecords(FILE_NAME);

        for (String record : records) {

            String[] data = record.split(",", -1);

            if (data.length >= 6) {

                customers.add(new Customer(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        data[5]
                ));
            }
        }
    }

    // SAVE CUSTOMERS TO CSV

    private void saveCustomers() {

        ArrayList<String> records = new ArrayList<>();

        for (Customer customer : customers) {

            records.add(
                    customer.getCustomerId() + "," +
                    customer.getFullName() + "," +
                    customer.getContactNumber() + "," +
                    customer.getEmailAddress() + "," +
                    customer.getHomeAddress() + "," +
                    customer.getDateRegistered()
            );
        }

        FileHandler.saveRecords(FILE_NAME, records);
    }

    private void addMenuButton(
            JPanel sidebar, String text, boolean active) {

        JButton button = new JButton(text);

        button.setMaximumSize(new Dimension(205, 44));
        button.setPreferredSize(new Dimension(205, 44));
        button.setHorizontalAlignment(SwingConstants.RIGHT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        button.setForeground(active ? ORANGE : WHITE);
        button.setBackground(active ? new Color(65, 48, 27) : SIDEBAR);

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        sidebar.add(button, BorderLayout.EAST);
        sidebar.add(Box.createVerticalStrut(7));
    }

    // MAIN CONTENT

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(BACKGROUND);
        main.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        main.add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(BACKGROUND);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(createWelcomePanel());
        content.add(Box.createVerticalStrut(20));
        content.add(createStatistics());
        content.add(Box.createVerticalStrut(20));
        content.add(createCustomerPanel());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        main.add(scroll, BorderLayout.CENTER);

        return main;
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);

        JLabel title = new JLabel("Customer Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(WHITE);

        JButton backButton = createButton("BACK TO DASHBOARD");
        backButton.setPreferredSize(new Dimension(185, 40));
        backButton.addActionListener(e -> dispose());

        header.add(title, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);

        return header;
    }

    private JPanel createWelcomePanel() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));

        JLabel title = new JLabel("Guest Directory");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(WHITE);

        JLabel description = new JLabel(
                "Register, organize, and manage your hotel customers.");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(GRAY);

        panel.add(title);
        panel.add(Box.createVerticalStrut(7));
        panel.add(description);

        return panel;
    }

    // STATISTICS

    private JPanel createStatistics() {

        JPanel stats = new JPanel(new GridLayout(1, 2, 15, 0));
        stats.setBackground(BACKGROUND);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel totalCard = createStatCard(
                "TOTAL CUSTOMERS", "0", "All registered customers");

        totalCustomersLabel = (JLabel) totalCard.getComponent(1);

        JPanel newCard = createStatCard(
                "CUSTOMER RECORDS",
                String.valueOf(customers.size()),
                "Saved customer records");

        stats.add(totalCard);
        stats.add(newCard);

        return stats;
    }

    private JPanel createStatCard(
            String title, String value, String description) {

        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 10));
        heading.setForeground(GRAY);

        JLabel number = new JLabel(value);
        number.setFont(new Font("Segoe UI", Font.BOLD, 28));
        number.setForeground(ORANGE);

        JLabel detail = new JLabel(description);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        detail.setForeground(GRAY);

        card.add(heading, BorderLayout.NORTH);
        card.add(number, BorderLayout.CENTER);
        card.add(detail, BorderLayout.SOUTH);

        return card;
    }

    // CUSTOMER TABLE

    private JPanel createCustomerPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 550));

        JLabel title = new JLabel("Registered Customers");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                "View and manage your customer records.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(GRAY);

        JPanel heading = new JPanel();
        heading.setBackground(CARD);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(CARD);

        searchField = createInputField();
        searchField.setToolTipText("Search customer");

        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                refreshTable();
            }
        });

        JButton addButton = createButton("+ ADD CUSTOMER");
        addButton.addActionListener(e -> openCustomerDialog(null));

        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(addButton, BorderLayout.EAST);

        String[] columns = {
            "CUSTOMER ID",
            "FULL NAME",
            "CONTACT NUMBER",
            "EMAIL ADDRESS",
            "DATE REGISTERED"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);
        customerTable.setRowHeight(42);
        customerTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        customerTable.setBackground(CARD);
        customerTable.setForeground(WHITE);
        customerTable.setGridColor(new Color(55, 58, 65));
        customerTable.setSelectionBackground(new Color(75, 58, 35));
        customerTable.setSelectionForeground(WHITE);
        customerTable.setShowVerticalLines(false);

        JTableHeader tableHeader = customerTable.getTableHeader();
        tableHeader.setPreferredSize(new Dimension(0, 40));
        tableHeader.setBackground(new Color(45, 48, 55));
        tableHeader.setForeground(ORANGE);
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 10));

        JScrollPane tableScroll = new JScrollPane(customerTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(
                new Color(55, 58, 65)));
        tableScroll.getViewport().setBackground(CARD);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(CARD);

        JButton refreshButton = createButton("REFRESH");
        JButton editButton = createButton("EDIT CUSTOMER");
        JButton deleteButton = createButton("DELETE CUSTOMER");

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadCustomers();
            refreshTable();
        });

        editButton.addActionListener(e -> editSelectedCustomer());
        deleteButton.addActionListener(e -> deleteSelectedCustomer());

        actions.add(refreshButton);
        actions.add(editButton);
        actions.add(deleteButton);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBackground(CARD);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(tableScroll, BorderLayout.CENTER);
        center.add(actions, BorderLayout.SOUTH);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    // BUTTON DESIGN

    private JButton createButton(String text) {

        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setBackground(ORANGE);
        button.setForeground(BACKGROUND);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(155, 40));

        return button;
    }

    // REFRESH TABLE

    private void refreshTable() {

        if (tableModel == null) return;

        tableModel.setRowCount(0);

        String keyword = searchField == null
                ? ""
                : searchField.getText().trim().toLowerCase();

        for (Customer customer : customers) {

            boolean matches =
                    customer.getCustomerId().toLowerCase().contains(keyword)
                    || customer.getFullName().toLowerCase().contains(keyword)
                    || customer.getContactNumber().toLowerCase().contains(keyword)
                    || customer.getEmailAddress().toLowerCase().contains(keyword);

            if (matches) {
                tableModel.addRow(new Object[]{
                    customer.getCustomerId(),
                    customer.getFullName(),
                    customer.getContactNumber(),
                    customer.getEmailAddress(),
                    customer.getDateRegistered()
                });
            }
        }

        if (totalCustomersLabel != null) {
            totalCustomersLabel.setText(String.valueOf(customers.size()));
        }
    }

    // CUSTOMER FORM

    private void openCustomerDialog(Customer existingCustomer) {

        boolean editing = existingCustomer != null;

        JDialog dialog = new JDialog(
                this,
                editing ? "Edit Customer" : "Register New Customer",
                true);

        dialog.setSize(470, 510);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 7));
        form.setBackground(CARD);
        form.setBorder(BorderFactory.createEmptyBorder(22, 25, 22, 25));

        JLabel title = new JLabel(
                editing ? "Update Customer Details" :
                "New Customer Registration");

        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(ORANGE);

        JTextField nameField = createInputField();
        JTextField contactField = createInputField();
        JTextField emailField = createInputField();
        JTextField addressField = createInputField();

        if (editing) {
            nameField.setText(existingCustomer.getFullName());
            contactField.setText(existingCustomer.getContactNumber());
            emailField.setText(existingCustomer.getEmailAddress());
            addressField.setText(existingCustomer.getHomeAddress());
        }

        form.add(title);

        addFormField(form, "Full Name *", nameField);
        addFormField(form, "Contact Number *", contactField);
        addFormField(form, "Email Address", emailField);
        addFormField(form, "Home Address *", addressField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setBackground(CARD);

        JButton saveButton = createButton(
                editing ? "UPDATE CUSTOMER" : "SAVE CUSTOMER");

        JButton cancelButton = createButton("CANCEL");
        cancelButton.setBackground(new Color(65, 68, 75));
        cancelButton.setForeground(WHITE);

        saveButton.addActionListener(e -> {

            String name = nameField.getText().trim();
            String contact = contactField.getText().trim();
            String email = emailField.getText().trim();
            String address = addressField.getText().trim();

            if (name.isEmpty() || contact.isEmpty() || address.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Please complete all required fields.");
                return;
            }

            if (!contact.matches("[0-9+\\- ]{7,20}")) {
                JOptionPane.showMessageDialog(dialog,
                        "Please enter a valid contact number.");
                return;
            }

            if (!email.isEmpty() &&
                    !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                JOptionPane.showMessageDialog(dialog,
                        "Please enter a valid email address.");
                return;
            }

            for (Customer customer : customers) {

                if ((!editing || !customer.getCustomerId().equals(
                        existingCustomer.getCustomerId()))
                        && customer.getContactNumber().equals(contact)) {

                    JOptionPane.showMessageDialog(dialog,
                            "This contact number is already registered.");
                    return;
                }
            }

            if (editing) {

                existingCustomer.setFullName(name);
                existingCustomer.setContactNumber(contact);
                existingCustomer.setEmailAddress(email);
                existingCustomer.setHomeAddress(address);

            } else {

                customers.add(new Customer(
                        generateCustomerId(),
                        name,
                        contact,
                        email,
                        address,
                        LocalDate.now().toString()
                ));
            }

            saveCustomers();
            refreshTable();

            JOptionPane.showMessageDialog(dialog,
                    editing ? "Customer updated successfully!" :
                    "Customer registered successfully!");

            dialog.dispose();
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttons.add(cancelButton);
        buttons.add(saveButton);

        form.add(buttons);

        dialog.add(form);
        dialog.setVisible(true);
    }

    private JTextField createInputField() {

        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBackground(BACKGROUND);
        field.setForeground(WHITE);
        field.setCaretColor(WHITE);

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 68, 75)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        return field;
    }

    private void addFormField(
            JPanel panel, String labelText, JTextField field) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(WHITE);

        panel.add(label);
        panel.add(field);
    }

    // GENERATE CUSTOMER ID

    private String generateCustomerId() {

        int highestNumber = 0;

        for (Customer customer : customers) {

            try {
                int number = Integer.parseInt(
                        customer.getCustomerId().substring(4));

                highestNumber = Math.max(highestNumber, number);

            } catch (NumberFormatException |
                     StringIndexOutOfBoundsException e) {
                // Ignore invalid IDs.
            }
        }

        return String.format("CUS-%03d", highestNumber + 1);
    }

    // EDIT CUSTOMER

    private void editSelectedCustomer() {

        int selectedRow = customerTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a customer first.");
            return;
        }

        String id = customerTable.getValueAt(selectedRow, 0).toString();

        for (Customer customer : customers) {

            if (customer.getCustomerId().equals(id)) {
                openCustomerDialog(customer);
                return;
            }
        }
    }

    // DELETE CUSTOMER

    private void deleteSelectedCustomer() {

        int selectedRow = customerTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a customer to delete.");
            return;
        }

        String id = customerTable.getValueAt(selectedRow, 0).toString();

        Customer selectedCustomer = null;

        for (Customer customer : customers) {
            if (customer.getCustomerId().equals(id)) {
                selectedCustomer = customer;
                break;
            }
        }

        if (selectedCustomer == null) return;

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete " +
                selectedCustomer.getFullName() + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {

            customers.remove(selectedCustomer);
            saveCustomers();
            refreshTable();

            JOptionPane.showMessageDialog(this,
                    "Customer deleted successfully!");
        }
    }
}