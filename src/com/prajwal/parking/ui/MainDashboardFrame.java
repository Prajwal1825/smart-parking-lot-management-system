package com.prajwal.parking.ui;

import com.prajwal.parking.model.DashboardStats;
import com.prajwal.parking.model.ParkingRecord;
import com.prajwal.parking.model.ParkingSlot;
import com.prajwal.parking.service.ParkingService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainDashboardFrame extends JFrame {
    private final ParkingService service;
    private final StatCard totalCard = new StatCard("Total Slots", "0", Theme.BLUE);
    private final StatCard occupiedCard = new StatCard("Occupied", "0", Theme.RED);
    private final StatCard freeCard = new StatCard("Free Slots", "0", Theme.GREEN);
    private final StatCard vehicleCard = new StatCard("Today's Vehicles", "0", Theme.NAVY);
    private final DefaultTableModel recordModel = new DefaultTableModel(new String[]{"Vehicle No", "Owner", "Type", "Slot", "Entry", "Exit", "Fee", "Status"}, 0);
    private final JPanel slotsPanel = new JPanel(new GridLayout(0, 4, 10, 10));
    private final JTextField vehicleField = new JTextField();
    private final JTextField ownerField = new JTextField();
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Car", "Bike"});
    private final JTextField exitVehicleField = new JTextField();
    private final JLabel revenueLabel = new JLabel("₹0.00");
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public MainDashboardFrame(ParkingService service) {
        this.service = service;
        setTitle("Smart Parking Lot System");
        setSize(1180, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createMainContent(), BorderLayout.CENTER);
        setContentPane(root);

        refreshAll();
    }

    private JComponent createSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(220, 0));
        side.setBackground(Theme.NAVY);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(24, 20, 24, 20));

        JLabel title = new JLabel("Parking Admin");
        title.setForeground(Color.WHITE);
        title.setFont(Theme.TITLE);

        JLabel info = new JLabel("Simple minor project");
        info.setForeground(new Color(209, 213, 219));
        info.setFont(Theme.BODY);

        side.add(title);
        side.add(Box.createVerticalStrut(8));
        side.add(info);
        side.add(Box.createVerticalStrut(30));

        side.add(createMenuLabel("Dashboard"));
        side.add(createMenuLabel("Vehicle Entry"));
        side.add(createMenuLabel("Vehicle Exit"));
        side.add(createMenuLabel("Slot Status"));
        side.add(createMenuLabel("Parking Records"));
        side.add(Box.createVerticalGlue());

        JLabel creds = new JLabel("Smart Parking Lot System");
        creds.setForeground(new Color(209, 213, 219));
        creds.setFont(new Font("SansSerif", Font.PLAIN, 12));
        side.add(creds);
        return side;
    }

    private JLabel createMenuLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(Theme.SUBTITLE);
        label.setBorder(new EmptyBorder(10, 0, 10, 0));
        return label;
    }

    private JComponent createMainContent() {
        JPanel main = new JPanel(new BorderLayout(16, 16));
        main.setBackground(Theme.BG);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new GridLayout(1, 4, 14, 14));
        top.setOpaque(false);
        top.add(totalCard);
        top.add(occupiedCard);
        top.add(freeCard);
        top.add(vehicleCard);

        JPanel center = new JPanel(new GridLayout(1, 2, 16, 16));
        center.setOpaque(false);
        center.add(createFormPanel());
        center.add(createSlotPanel());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(createRecordPanel(), BorderLayout.CENTER);

        main.add(top, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);
        return main;
    }

    private JComponent createFormPanel() {
        JPanel wrapper = new JPanel(new GridLayout(2, 1, 16, 16));
        wrapper.setOpaque(false);
        wrapper.add(createEntryCard());
        wrapper.add(createExitCard());
        return wrapper;
    }

    private JComponent createEntryCard() {
        JPanel card = createCardPanel("Vehicle Entry");
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setOpaque(false);

        form.add(new JLabel("Vehicle Number"));
        form.add(vehicleField);
        form.add(new JLabel("Owner Name"));
        form.add(ownerField);
        form.add(new JLabel("Vehicle Type"));
        form.add(typeBox);

        JButton addButton = new JButton("Assign Slot & Park Vehicle");
        addButton.setBackground(Theme.BLUE);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> handleEntry());

        card.add(form, BorderLayout.CENTER);
        card.add(addButton, BorderLayout.SOUTH);
        return card;
    }

    private JComponent createExitCard() {
        JPanel card = createCardPanel("Vehicle Exit & Billing");
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setOpaque(false);

        revenueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        revenueLabel.setForeground(Theme.GREEN);

        form.add(new JLabel("Vehicle Number"));
        form.add(exitVehicleField);
        form.add(new JLabel("Today's Revenue"));
        form.add(revenueLabel);

        JButton exitButton = new JButton("Calculate Fee & Exit");
        exitButton.setBackground(Theme.RED);
        exitButton.setForeground(Color.WHITE);
        exitButton.setFocusPainted(false);
        exitButton.addActionListener(e -> handleExit());

        card.add(form, BorderLayout.CENTER);
        card.add(exitButton, BorderLayout.SOUTH);
        return card;
    }

    private JComponent createSlotPanel() {
        JPanel card = createCardPanel("Live Slot Status");
        slotsPanel.setOpaque(false);
        card.add(new JScrollPane(slotsPanel), BorderLayout.CENTER);
        return card;
    }

    private JComponent createRecordPanel() {
        JPanel card = createCardPanel("Parking Records");
        JTable table = new JTable(recordModel);
        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 260));
        return card;
    }

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                new EmptyBorder(16, 16, 16, 16)
        ));
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.SUBTITLE);
        panel.add(heading, BorderLayout.NORTH);
        return panel;
    }

    private void handleEntry() {
        try {
            String vehicle = vehicleField.getText().trim().toUpperCase();
            String owner = ownerField.getText().trim();
            String type = String.valueOf(typeBox.getSelectedItem());
            if (vehicle.isEmpty() || owner.isEmpty()) {
                throw new IllegalArgumentException("Please enter vehicle number and owner name");
            }
            ParkingRecord record = service.parkVehicle(vehicle, owner, type);
            JOptionPane.showMessageDialog(this,
                    "Vehicle parked successfully\nSlot: " + record.getSlotNumber(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            vehicleField.setText("");
            ownerField.setText("");
            refreshAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Entry Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleExit() {
        try {
            String vehicle = exitVehicleField.getText().trim().toUpperCase();
            if (vehicle.isEmpty()) {
                throw new IllegalArgumentException("Please enter vehicle number");
            }
            ParkingRecord record = service.exitVehicle(vehicle);
            JOptionPane.showMessageDialog(this,
                    "Vehicle exited successfully\nFee: ₹" + String.format("%.2f", record.getFee()),
                    "Exit Complete", JOptionPane.INFORMATION_MESSAGE);
            exitVehicleField.setText("");
            refreshAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Exit Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshAll() {
        DashboardStats stats = service.getDashboardStats();
        totalCard.setValue(String.valueOf(stats.getTotalSlots()));
        occupiedCard.setValue(String.valueOf(stats.getOccupiedSlots()));
        freeCard.setValue(String.valueOf(stats.getFreeSlots()));
        vehicleCard.setValue(String.valueOf(stats.getTodayVehicles()));
        revenueLabel.setText("₹" + String.format("%.2f", stats.getTodayRevenue()));

        refreshSlots(service.getSlots());
        refreshRecords(service.getRecentRecords());
    }

    private void refreshSlots(List<ParkingSlot> slots) {
        slotsPanel.removeAll();
        for (ParkingSlot slot : slots) {
            JPanel tile = new JPanel(new BorderLayout());
            tile.setBorder(new EmptyBorder(12, 12, 12, 12));
            tile.setBackground(slot.isOccupied() ? new Color(254, 226, 226) : new Color(220, 252, 231));
            JLabel number = new JLabel(slot.getSlotNumber(), SwingConstants.CENTER);
            number.setFont(new Font("SansSerif", Font.BOLD, 18));
            JLabel status = new JLabel(slot.isOccupied() ? "Occupied" : "Available", SwingConstants.CENTER);
            status.setForeground(slot.isOccupied() ? Theme.RED : Theme.GREEN);
            tile.add(number, BorderLayout.CENTER);
            tile.add(status, BorderLayout.SOUTH);
            slotsPanel.add(tile);
        }
        slotsPanel.revalidate();
        slotsPanel.repaint();
    }

    private void refreshRecords(List<ParkingRecord> records) {
        recordModel.setRowCount(0);
        for (ParkingRecord record : records) {
            recordModel.addRow(new Object[]{
                    record.getVehicleNumber(),
                    record.getOwnerName(),
                    record.getVehicleType(),
                    record.getSlotNumber(),
                    formatter.format(record.getEntryTime()),
                    record.getExitTime() == null ? "-" : formatter.format(record.getExitTime()),
                    "₹" + String.format("%.2f", record.getFee()),
                    record.getStatus()
            });
        }
    }
}
