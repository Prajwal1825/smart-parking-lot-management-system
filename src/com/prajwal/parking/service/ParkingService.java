package com.prajwal.parking.service;

import com.prajwal.parking.model.DashboardStats;
import com.prajwal.parking.model.ParkingRecord;
import com.prajwal.parking.model.ParkingSlot;
import com.prajwal.parking.repository.ParkingRepository;

import java.time.LocalDateTime;
import java.util.List;

public class ParkingService {
    private final ParkingRepository repository;

    public ParkingService(ParkingRepository repository) {
        this.repository = repository;
    }

    public boolean login(String username, String password) {
        return repository.authenticate(username, password);
    }

    public DashboardStats getDashboardStats() {
        return repository.getDashboardStats();
    }

    public List<ParkingSlot> getSlots() {
        return repository.getAllSlots();
    }

    public ParkingRecord parkVehicle(String vehicleNumber, String ownerName, String vehicleType) {
        ParkingSlot available = repository.findFirstAvailableSlot()
                .orElseThrow(() -> new IllegalStateException("No free slots available"));
        return repository.parkVehicle(vehicleNumber, ownerName, vehicleType, available.getSlotNumber());
    }

    public ParkingRecord exitVehicle(String vehicleNumber) {
        ParkingRecord active = repository.findActiveRecordByVehicle(vehicleNumber)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle is not currently parked"));
        double fee = calculateFee(active.getVehicleType(), active.getEntryTime(), LocalDateTime.now());
        return repository.exitVehicle(vehicleNumber, fee);
    }

    public List<ParkingRecord> getRecentRecords() {
        return repository.getRecentRecords();
    }

    private double calculateFee(String vehicleType, LocalDateTime entry, LocalDateTime exit) {
        long minutes = Math.max(1, java.time.Duration.between(entry, exit).toMinutes());
        int hours = (int) Math.ceil(minutes / 60.0);
        double rate = "Bike".equalsIgnoreCase(vehicleType) ? 20.0 : 40.0;
        return hours * rate;
    }
}
