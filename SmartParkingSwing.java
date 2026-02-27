import java.awt.*;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;




public class SmartParkingSwing extends JFrame {

    private final Map<String, Integer> slotsRemaining = new HashMap<>();
    private final Map<String, List<LocalDateTime>> entryTimes = new HashMap<>();
    private final Map<String, Integer> basePrices = new HashMap<>();
    private final Map<String, JLabel> slotLabels = new HashMap<>();
    private final Map<String, ImageIcon> vehicleIcons = new HashMap<>();
    private final Map<String, Set<String>> occupiedSpots = new HashMap<>(); // Track occupied spots

    public SmartParkingSwing() {
        initData();
        loadIcons();
        initUI();
    }

    private void initData() {
        String[] types = {"Bike", "Car", "Mini Truck", "Truck"};
        int[] bases = {50, 60, 70, 80};

        for (int i = 0; i < types.length; i++) {
            String t = types[i];
            slotsRemaining.put(t, 25);
            entryTimes.put(t, new ArrayList<>());
            basePrices.put(t, bases[i]);
            occupiedSpots.put(t, new HashSet<>()); // Initialize empty sets for spots
        }
    }

    private void loadIcons() {
        vehicleIcons.put("Bike", loadScaledIcon("images/bike.png", 60, 60));
        vehicleIcons.put("Car", loadScaledIcon("images/car.png", 60, 60));
        vehicleIcons.put("Mini Truck", loadScaledIcon("images/minitruck.png", 60, 60));
        vehicleIcons.put("Truck", loadScaledIcon("images/truck.png", 60, 60));
    }

    private ImageIcon loadScaledIcon(String path, int w, int h) {
        try {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            System.out.println("Could not load icon: " + path);
            return null;
        }
    }

    private void initUI() {
        setTitle("Smart Parking Lot System (Swing)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 550);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(210, 230, 255));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(mainPanel);

        JLabel title = new JLabel("Smart Parking Lot System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(30, 60, 120));
        title.setBorder(new EmptyBorder(10, 10, 20, 10));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel centerGrid = new JPanel(new GridLayout(2, 2, 15, 15));
        centerGrid.setOpaque(false);

        centerGrid.add(createVehiclePanel("Bike"));
        centerGrid.add(createVehiclePanel("Car"));
        centerGrid.add(createVehiclePanel("Mini Truck"));
        centerGrid.add(createVehiclePanel("Truck"));

        mainPanel.add(centerGrid, BorderLayout.CENTER);

        JButton exitButton = new JButton("Exit Vehicle & Generate Bill");
        exitButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        exitButton.setBackground(new Color(255, 87, 87));
        exitButton.setForeground(Color.WHITE);
        exitButton.setFocusPainted(false);
        exitButton.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        exitButton.addActionListener(e -> showExitDialog());
        mainPanel.add(exitButton, BorderLayout.SOUTH);
    }

    private JPanel createVehiclePanel(String type) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(randomPastelColor());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 80), 1),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel iconLabel = new JLabel();
        ImageIcon icon = vehicleIcons.get(type);
        if (icon != null) {
            iconLabel.setIcon(icon);
            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        }
        top.add(iconLabel, BorderLayout.CENTER);

        JLabel nameLabel = new JLabel(type, SwingConstants.CENTER);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nameLabel.setBorder(new EmptyBorder(5, 0, 0, 0));
        top.add(nameLabel, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);

        JLabel slotLabel = new JLabel("Available Slots: " + slotsRemaining.get(type), SwingConstants.CENTER);
        slotLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        slotLabel.setForeground(new Color(60, 20, 20));
        panel.add(slotLabel, BorderLayout.CENTER);
        slotLabels.put(type, slotLabel);

        JButton parkButton = new JButton("Park " + type);
        parkButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        parkButton.setBackground(new Color(76, 175, 80));
        parkButton.setForeground(Color.WHITE);
        parkButton.setFocusPainted(false);
        parkButton.addActionListener(e -> showVehicleDetailsDialog(type));

        panel.add(parkButton, BorderLayout.SOUTH);

