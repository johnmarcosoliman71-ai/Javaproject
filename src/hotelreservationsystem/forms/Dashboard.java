/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package hotelreservationsystem.forms;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import hotelreservationsystem.forms.CustomerForm;
import hotelreservationsystem.forms.ReceiptForm;
import hotelreservationsystem.forms.PaymentForm;
import hotelreservationsystem.model.Room;
import hotelreservationsystem.utilities.FileHandler;
import java.util.ArrayList;
import hotelreservationsystem.utilities.FileHandler;
import static java.awt.Color.BLACK;
import java.util.ArrayList;
import java.awt.event.WindowEvent;
import java.awt.event.WindowAdapter;

public class Dashboard extends JFrame {

    private final Color BACKGROUND = new Color(19, 21, 25);
    private final Color SIDEBAR = new Color(25, 27, 32);
    private final Color CARD = new Color(34, 37, 43);
    private final Color ORANGE = new Color(245, 158, 11);
    private final Color WHITE = new Color(245, 245, 245);
    private final Color GRAY = new Color(165, 170, 180);

    private BufferedImage hotelImage;

    public Dashboard() {

        setTitle("GrandStay Hotel - Management System");
        setSize(1250, 780);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadHotelImage();

        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                refreshDashboard();
            }
});
    }
    public void refreshDashboard() {
    getContentPane().removeAll();

    add(createSidebar(), BorderLayout.WEST);
    add(createMainContent(), BorderLayout.CENTER);

    revalidate();
    repaint();
}


    private void loadHotelImage() {

        try {

            File file = new File(
                    System.getProperty("user.dir"),
                    "hotel-banner.jpg"
            );

            System.out.println("Project folder: "
                    + System.getProperty("user.dir"));

            System.out.println("Image found: " + file.exists());

            if (file.exists()) {

                hotelImage = ImageIO.read(file);

                System.out.println("Hotel banner loaded!");

                System.out.println("Image width: "
                        + hotelImage.getWidth());

                System.out.println("Image height: "
                        + hotelImage.getHeight());

            } else {

                System.out.println("Hotel banner not found!");

            }

        } catch (Exception e) {

            System.out.println("Error loading hotel banner: "
                    + e.getMessage());

            hotelImage = null;
        }
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(SIDEBAR);
        sidebar.setLayout(
                new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(25, 15, 20, 15)
        );

        JLabel logo = new JLabel("GRANDSTAY");
        
        logo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        logo.setForeground(ORANGE);
        
        
        JLabel subtitle = new JLabel("HOTEL MANAGEMENT");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        subtitle.setForeground(GRAY);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(45));

        JLabel menuTitle = new JLabel("MAIN MENU");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        menuTitle.setForeground(GRAY);

        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(15));

        addMenuButton(sidebar, "Dashboard", true);
        addMenuButton(sidebar, "Room Management", false);
        addMenuButton(sidebar, "Customer Management", false);
        addMenuButton(sidebar, "Reservations", false);
        addMenuButton(sidebar, "Payments", false);
        addMenuButton(sidebar, "Receipts", false);

        sidebar.add(Box.createVerticalGlue());

        JButton logout = new JButton("LOG OUT");

        logout.setMaximumSize(new Dimension(205, 43));
        logout.setBackground(new Color(75, 43, 35));
        logout.setForeground(WHITE);
        logout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logout.setFocusPainted(false);
        logout.setBorderPainted(false);

        logout.addActionListener(e -> {

            new LoginForm().setVisible(true);
            dispose();

        });

        sidebar.add(logout);

        return sidebar;
    }

   
