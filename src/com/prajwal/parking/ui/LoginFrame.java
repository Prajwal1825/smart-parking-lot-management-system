package com.prajwal.parking.ui;

import com.prajwal.parking.service.ParkingService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    public LoginFrame(ParkingService service) {
        setTitle("Smart Parking Lot System - Login");
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.CARD);
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Smart Parking Lot System");
        title.setFont(Theme.TITLE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Minor project with interactive UI");
        subtitle.setFont(Theme.BODY);
        subtitle.setForeground(new Color(107, 114, 128));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField usernameField = new JTextField("admin");
        JPasswordField passwordField = new JPasswordField("admin123");
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(Theme.BLUE);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));
        card.add(new JLabel("Username"));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(12));
        card.add(new JLabel("Password"));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(18));
        card.add(loginButton);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (service.login(username, password)) {
                dispose();
                new MainDashboardFrame(service).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        root.add(card, BorderLayout.CENTER);
        setContentPane(root);
    }
}
