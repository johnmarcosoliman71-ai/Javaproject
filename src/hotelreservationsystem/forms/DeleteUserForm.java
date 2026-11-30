package hotelreservationsystem.forms;

import hotelreservationsystem.utilities.UserFileHandler;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class DeleteUserForm extends JFrame {

    private static final String STAFF = "Staff accounts";
    private static final String ADMIN = "Admin accounts";

    private final Color BACKGROUND = new Color(19, 21, 25);
    private final Color CARD = new Color(34, 37, 43);
    private final Color ORANGE = new Color(245, 158, 11);
    private final Color RED = new Color(220, 38, 38);
    private final Color GRAY = new Color(170, 170, 170);

    private final String currentAdmin;
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> userList = new JList<>(listModel);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{STAFF, ADMIN});
    private final JLabel status = new JLabel(" ");

    public DeleteUserForm(String currentAdmin) {

        this.currentAdmin = currentAdmin;

        setTitle("GrandStay Hotel - Delete User");
        setSize(520, 640);
        setMinimumSize(new Dimension(450, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(0, 15));
        main.setBackground(BACKGROUND);
        main.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Heading
        JLabel title = new JLabel("DELETE USER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(ORANGE);

        JLabel subtitle = new JLabel("Select an account and remove it from the system.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(GRAY);

        JPanel heading = new JPanel();
        heading.setBackground(BACKGROUND);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(subtitle);

        // Account type + list
        typeBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        typeBox.setBackground(BACKGROUND);
        typeBox.setForeground(Color.WHITE);

        userList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userList.setBackground(BACKGROUND);
        userList.setForeground(Color.WHITE);
        userList.setSelectionBackground(new Color(75, 58, 35));
        userList.setSelectionForeground(ORANGE);
        userList.setFixedCellHeight(36);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(userList);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(65, 68, 75)));

        status.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        status.setForeground(GRAY);

        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD);
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        card.add(typeBox, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(status, BorderLayout.SOUTH);

        // Buttons
        JButton deleteButton = new JButton("DELETE SELECTED");
        styleButton(deleteButton, RED, Color.WHITE);

        JButton closeButton = new JButton("CLOSE");
        styleButton(closeButton, ORANGE, Color.BLACK);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setBackground(BACKGROUND);
        buttons.add(deleteButton);
        buttons.add(closeButton);

        main.add(heading, BorderLayout.NORTH);
        main.add(card, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);
        add(main);

        typeBox.addActionListener(e -> loadUsers());
        deleteButton.addActionListener(e -> deleteSelected());
        closeButton.addActionListener(e -> dispose());

        loadUsers();
    }

    private boolean isAdminSelected() {
        return ADMIN.equals(typeBox.getSelectedItem());
    }

    private void loadUsers() {

        listModel.clear();

        if (isAdminSelected()) {
            List<String> admins = AdminHandler.listAdmins();
            for (String name : admins) {
                listModel.addElement(name);
            }
            status.setText(admins.isEmpty()
                    ? "No admin accounts found."
                    : admins.size() + " admin account(s)");
            return;
        }

        if (!UserFileHandler.fileExists()) {
            status.setText("Accounts file not found: " + UserFileHandler.FILE);
            return;
        }

        List<String> users = UserFileHandler.listUsers();
        for (String name : users) {
            listModel.addElement(name);
        }
        status.setText(users.isEmpty()
                ? "No staff accounts found."
                : users.size() + " staff account(s)");
    }

    private void deleteSelected() {

        String selected = userList.getSelectedValue();

        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.");
            return;
        }

        boolean admin = isAdminSelected();

        if (admin && selected.equalsIgnoreCase(currentAdmin)) {
            JOptionPane.showMessageDialog(this,
                    "You cannot delete the account you are logged in with.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete " + (admin ? "admin" : "staff") + " account \"" + selected
                        + "\"?\nThis cannot be undone.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean deleted = admin
                ? AdminHandler.deleteAdmin(selected)
                : UserFileHandler.deleteUser(selected);

        JOptionPane.showMessageDialog(this, deleted
                ? "Account deleted successfully."
                : "Unable to delete the account.");

        loadUsers();
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 42));
    }
}
