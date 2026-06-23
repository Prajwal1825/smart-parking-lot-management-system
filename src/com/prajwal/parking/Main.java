package com.prajwal.parking;

import com.prajwal.parking.repository.InMemoryParkingRepository;
import com.prajwal.parking.repository.MySqlParkingRepository;
import com.prajwal.parking.repository.ParkingRepository;
import com.prajwal.parking.service.ParkingService;
import com.prajwal.parking.ui.LoginFrame;
import com.prajwal.parking.util.DatabaseConfig;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            ParkingRepository repository = createRepository();
            ParkingService service = new ParkingService(repository);
            new LoginFrame(service).setVisible(true);
        });
    }

    private static ParkingRepository createRepository() {
        try {
            DatabaseConfig config = DatabaseConfig.load();

            System.out.println("URL: " + config.url());
            System.out.println("USER: " + config.username());

            Class.forName("com.mysql.cj.jdbc.Driver");

            MySqlParkingRepository repository = new MySqlParkingRepository(config);

            repository.getDashboardStats();

            System.out.println("MySQL Connected Successfully!");

            return repository;

        } catch (Exception e) {
            System.out.println("MySQL connection failed!");
            e.printStackTrace();

            System.out.println("MySQL connection not available. Starting in demo mode.");
            return new InMemoryParkingRepository();
        }
    }
}