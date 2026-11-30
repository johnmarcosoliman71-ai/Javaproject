package hotelreservationsystem.forms;

import hotelreservationsystem.utilities.TextLimit;
import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;

public class AdminRegistrationForm extends JFrame {

    private static final int MIN_PASSWORD = 8;
    private static final int MAX_PASSWORD = 20;

    private final Color BACKGROUND = new Color(23, 23, 23);
    private final Color FIELD = new Color(41, 41, 41);
    private final Color ORANGE = new Color(245, 158, 11);

    public AdminRegistrationForm() {

        setTitle("Hotel Reservation System - Admin Sign Up");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(BACKGROUND);
        setLayout(null);

        JLabel lblTitle = new JLabel("CREATE ADMIN ACCOUNT");
        lblTitle.setBounds(40, 25, 320, 35);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(ORANGE);
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblTitle);

        add(createLabel("Admin Username", 80));
        JTextField txtUsername = new JTextField();
        txtUsername.setBounds(55, 105, 280, 36);
        styleField(txtUsername);
        add(txtUsername);

        add(createLabel("Password", 150));
        JPasswordField txtPassword = new JPasswordField();
        txtPassword.setBounds(55, 175, 280, 36);
        styleField(txtPassword);
        add(txtPassword);

        add(createLabel("Confirm Password", 220));
        JPasswordField txtConfirm = new JPasswordField();
        txtConfirm.setBounds(55, 245, 280, 36);
        styleField(txtConfirm);
        add(txtConfirm);

        JCheckBox chkShow = new JCheckBox("Show passwords");
        chkShow.setBounds(55, 287, 280, 20);
        chkShow.setBackground(BACKGROUND);
        chkShow.setForeground(Color.LIGHT_GRAY);
        chkShow.setFocusPainted(false);
        chkShow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(chkShow);

        char defaultEcho = txtPassword.getEchoChar();
        chkShow.addActionListener(e -> {
            char echo = chkShow.isSelected() ? (char) 0 : defaultEcho;
            txtPassword.setEchoChar(echo);
            txtConfirm.setEchoChar(echo);
        });

        TextLimit.apply(txtUsername, 20);
        TextLimit.apply(txtPassword, MAX_PASSWORD);
        TextLimit.apply(txtConfirm, MAX_PASSWORD);

        JButton btnRegister = new JButton("REGISTER ADMIN");
        btnRegister.setBounds(55, 320, 280, 40);
        btnRegister.setBackground(ORANGE);
        btnRegister.setForeground(Color.BLACK);
        btnRegister.setFocusPainted(false);
        btnRegister.setBorderPainted(false);
        add(btnRegister);

        JButton btnBack = new JButton("BACK TO ADMIN LOGIN");
        btnBack.setBounds(55, 375, 280, 30);
        btnBack.setForeground(ORANGE);
        btnBack.setBackground(BACKGROUND);
        btnBack.setBorderPainted(false);
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(btnBack);

        btnBack.addActionListener(e -> dispose());

        btnRegister.addActionListener(e -> {

            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            String confirm = new String(txtConfirm.getPassword());

            if (username.isEmpty() || password.isEmpty()
                    || confirm.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
                return;
            }

            if (username.contains(",")) {
                JOptionPane.showMessageDialog(this,
                        "Username cannot contain a comma.");
                return;
            }

            if (password.length() < MIN_PASSWORD
                    || password.length() > MAX_PASSWORD) {
                JOptionPane.showMessageDialog(this,
                        "Password must be " + MIN_PASSWORD + " to "
                        + MAX_PASSWORD + " characters long.");
                return;
            }

            if (!password.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match.");
                return;
            }

            if (AdminHandler.adminExists(username)) {
                JOptionPane.showMessageDialog(this, "Username already exists.");
                return;
            }

            if (!AdminHandler.saveAdmin(username, password)) {
                JOptionPane.showMessageDialog(this,
                        "Unable to save the admin account. Please try again.");
                return;
            }

            JOptionPane.showMessageDialog(this,
                    "Admin account registered successfully!");
            dispose();
        });
    }

    private JLabel createLabel(String text, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(55, y, 280, 25);
        label.setForeground(Color.WHITE);
        return label;
    }

    private void styleField(JTextComponent field) {
        field.setBackground(FIELD);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
    }
}