private void addMenuButton(
        JPanel sidebar, String text, boolean active) {

    JButton button = new JButton(text);

    button.setMaximumSize(new Dimension(205, 44));
    button.setPreferredSize(new Dimension(205, 44));
    button.setHorizontalAlignment(SwingConstants.LEFT);
    button.setFont(new Font("Segoe UI", Font.PLAIN, 13));

    button.setForeground(active ? ORANGE : WHITE);

    button.setBackground(
            active ? new Color(65, 48, 27) : SIDEBAR
    );

    button.setFocusPainted(false);
    button.setBorderPainted(false);

    button.addActionListener(e -> {

        if (text.equals("Dashboard")) {
            return;
        }

        if (text.equals("Room Management")) {
            new RoomForm().setVisible(true);
            return;
        }
        
        if (text.equals("Customer Management")) {
    new CustomerForm().setVisible(true);
    return;
}
        
if (text.equals("Reservations")) {
    new ReservationForm().setVisible(true);
    return;
}


if (text.equals("Payments")) {
    new PaymentForm().setVisible(true);
    return;
}


if (text.equals("Receipts")) {
    new ReceiptForm().setVisible(true);
    return;
}
        JOptionPane.showMessageDialog(
                this,
                text + " module will be connected soon."
        );

    });

    sidebar.add(button);
    sidebar.add(Box.createVerticalStrut(7));
}





    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(0, 20));

        main.setBackground(BACKGROUND);

        main.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        main.add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel();

        content.setBackground(BACKGROUND);

        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.add(createWelcomeBanner());
        content.add(Box.createVerticalStrut(22));

        content.add(createStatistics());
        content.add(Box.createVerticalStrut(25));

        content.add(createReservationPanel());
        content.add(Box.createVerticalStrut(22));

        content.add(createQuickActions());

        JScrollPane scroll = new JScrollPane(content);

        scroll.setBorder(null);
        scroll.setBackground(BACKGROUND);

        scroll.getViewport().setBackground(BACKGROUND);

        scroll.getVerticalScrollBar().setUnitIncrement(18);

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        main.add(scroll, BorderLayout.CENTER);

        return main;
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(BACKGROUND);
        header.setPreferredSize(new Dimension(0, 55));

        JLabel title = new JLabel("Dashboard");

        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(WHITE);

        JPanel profile = new JPanel();

        profile.setBackground(BACKGROUND);

        profile.setLayout(
                new BoxLayout(profile, BoxLayout.Y_AXIS)
        );

        JLabel admin = new JLabel("ADMINISTRATOR");

        admin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        admin.setForeground(ORANGE);
        admin.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel role = new JLabel("Hotel Staff Account");

        role.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        role.setForeground(GRAY);
        role.setAlignmentX(Component.RIGHT_ALIGNMENT);

        profile.add(admin);
        profile.add(role);

        JButton refreshButton = new JButton("Refresh");

refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
refreshButton.setForeground(BLACK);
refreshButton.setBackground(ORANGE);
refreshButton.setFocusPainted(false);
refreshButton.setBorderPainted(false);

refreshButton.addActionListener(e -> refreshDashboard());

JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
leftHeader.setBackground(BACKGROUND);

leftHeader.add(title);
leftHeader.add(refreshButton);

