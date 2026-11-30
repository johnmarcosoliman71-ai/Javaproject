/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package hotelreservationsystem.forms;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import hotelreservationsystem.utilities.AccountHandler;
import hotelreservationsystem.utilities.MusicPlayer;
public class LoginForm extends JFrame {

    private static final int MIN_PASSWORD = 8;
    private static final int MAX_PASSWORD = 20;

    public LoginForm() {

        setTitle("Hotel Reservation System - Login");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(new Color(23, 23, 23));
        setLayout(null);

        JLabel lblTitle = new JLabel("HOTEL RESERVATION");
        lblTitle.setBounds(40, 50, 320, 35);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(245, 158, 11));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblTitle);

        JLabel lblSubtitle = new JLabel("SYSTEM LOGIN");
        lblSubtitle.setBounds(40, 90, 320, 25);
        lblSubtitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSubtitle.setForeground(Color.WHITE);
        lblSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblSubtitle);

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setBounds(55, 155, 280, 25);
        lblUsername.setForeground(Color.WHITE);
        add(lblUsername);

        JTextField txtUsername = new JTextField();
        txtUsername.setBounds(55, 185, 280, 38);
        add(txtUsername);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setBounds(55, 240, 280, 25);
        lblPassword.setForeground(Color.WHITE);
        add(lblPassword);

        JPasswordField txtPassword = new JPasswordField();
        txtPassword.setBounds(55, 270, 280, 38);
        add(txtPassword);

        JCheckBox chkShow = new JCheckBox("Show password");
        chkShow.setBounds(55, 311, 280, 20);
        chkShow.setBackground(new Color(23, 23, 23));
        chkShow.setForeground(Color.LIGHT_GRAY);
        chkShow.setFocusPainted(false);
        chkShow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(chkShow);

        char defaultEcho = txtPassword.getEchoChar();
        chkShow.addActionListener(e ->
                txtPassword.setEchoChar(chkShow.isSelected() ? (char) 0 : defaultEcho));


        // Maximum number of characters allowed
        ((AbstractDocument) txtUsername.getDocument()).setDocumentFilter(new LengthLimit(20));
        ((AbstractDocument) txtPassword.getDocument()).setDocumentFilter(new LengthLimit(MAX_PASSWORD));

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(55, 335, 280, 40);
        btnLogin.setBackground(new Color(245, 158, 11));
        btnLogin.setForeground(Color.BLACK);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        add(btnLogin);

        JLabel lblRegister = new JLabel("Don't have an account?");
        lblRegister.setBounds(55, 395, 280, 20);
        lblRegister.setForeground(Color.LIGHT_GRAY);
        lblRegister.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblRegister);

        JButton btnRegister = new JButton("CREATE ACCOUNT");
        btnRegister.setBounds(55, 420, 280, 30);
        btnRegister.setForeground(new Color(245, 158, 11));
        btnRegister.setBackground(new Color(23, 23, 23));
        btnRegister.setBorderPainted(false);
        btnRegister.setFocusPainted(false);
        add(btnRegister);

        // Link to the admin portal
        JButton btnAdmin = new JButton("ADMIN LOGIN");
        btnAdmin.setBounds(260, 10, 120, 26);
        btnAdmin.setForeground(new Color(0,0,0));
        btnAdmin.setBackground(new Color(245, 158, 11));
        btnAdmin.setBorderPainted(false);
        btnAdmin.setFocusPainted(false);
        btnAdmin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdmin.addActionListener(e -> {
            new AdminLoginForm().setVisible(true);
            dispose();
        });
        add(btnAdmin);
        
      btnRegister.addActionListener(e -> {
            new RegistrationForm().setVisible(true);
        });  
            
        

    btnLogin.addActionListener(e -> {

    MusicPlayer.play();

    String username = txtUsername.getText().trim();
    String password = new String(txtPassword.getPassword());

    if (password.length() < MIN_PASSWORD
            || password.length() > MAX_PASSWORD) {
        JOptionPane.showMessageDialog(this,
                "Password must be " + MIN_PASSWORD + " to "
                + MAX_PASSWORD + " characters long.");
        return;
    }

    if (AccountHandler.login(username, password)) {
        MusicPlayer.play();
        JOptionPane.showMessageDialog(this,
                "Login successful!");
        

        new Dashboard().setVisible(true);
        dispose();

    } else {

        JOptionPane.showMessageDialog(this,
                "Invalid username or password.");
    }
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
