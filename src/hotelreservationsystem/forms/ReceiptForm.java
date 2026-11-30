/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package hotelreservationsystem.forms;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class ReceiptForm extends JFrame {

    private final Color BACKGROUND = new Color(19, 21, 25);
    private final Color CARD = new Color(34, 37, 43);
    private final Color ORANGE = new Color(245, 158, 11);
    private final Color WHITE = Color.WHITE;
    private final Color GRAY = new Color(170, 170, 170);

    private JList<String> receiptList;
    private DefaultListModel<String> listModel;
    private JTextArea receiptArea;
    private JTextField searchField;

    private final File receiptFolder =
            new File("data/receipts");

    public ReceiptForm() {

        setTitle("GrandStay - Receipt Management");
        setSize(1100, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initializeComponents();
        loadReceipts();
    }

    private void initializeComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("RECEIPT MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(ORANGE);

        JLabel subtitle = new JLabel(
                "View, search, and print customer payment receipts"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(GRAY);

        JPanel header = new JPanel();
        header.setBackground(BACKGROUND);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(CARD);
        leftPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        leftPanel.setPreferredSize(new Dimension(310, 0));

        JLabel listTitle = new JLabel("SAVED RECEIPTS");
        listTitle.setFont(new Font("Arial", Font.BOLD, 15));
        listTitle.setForeground(ORANGE);

        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBackground(BACKGROUND);
        searchField.setForeground(WHITE);
        searchField.setCaretColor(WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 68, 75)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JPanel searchPanel = new JPanel(new BorderLayout(0, 10));
        searchPanel.setBackground(CARD);
        searchPanel.add(listTitle, BorderLayout.NORTH);
        searchPanel.add(searchField, BorderLayout.CENTER);

        listModel = new DefaultListModel<>();
        receiptList = new JList<>(listModel);

        receiptList.setFont(new Font("Arial", Font.PLAIN, 13));
        receiptList.setBackground(BACKGROUND);
        receiptList.setForeground(WHITE);
        receiptList.setSelectionBackground(new Color(75, 58, 35));
        receiptList.setSelectionForeground(ORANGE);
        receiptList.setFixedCellHeight(38);

        JScrollPane listScroll = new JScrollPane(receiptList);
        listScroll.setBorder(null);

        JButton refreshButton = createButton("REFRESH RECEIPTS");

        leftPanel.add(searchPanel, BorderLayout.NORTH);
        leftPanel.add(listScroll, BorderLayout.CENTER);
        leftPanel.add(refreshButton, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(CARD);
        rightPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel previewTitle = new JLabel("RECEIPT PREVIEW");
        previewTitle.setFont(new Font("Arial", Font.BOLD, 15));
        previewTitle.setForeground(ORANGE);

        receiptArea = new JTextArea();
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        receiptArea.setBackground(BACKGROUND);
        receiptArea.setForeground(WHITE);
        receiptArea.setCaretColor(WHITE);
        receiptArea.setEditable(false);
        receiptArea.setMargin(new Insets(20, 20, 20, 20));

        JScrollPane previewScroll = new JScrollPane(receiptArea);
        previewScroll.setBorder(
                BorderFactory.createLineBorder(new Color(65, 68, 75))
        );

        JButton printButton = createButton("PRINT RECEIPT");

        JButton openFolderButton = createButton("OPEN RECEIPT FOLDER");

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBackground(CARD);
        buttonPanel.add(printButton);
        buttonPanel.add(openFolderButton);

        rightPanel.add(previewTitle, BorderLayout.NORTH);
        rightPanel.add(previewScroll, BorderLayout.CENTER);
        rightPanel.add(buttonPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                leftPanel,
                rightPanel
        );

        splitPane.setDividerLocation(310);
        splitPane.setResizeWeight(0.3);
        splitPane.setBorder(null);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        add(mainPanel);

        receiptList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedReceipt();
            }
        });

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterReceipts();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterReceipts();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterReceipts();
            }
        });

        refreshButton.addActionListener(e -> loadReceipts());

        printButton.addActionListener(e -> printReceipt());

        openFolderButton.addActionListener(e -> openReceiptFolder());
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(ORANGE);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 42));

        return button;
    }

    private void loadReceipts() {

        listModel.clear();
        receiptArea.setText("");

        if (!receiptFolder.exists()) {
            receiptFolder.mkdirs();
        }

        File[] files = receiptFolder.listFiles(
                (dir, name) -> name.toLowerCase().endsWith(".txt")
        );

        if (files == null || files.length == 0) {
            receiptArea.setText("No receipts found.\n\n"
                    + "Receipts will appear here after a successful payment.");
            return;
        }

        Arrays.sort(files, (a, b) ->
                Long.compare(b.lastModified(), a.lastModified())
        );

        for (File file : files) {
            listModel.addElement(file.getName());
        }
    }

    private void filterReceipts() {

        String keyword = searchField.getText()
                .trim().toLowerCase();

        listModel.clear();

        if (!receiptFolder.exists()) {
            return;
        }

        File[] files = receiptFolder.listFiles(
                (dir, name) -> name.toLowerCase().endsWith(".txt")
        );

        if (files == null) {
            return;
        }

        Arrays.sort(files, (a, b) ->
                Long.compare(b.lastModified(), a.lastModified())
        );

        for (File file : files) {

            boolean matches = file.getName()
                    .toLowerCase().contains(keyword);

            if (!matches && !keyword.isEmpty()) {
                try {
                    String content = Files.readString(file.toPath())
                            .toLowerCase();

                    matches = content.contains(keyword);

                } catch (IOException e) {
                    continue;
                }
            }

            if (matches) {
                listModel.addElement(file.getName());
            }
        }
    }

    private void showSelectedReceipt() {

        String selected = receiptList.getSelectedValue();

        if (selected == null) {
            return;
        }

        File file = new File(receiptFolder, selected);

        try {

            String content = Files.readString(file.toPath());

            receiptArea.setText(content);
            receiptArea.setCaretPosition(0);

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open receipt: " + e.getMessage(),
                    "Receipt Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void printReceipt() {

        if (receiptArea.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a receipt first."
            );

            return;
        }

        String selected = receiptList.getSelectedValue();

        // Generate a formatted receipt, show it, then let the user print it
        String generatedReceipt = generateReceipt(selected, receiptArea.getText());

        JTextArea preview = new JTextArea(generatedReceipt);
        preview.setFont(new Font("Monospaced", Font.PLAIN, 14));
        preview.setEditable(false);
        preview.setMargin(new Insets(15, 15, 15, 15));
        preview.setCaretPosition(0);

        JScrollPane previewPane = new JScrollPane(preview);
        previewPane.setPreferredSize(new Dimension(480, 520));

        String dialogTitle = (selected == null)
                ? "Receipt" : "Receipt - " + selected;

        Object[] options = {"PRINT", "CLOSE"};

        int choice = JOptionPane.showOptionDialog(
                this,
                previewPane,
                dialogTitle,
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice != 0) {
            return;
        }

        try {

            boolean printed = preview.print();

            if (printed) {
                JOptionPane.showMessageDialog(
                        this,
                        "Receipt printing completed."
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to print receipt: " + e.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Builds the formatted receipt that is shown and printed
    private String generateReceipt(String fileName, String details) {

        int width = 42;
        String line = "=".repeat(width);
        String divider = "-".repeat(width);

        String printedOn = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a"));

        StringBuilder sb = new StringBuilder();

        sb.append(line).append("\n");
        sb.append(center("GRANDSTAY HOTEL", width)).append("\n");
        sb.append(center("OFFICIAL RECEIPT", width)).append("\n");
        sb.append(line).append("\n");

        if (fileName != null) {
            sb.append("Receipt File : ").append(fileName).append("\n");
        }
        sb.append("Date Printed : ").append(printedOn).append("\n");
        sb.append(divider).append("\n");

        sb.append(details.trim()).append("\n");

        sb.append(divider).append("\n");
        sb.append(center("Thank you for staying with us!", width)).append("\n");
        sb.append(center("Please come again.", width)).append("\n");
        sb.append(line).append("\n");

        return sb.toString();
    }

    private String center(String text, int width) {

        if (text.length() >= width) {
            return text;
        }

        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text;
    }

    private void openReceiptFolder() {

        try {

            if (!receiptFolder.exists()) {
                receiptFolder.mkdirs();
            }

            Desktop.getDesktop().open(receiptFolder);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open receipt folder: " + e.getMessage()
            );
        }
    }
}