header.add(leftHeader, BorderLayout.WEST);
        header.add(profile, BorderLayout.EAST);

        return header;
    }

    private JPanel createWelcomeBanner() {

        JPanel banner = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                if (hotelImage != null) {

                    g2.drawImage(
                            hotelImage,
                            0,
                            0,
                            getWidth(),
                            getHeight(),
                            this
                    );

                    g2.setColor(
                            new Color(0, 0, 0, 155)
                    );

                    g2.fillRect(
                            0,
                            0,
                            getWidth(),
                            getHeight()
                    );

                } else {

                    GradientPaint gradient = new GradientPaint(
                            0,
                            0,
                            new Color(67, 49, 30),
                            getWidth(),
                            getHeight(),
                            new Color(28, 31, 37)
                    );

                    g2.setPaint(gradient);

                    g2.fillRect(
                            0,
                            0,
                            getWidth(),
                            getHeight()
                    );
                }

                g2.dispose();
            }
        };

        banner.setLayout(new BorderLayout());

        banner.setPreferredSize(new Dimension(0, 165));

        banner.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 165)
        );

        JPanel textPanel = new JPanel();

        textPanel.setOpaque(false);

        textPanel.setLayout(
                new BoxLayout(textPanel, BoxLayout.Y_AXIS)
        );

        textPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 28, 20, 20
                )
        );

        JLabel welcome = new JLabel(
                "Welcome to GrandStay Hotel!"
        );

        welcome.setFont(
                new Font("Segoe UI", Font.BOLD, 25)
        );

        welcome.setForeground(Color.WHITE);

        JLabel description = new JLabel(
                "Manage your hotel operations with ease."
        );

        description.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        description.setForeground(Color.WHITE);

        JLabel date = new JLabel(
                "TODAY: " +
                java.time.LocalDate.now().toString()
        );

        date.setFont(
                new Font("Segoe UI", Font.BOLD, 11)
        );

        date.setForeground(ORANGE);

        textPanel.add(welcome);
        textPanel.add(Box.createVerticalStrut(10));
        textPanel.add(description);
        textPanel.add(Box.createVerticalStrut(15));
        textPanel.add(date);

        banner.add(textPanel, BorderLayout.WEST);

        return banner;
    }

    private JPanel createStatistics() {

    FileHandler.initializeFiles();

    ArrayList<Room> rooms = FileHandler.loadRooms();

    int total = rooms.size();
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

    int reservationCount =
            FileHandler.loadRecords("reservations.csv").size();

    JPanel stats = new JPanel(
            new GridLayout(1, 4, 15, 0)
    );

    stats.setBackground(BACKGROUND);

    stats.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 125)
    );

    stats.add(createStatCard(
            "TOTAL ROOMS",
            String.valueOf(total),
            "Registered hotel rooms",
            "▣"
    ));

    stats.add(createStatCard(
            "AVAILABLE ROOMS",
            String.valueOf(available),
            "Rooms available",
            "✓"
    ));

    stats.add(createStatCard(
            "OCCUPIED ROOMS",
            String.valueOf(occupied),
            "Currently occupied",
            "⌂"
    ));

    stats.add(createStatCard(
            "RESERVATIONS",
            String.valueOf(reservationCount),
            "Total booking records",
            "▤"
    ));

    return stats;
}
    private JPanel createStatCard(
            String title,
            String value,
            String description,
            String symbol) {

        JPanel card = new JPanel(
                new BorderLayout(5, 5)
        );

        card.setBackground(CARD);

        card.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15
                )
        );

        JLabel heading = new JLabel(title);

        heading.setFont(
                new Font("Segoe UI", Font.BOLD, 10)
        );

        heading.setForeground(GRAY);

        JLabel number = new JLabel(value);

        number.setFont(
                new Font("Segoe UI", Font.BOLD, 30)
        );

        number.setForeground(ORANGE);

        JLabel icon = new JLabel(symbol);

        icon.setFont(
                new Font("Segoe UI", Font.BOLD, 23)
        );

        icon.setForeground(ORANGE);

        JLabel detail = new JLabel(description);

        detail.setFont(
                new Font("Segoe UI", Font.PLAIN, 10)
        );

        detail.setForeground(GRAY);

        JPanel center = new JPanel(new BorderLayout());

        center.setBackground(CARD);

        center.add(number, BorderLayout.WEST);
        center.add(icon, BorderLayout.EAST);

        card.add(heading, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        card.add(detail, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createReservationPanel() {

        JPanel panel = new JPanel(
                new BorderLayout(0, 15)
        );

        panel.setBackground(CARD);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20
                )
        );

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 330)
        );

        JLabel title = new JLabel("Recent Reservations");

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 18)
        );

        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                "Latest guest booking activities"
        );

        subtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 11)
        );

        subtitle.setForeground(GRAY);

        JPanel heading = new JPanel();

        heading.setBackground(CARD);

        heading.setLayout(
                new BoxLayout(heading, BoxLayout.Y_AXIS)
        );

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        String[] columns = {
            "RESERVATION ID",
            "GUEST NAME",
            "ROOM",
            "CHECK-IN",
            "CHECK-OUT",
            "STATUS"
        };

        Object[][] data = {};
        DefaultTableModel model = new DefaultTableModel(
                data, columns
        ) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };

        JTable table = new JTable(model);
        loadRecentReservations(model);
        
        table.setRowHeight(40);

        table.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        table.setBackground(CARD);
        table.setForeground(WHITE);

        table.setGridColor(
                new Color(55, 58, 65)
        );

        table.setSelectionBackground(
                new Color(75, 58, 35)
        );

        table.setSelectionForeground(WHITE);

        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        JTableHeader tableHeader = table.getTableHeader();

        tableHeader.setPreferredSize(
                new Dimension(0, 38)
        );

        tableHeader.setBackground(
                new Color(45, 48, 55)
        );

        tableHeader.setForeground(ORANGE);

        tableHeader.setFont(
                new Font("Segoe UI", Font.BOLD, 10)
        );

        tableHeader.setReorderingAllowed(false);

        table.getColumnModel()
                .getColumn(5)
                .setCellRenderer(new StatusRenderer());

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(55, 58, 65)
                )
        );

        scroll.getViewport().setBackground(CARD);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }
  
    
    private void loadRecentReservations(DefaultTableModel model) {

    ArrayList<String> records =
            FileHandler.loadRecords("reservations.csv");

    // Display newest reservations first
    for (int i = records.size() - 1; i >= 0; i--) {

        String record = records.get(i);

        if (record.trim().isEmpty()) {
            continue;
        }

        String[] fields = FileHandler.parseCSV(record);

        if (fields.length >= 10) {

            model.addRow(new Object[]{
                fields[0], // Reservation ID
                fields[1], // Guest
                fields[2], // Room
                fields[3], // Check-in
                fields[4], // Check-out
                fields[8]  // Status
            });
        }
    }
}
    private class StatusRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focused,
                int row,
                int column) {

            JLabel label = (JLabel)
                    super.getTableCellRendererComponent(
                            table,
                            value,
                            selected,
                            focused,
                            row,
                            column
                    );

            label.setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            label.setFont(
                    new Font("Segoe UI", Font.BOLD, 11)
            );

            if (!selected) {

                String status = String.valueOf(value);

                if (status.equals("Confirmed")) {

                    label.setForeground(
                            new Color(80, 200, 120)
                    );

                } else if (status.equals("Pending")) {

                    label.setForeground(
                            new Color(245, 180, 60)
                    );

                } else if (status.equals("Cancelled")) {

                    label.setForeground(
                            new Color(235, 100, 100)
                    );
                }
            }

            return label;
        }
    }

    private JPanel createQuickActions() {

        JPanel panel = new JPanel(
                new GridLayout(1, 4, 12, 0)
        );

        panel.setBackground(BACKGROUND);

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 60)
        );

        panel.add(createActionButton("+ NEW RESERVATION"));
        panel.add(createActionButton("+ ADD CUSTOMER"));
        panel.add(createActionButton("MANAGE ROOMS"));
        panel.add(createActionButton("RECORD PAYMENT"));

        return panel;
    }

   
private JButton createActionButton(String text) {

    JButton button = new JButton(text);

    button.setFont(
            new Font("Segoe UI", Font.BOLD, 11)
    );

    button.setBackground(CARD);
    button.setForeground(ORANGE);

    button.setFocusPainted(false);
    button.setBorderPainted(false);

    button.addActionListener(e -> {

        if (text.equals("MANAGE ROOMS")) {
            new RoomForm().setVisible(true);
            return;
        }
        
        if (text.equals("+ NEW RESERVATION")) {
    new ReservationForm().setVisible(true);
    return;
}

if (text.equals("+ ADD CUSTOMER")) {
    new CustomerForm().setVisible(true);
    return;
}

if (text.equals("MANAGE ROOMS")) {
    new RoomForm().setVisible(true);
    return;
}

if (text.equals("RECORD PAYMENT")) {
    new PaymentForm().setVisible(true);
    return;
}

        JOptionPane.showMessageDialog(
                this,
                "This feature will be connected soon."
        );

    });

    return button;
}

}