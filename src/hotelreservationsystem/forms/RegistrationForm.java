/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package hotelreservationsystem.forms;

import hotelreservationsystem.model.Account;
import hotelreservationsystem.utilities.AccountHandler;
import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;

public class RegistrationForm extends JFrame {

    private static final int MIN_PASSWORD = 8;
    private static final int MAX_PASSWORD = 20;

    public RegistrationForm() {

        setTitle("Hotel Reservation System - Registration");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(new Color(23, 23, 23));
        setLayout(null);

        JLabel lblTitle = new JLabel("CREATE ACCOUNT");
        lblTitle.setBounds(40, 50, 320, 35);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(245, 158, 11));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblTitle);

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setBounds(55, 135, 280, 25);
        lblUsername.setForeground(Color.WHITE);
        add(lblUsername);

        JTextField txtUsername = new JTextField();
        txtUsername.setBounds(55, 165, 280, 38);
        txtUsername.setBackground(new Color(41, 41, 41));
        txtUsername.setForeground(Color.WHITE);
        txtUsername.setCaretColor(Color.WHITE);
        add(txtUsername);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setBounds(55, 225, 280, 25);
        lblPassword.setForeground(Color.WHITE);
        add(lblPassword);

        JPasswordField txtPassword = new JPasswordField();
        txtPassword.setBounds(55, 255, 280, 38);
        txtPassword.setBackground(new Color(41, 41, 41));
        txtPassword.setForeground(Color.WHITE);
        txtPassword.setCaretColor(Color.WHITE);
        add(txtPassword);

        JLabel lblConfirm = new JLabel("Confirm Password");
        lblConfirm.setBounds(55, 315, 280, 25);
        lblConfirm.setForeground(Color.WHITE);
        add(lblConfirm);

        JPasswordField txtConfirm = new JPasswordField();
        txtConfirm.setBounds(55, 345, 280, 38);
        txtConfirm.setBackground(new Color(41, 41, 41));
        txtConfirm.setForeground(Color.WHITE);
        txtConfirm.setCaretColor(Color.WHITE);
        add(txtConfirm);

        JCheckBox chkShow = new JCheckBox("Show passwords");
        chkShow.setBounds(55, 385, 280, 20);
        chkShow.setBackground(new Color(23, 23, 23));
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


        // Maximum number of characters allowed
        ((AbstractDocument) txtUsername.getDocument()).setDocumentFilter(new LengthLimit(20));
        ((AbstractDocument) txtPassword.getDocument()).setDocumentFilter(new LengthLimit(MAX_PASSWORD));
        ((AbstractDocument) txtConfirm.getDocument()).setDocumentFilter(new LengthLimit(MAX_PASSWORD));

        JButton btnRegister = new JButton("REGISTER");
        btnRegister.setBounds(55, 405, 280, 40);
        btnRegister.setBackground(new Color(245, 158, 11));
        btnRegister.setForeground(Color.BLACK);
        btnRegister.setFocusPainted(false);
        btnRegister.setBorderPainted(false);
        add(btnRegister);

        btnRegister.addActionListener(e -> {

            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            String confirm = new String(txtConfirm.getPassword());

            if (username.isEmpty() || password.isEmpty()
                    || confirm.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Please fill in all fields.");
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
                JOptionPane.showMessageDialog(this,
                        "Passwords do not match.");
                return;
            }

            if (AccountHandler.accountExists(username)) {
                JOptionPane.showMessageDialog(this,
                        "Username already exists.");
                return;
            }

            Account account = new Account(username, password);
            AccountHandler.saveAccount(account);

            JOptionPane.showMessageDialog(this,
                    "Account registered successfully!");

            dispose();
        });
    }

    // Limits how many characters can be typed or pasted into a field
    private static class LengthLimit extends DocumentFilter {

        private final int max;

        LengthLimit(int max) {
            this.max = max;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String text,
                AttributeSet attr) throws BadLocationException {
            if (text == null) {
                return;
            }
            int allowed = max - fb.getDocument().getLength();
            if (allowed <= 0) {
                return;
            }
            if (text.length() > allowed) {
                text = text.substring(0, allowed);
            }
            super.insertString(fb, offset, text, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length,
                String text, AttributeSet attrs) throws BadLocationException {
            if (text == null) {
                text = "";
            }
            int allowed = max - (fb.getDocument().getLength() - length);
            if (allowed < 0) {
                allowed = 0;
            }
            if (text.length() > allowed) {
                text = text.substring(0, allowed);
            }
            super.replace(fb, offset, length, text, attrs);
        }
    }
}
