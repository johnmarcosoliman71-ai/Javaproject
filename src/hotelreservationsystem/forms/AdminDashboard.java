package hotelreservationsystem.forms;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class AdminDashboard extends JFrame {

    private final Color BACKGROUND = new Color(19, 21, 25);
    private final Color CARD = new Color(34, 37, 43);
    private final Color CARD_HOVER = new Color(52, 56, 64);
    private final Color ORANGE = new Color(245, 158, 11);
    private final Color GRAY = new Color(170, 170, 170);

    public AdminDashboard(String adminName) {

        setTitle("GrandStay Hotel - Admin Dashboard");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(0, 30));
        main.setBackground(BACKGROUND);
        main.setBorder(new EmptyBorder(30, 40, 30, 40));

        main.add(createHeader(adminName), BorderLayout.NORTH);
        main.add(createCards(adminName), BorderLayout.CENTER);

        add(main);
    }

    private JPanel createHeader(String adminName) {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);

        JLabel title = new JLabel("ADMIN DASHBOARD");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(ORANGE);

        JLabel welcome = new JLabel("Welcome, " + adminName
                + ". Manage every part of the hotel system from here.");
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        welcome.setForeground(GRAY);

        JPanel heading = new JPanel();
        heading.setBackground(BACKGROUND);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(welcome);

        JButton logout = new JButton("LOGOUT");
        logout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logout.setBackground(ORANGE);
        logout.setForeground(Color.BLACK);
        logout.setFocusPainted(false);
        logout.setBorderPainted(false);
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logout.setPreferredSize(new Dimension(130, 40));
        logout.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });

        // Wrapper keeps the button at its set size instead of stretching
        JPanel logoutWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        logoutWrapper.setBackground(BACKGROUND);
        logoutWrapper.add(logout);

        header.add(heading, BorderLayout.WEST);
        header.add(logoutWrapper, BorderLayout.EAST);

        return header;
    }

    private JPanel createCards(String adminName) {

        JPanel grid = new JPanel(new GridLayout(2, 4, 20, 20));
        grid.setBackground(BACKGROUND);

        grid.add(createCard("CUSTOMERS", "Register and manage guests",
                () -> new CustomerForm().setVisible(true)));

        grid.add(createCard("ROOMS", "View and manage hotel rooms",
                () -> new RoomForm().setVisible(true)));

        grid.add(createCard("RESERVATIONS", "Create and track bookings",
                () -> new ReservationForm().setVisible(true)));

        grid.add(createCard("PAYMENTS", "Process guest payments",
                () -> new PaymentForm().setVisible(true)));

        grid.add(createCard("RECEIPTS", "View, search, and print receipts",
                () -> new ReceiptForm().setVisible(true)));

        grid.add(createCard("USER DASHBOARD", "Open the regular staff dashboard",
                () -> new Dashboard().setVisible(true)));

        grid.add(createCard("DELETE USER", "Remove staff or admin accounts",
                () -> new DeleteUserForm(adminName).setVisible(true)));

        return grid;
    }

    private JButton createCard(String title, String description, Runnable action) {

        JButton card = new JButton("<html><center>"
                + "<font size='5' color='#F59E0B'><b>" + title + "</b></font>"
                + "<br><br>"
                + "<font size='3' color='#AAAAAA'>" + description + "</font>"
                + "</center></html>");

        card.setBackground(CARD);
        card.setOpaque(true);
        card.setContentAreaFilled(true);
        card.setFocusPainted(false);
        card.setBorder(BorderFactory.createLineBorder(new Color(65, 68, 75)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(CARD_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(CARD);
            }
        });

        card.addActionListener(e -> action.run());

        return card;
    }
}
