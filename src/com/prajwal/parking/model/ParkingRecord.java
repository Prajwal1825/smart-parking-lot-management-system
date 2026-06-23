package com.prajwal.parking.model;

import java.time.Duration;
import java.time.LocalDateTime;

public class ParkingRecord {
    private final int id;
    private final String vehicleNumber;
    private final String ownerName;
    private final String vehicleType;
    private final String slotNumber;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double fee;
    private String status;

    public ParkingRecord(int id, String vehicleNumber, String ownerName, String vehicleType,
                         String slotNumber, LocalDateTime entryTime, LocalDateTime exitTime,
                         double fee, String status) {
        this.id = id;
        this.vehicleNumber = vehicleNumber;
        this.ownerName = ownerName;
        this.vehicleType = vehicleType;
        this.slotNumber = slotNumber;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.fee = fee;
        this.status = status;
    }

    public int getId() { return id; }
    public String getVehicleNumber() { return vehicleNumber; }
    public String getOwnerName() { return ownerName; }
    public String getVehicleType() { return vehicleType; }
    public String getSlotNumber() { return slotNumber; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public LocalDateTime getExitTime() { return exitTime; }
    public double getFee() { return fee; }
    public String getStatus() { return status; }

    public void markExited(LocalDateTime exitTime, double fee) {
        this.exitTime = exitTime;
        this.fee = fee;
        this.status = "Exited";
    }

    public long parkedMinutesUntil(LocalDateTime end) {
        return Math.max(1, Duration.between(entryTime, end).toMinutes());
    }
}