        return panel;
    }

    private Color randomPastelColor() {
        int r = 180 + (int) (Math.random() * 60);
        int g = 180 + (int) (Math.random() * 60);
        int b = 180 + (int) (Math.random() * 60);
        return new Color(r, g, b);
    }

  private void showVehicleDetailsDialog(String type) {
    // Create a new dialog for entering vehicle and phone details
    JDialog vehicleDialog = new JDialog(this, "Enter Vehicle Details", true);
    vehicleDialog.setSize(400, 300);
    vehicleDialog.setLocationRelativeTo(this);
    vehicleDialog.setLayout(new GridBagLayout());

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(10, 10, 10, 10);  // Adds padding between components

    vehicleDialog.getContentPane().setBackground(new Color(245, 245, 245));  // Light gray background

    // Title label
    JLabel titleLabel = new JLabel("Enter Vehicle Details", SwingConstants.CENTER);
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
    titleLabel.setForeground(new Color(0, 51, 102)); // Dark blue
    gbc.gridwidth = 2;
    gbc.gridx = 0;
    gbc.gridy = 0;
    vehicleDialog.add(titleLabel, gbc);

    // Vehicle number label and text field
    JLabel vehicleNumberLabel = new JLabel("Vehicle Number:");
    vehicleNumberLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    gbc.gridwidth = 1;
    gbc.gridx = 0;
    gbc.gridy = 1;
    vehicleDialog.add(vehicleNumberLabel, gbc);

    JTextField vehicleNumberField = new JTextField();
    gbc.gridx = 1;
    vehicleDialog.add(vehicleNumberField, gbc);

    // Phone number label and text field
    JLabel phoneNumberLabel = new JLabel("Phone Number:");
    phoneNumberLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    gbc.gridx = 0;
    gbc.gridy = 2;
    vehicleDialog.add(phoneNumberLabel, gbc);

    JTextField phoneNumberField = new JTextField();
    gbc.gridx = 1;
    vehicleDialog.add(phoneNumberField, gbc);

    // Select parking spot label and dropdown
    JLabel parkingSpotLabel = new JLabel("Select Parking Spot:");
    parkingSpotLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    gbc.gridx = 0;
    gbc.gridy = 3;
    vehicleDialog.add(parkingSpotLabel, gbc);

    JComboBox<String> parkingSpotDropdown = new JComboBox<>();
    for (int i = 1; i <= 25; i++) {
        parkingSpotDropdown.addItem(type.charAt(0) + String.valueOf(i));
    }
    gbc.gridx = 1;
    vehicleDialog.add(parkingSpotDropdown, gbc);

    // Submit button
    JButton submitButton = new JButton("Submit");
    submitButton.setBackground(new Color(76, 175, 80));  // Green button
    submitButton.setForeground(Color.WHITE);
    submitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
    submitButton.setFocusPainted(false);
    submitButton.addActionListener(e -> {
        String vehicleNumber = vehicleNumberField.getText();
        String phoneNumber = phoneNumberField.getText();
        String selectedSpot = (String) parkingSpotDropdown.getSelectedItem();

        if (vehicleNumber.isEmpty() || phoneNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both vehicle and phone numbers.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if the spot is already occupied
        if (occupiedSpots.get(type).contains(selectedSpot)) {
            JOptionPane.showMessageDialog(this, "This parking spot is already occupied.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Record the vehicle and spot
        occupiedSpots.get(type).add(selectedSpot);
        entryTimes.get(type).add(LocalDateTime.now());

        JOptionPane.showMessageDialog(this, "Vehicle " + vehicleNumber + " parked in spot " + selectedSpot, "Success", JOptionPane.INFORMATION_MESSAGE);

        // Update slot count
        slotsRemaining.put(type, slotsRemaining.get(type) - 1);
        slotLabels.get(type).setText("Available Slots: " + slotsRemaining.get(type));

        vehicleDialog.dispose();
    });

    gbc.gridwidth = 2;
    gbc.gridx = 0;
    gbc.gridy = 4;
    vehicleDialog.add(submitButton, gbc);

    vehicleDialog.setVisible(true);
}


    private void showExitDialog() {
        boolean anyParked = entryTimes.values().stream().anyMatch(list -> !list.isEmpty());
        if (!anyParked) {
            showColoredMessage("Exit", "No vehicles currently parked.", new Color(144, 202, 249));
            return;
        }

        JDialog dialog = new JDialog(this, "Exit Vehicle", true);
        dialog.setSize(420, 260);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(225, 240, 255));

        JLabel prompt = new JLabel("Select vehicle type to exit:", SwingConstants.CENTER);
        prompt.setFont(new Font("Segoe UI", Font.BOLD, 18));
        prompt.setBorder(new EmptyBorder(10, 10, 10, 10));
        dialog.add(prompt, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(10, 10, 10, 10));

        JComboBox<String> combo = new JComboBox<>();
        for (String type : entryTimes.keySet()) {
            if (!entryTimes.get(type).isEmpty()) {
                combo.addItem(type);
            }
        }
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        center.add(combo);
        dialog.add(center, BorderLayout.CENTER);

        JButton generateBtn = new JButton("Generate Bill");
        generateBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        generateBtn.setBackground(new Color(103, 58, 183));
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setFocusPainted(false);

        generateBtn.addActionListener(e -> {
            String type = (String) combo.getSelectedItem();
            if (type == null) return;
            generateBill(type);
        });

        dialog.add(generateBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void generateBill(String type) {
    List<LocalDateTime> list = entryTimes.get(type);
    if (list == null || list.isEmpty()) {
        showColoredMessage("Error", "No parked " + type + " found.", new Color(255, 183, 77));
        return;
    }

    LocalDateTime entry = list.remove(0);
    LocalDateTime now = LocalDateTime.now();

    long minutes = Duration.between(entry, now).toMinutes();
    long hours = (minutes + 59) / 60; // round up
    if (hours <= 0) hours = 1;

    int base = basePrices.get(type);
    long total = base + (hours - 1) * 15;

    slotsRemaining.put(type, slotsRemaining.get(type) + 1);
    slotLabels.get(type).setText("Available Slots: " + slotsRemaining.get(type));

    String message =
            "Vehicle Type: " + type +
            "\nEntry Time: " + entry +
            "\nExit Time: " + now +
            "\nTotal Hours (rounded): " + hours +
            "\n\nBase Price: ₹" + base +
            "\nAdditional: ₹" + ((hours - 1) * 15) +
            "\n--------------------------" +
            "\nTotal Charge: ₹" + total +
            "\n\nThank you for using our parking facility!";

    JPanel billPanel = new JPanel();
    billPanel.setLayout(new BorderLayout());
    JTextArea billText = new JTextArea(message);
    billText.setEditable(false);
    billText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    billText.setForeground(Color.BLACK);
    billPanel.add(billText, BorderLayout.CENTER);

    JButton printButton = new JButton("Print Bill");
    printButton.setBackground(new Color(103, 58, 183)); // Purple
    printButton.setForeground(Color.WHITE);
    printButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
    printButton.addActionListener(e -> printBill(message));

    billPanel.add(printButton, BorderLayout.SOUTH);

    JOptionPane.showMessageDialog(this, billPanel, "Bill Generated", JOptionPane.INFORMATION_MESSAGE);
}

private void printBill(String message) {
    PrinterJob job = PrinterJob.getPrinterJob();
    job.setPrintable((graphics, pageFormat, pageIndex) -> {
        if (pageIndex > 0) {
            return Printable.NO_SUCH_PAGE;
        }

        graphics.drawString(message, 100, 100); // Position of text in the page
        return Printable.PAGE_EXISTS;
    });

    boolean doPrint = job.printDialog();
    if (doPrint) {
        try {
            job.print();
        } catch (PrinterException e) {
        }
    }
}


    private void showColoredMessage(String title, String message, Color bgColor) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(bgColor);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String htmlText = "<html><div style='text-align: center;'>" +
                message.replace("\n", "<br>") +
                "</div></html>";

        JLabel label = new JLabel(htmlText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(Color.WHITE);

        panel.add(label);

        JOptionPane.showMessageDialog(
                this,
                panel,
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SmartParkingSwing frame = new SmartParkingSwing();
            frame.setVisible(true);
        });
    }
}
