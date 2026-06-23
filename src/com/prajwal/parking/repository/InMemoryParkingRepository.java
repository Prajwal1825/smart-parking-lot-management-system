package com.prajwal.parking.repository;

import com.prajwal.parking.model.DashboardStats;
import com.prajwal.parking.model.ParkingRecord;
import com.prajwal.parking.model.ParkingSlot;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class InMemoryParkingRepository implements ParkingRepository {
    private final List<ParkingSlot> slots = new ArrayList<>();
    private final List<ParkingRecord> records = new ArrayList<>();
    private int nextRecordId = 1;

    public InMemoryParkingRepository() {
        for (int i = 1; i <= 12; i++) {
            slots.add(new ParkingSlot(i, "A" + i, false));
        }
        seedData();
    }

    private void seedData() {
        parkVehicle("KA01AB1234", "Rohit", "Car", "A1");
        parkVehicle("KA02CD5678", "Meena", "Bike", "A2");
        ParkingRecord exited = parkVehicle("KA03EF1111", "Kiran", "Car", "A3");
        exited.markExited(LocalDateTime.now().minusMinutes(20), 60.0);
        records.add(exited);
        slots.stream().filter(s -> s.getSlotNumber().equals("A3")).findFirst().ifPresent(s -> s.setOccupied(false));
    }

    @Override
    public DashboardStats getDashboardStats() {
        int total = slots.size();
        int occupied = (int) slots.stream().filter(ParkingSlot::isOccupied).count();
        int free = total - occupied;
        int todayVehicles = (int) records.stream().filter(r -> r.getEntryTime().toLocalDate().equals(LocalDate.now())).count();
        double revenue = records.stream().filter(r -> r.getExitTime() != null && r.getExitTime().toLocalDate().equals(LocalDate.now()))
                .mapToDouble(ParkingRecord::getFee).sum();
        return new DashboardStats(total, occupied, free, todayVehicles, revenue);
    }

    @Override
    public List<ParkingSlot> getAllSlots() {
        return new ArrayList<>(slots);
    }

    @Override
    public Optional<ParkingSlot> findFirstAvailableSlot() {
        return slots.stream().filter(s -> !s.isOccupied()).findFirst();
    }

    @Override
    public ParkingRecord parkVehicle(String vehicleNumber, String ownerName, String vehicleType, String slotNumber) {
        ParkingSlot slot = slots.stream().filter(s -> s.getSlotNumber().equals(slotNumber)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));
        if (slot.isOccupied()) {
            throw new IllegalStateException("Slot already occupied");
        }
        slot.setOccupied(true);
        ParkingRecord record = new ParkingRecord(nextRecordId++, vehicleNumber, ownerName, vehicleType,
                slotNumber, LocalDateTime.now(), null, 0.0, "Parked");
        records.add(record);
        return record;
    }

    @Override
    public Optional<ParkingRecord> findActiveRecordByVehicle(String vehicleNumber) {
        return records.stream()
                .filter(r -> r.getVehicleNumber().equalsIgnoreCase(vehicleNumber) && "Parked".equalsIgnoreCase(r.getStatus()))
                .findFirst();
    }

    @Override
    public ParkingRecord exitVehicle(String vehicleNumber, double fee) {
        ParkingRecord record = findActiveRecordByVehicle(vehicleNumber)
                .orElseThrow(() -> new IllegalArgumentException("Active vehicle not found"));
        record.markExited(LocalDateTime.now(), fee);
        slots.stream().filter(s -> s.getSlotNumber().equals(record.getSlotNumber())).findFirst().ifPresent(s -> s.setOccupied(false));
        return record;
    }

    @Override
    public List<ParkingRecord> getRecentRecords() {
        return records.stream()
                .sorted(Comparator.comparing(ParkingRecord::getEntryTime).reversed())
                .toList();
    }

    @Override
    public boolean authenticate(String username, String password) {
        return "admin".equalsIgnoreCase(username) && "admin123".equals(password);
    }
}
