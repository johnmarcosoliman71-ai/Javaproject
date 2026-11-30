package hotelreservationsystem.forms;

import hotelreservationsystem.utilities.AdminHandler;
import hotelreservationsystem.utilities.TextLimit;
import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;

public class AdminLoginForm extends JFrame {

    private static final int MIN_PASSWORD = 8;
    private static final int MAX_PASSWORD = 20;

    private final Color BACKGROUND = new Color(23, 23, 23);
    private final Color FIELD = new Color(41, 41, 41);
    private final Color ORANGE = new Color(245, 158, 11);

    public AdminLoginForm() {

        setTitle("Hotel Reservation System - Admin Login");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(BACKGROUND);
        setLayout(null);

        JButton btnBack = new JButton("< USER LOGIN");
        btnBack.setBounds(10, 10, 130, 26);
        styleLink(btnBack);
        add(btnBack);

        JLabel lblTitle = new JLabel("ADMIN PORTAL");
        lblTitle.setBounds(40, 50, 320, 35);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(ORANGE);
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblTitle);

        JLabel lblSubtitle = new JLabel("ADMIN LOGIN");
        lblSubtitle.setBounds(40, 90, 320, 25);
        lblSubtitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSubtitle.setForeground(Color.WHITE);
        lblSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblSubtitle);

        JLabel lblUsername = new JLabel("Admin Username");
        lblUsername.setBounds(55, 155, 280, 25);
        lblUsername.setForeground(Color.WHITE);
        add(lblUsername);

        JTextField txtUsername = new JTextField();
        txtUsername.setBounds(55, 185, 280, 38);
        styleField(txtUsername);
        add(txtUsername);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setBounds(55, 240, 280, 25);
        lblPassword.setForeground(Color.WHITE);
        add(lblPassword);

        JPasswordField txtPassword = new JPasswordField();
        txtPassword.setBounds(55, 270, 280, 38);
        styleField(txtPassword);
        add(txtPassword);

        JCheckBox chkShow = new JCheckBox("Show password");
        chkShow.setBounds(55, 311, 280, 20);
        chkShow.setBackground(BACKGROUND);
        chkShow.setForeground(Color.LIGHT_GRAY);
        chkShow.setFocusPainted(false);
        chkShow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(chkShow);

        char defaultEcho = txtPassword.getEchoChar();
        chkShow.addActionListener(e ->
                txtPassword.setEchoChar(chkShow.isSelected() ? (char) 0 : defaultEcho));

        TextLimit.apply(txtUsername, 20);
        TextLimit.apply(txtPassword, MAX_PASSWORD);

        JButton btnLogin = new JButton("ADMIN LOGIN");
        btnLogin.setBounds(55, 335, 280, 40);
        btnLogin.setBackground(ORANGE);
        btnLogin.setForeground(Color.BLACK);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        add(btnLogin);
        getRootPane().setDefaultButton(btnLogin);

        JLabel lblRegister = new JLabel("Need an admin account?");
        lblRegister.setBounds(55, 395, 280, 20);
        lblRegister.setForeground(Color.LIGHT_GRAY);
        lblRegister.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblRegister);

        JButton btnRegister = new JButton("CREATE ADMIN ACCOUNT");
        btnRegister.setBounds(55, 420, 280, 30);
        styleLink(btnRegister);
        add(btnRegister);

        btnBack.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });

        btnRegister.addActionListener(e ->
                new AdminRegistrationForm().setVisible(true));

        btnLogin.addActionListener(e -> {

            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter your username and password.");
                return;
            }

            if (password.length() < MIN_PASSWORD
                    || password.length() > MAX_PASSWORD) {
                JOptionPane.showMessageDialog(this,
                        "Password must be " + MIN_PASSWORD + " to "
                        + MAX_PASSWORD + " characters long.");
                return;
            }

            if (AdminHandler.login(username, password)) {
                JOptionPane.showMessageDialog(this, "Admin login successful!");
                new AdminDashboard(username).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid admin username or password.");
            }
        });
    }

    private void styleField(JTextComponent field) {
        field.setBackground(FIELD);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
    }

    private void styleLink(JButton button) {
        button.setForeground(ORANGE);
        button.setBackground(BACKGROUND);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
