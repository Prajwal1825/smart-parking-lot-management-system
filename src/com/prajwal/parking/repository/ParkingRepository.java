package com.prajwal.parking.repository;

import com.prajwal.parking.model.DashboardStats;
import com.prajwal.parking.model.ParkingRecord;
import com.prajwal.parking.model.ParkingSlot;

import java.util.List;
import java.util.Optional;

public interface ParkingRepository {
    DashboardStats getDashboardStats();
    List<ParkingSlot> getAllSlots();
    Optional<ParkingSlot> findFirstAvailableSlot();
    ParkingRecord parkVehicle(String vehicleNumber, String ownerName, String vehicleType, String slotNumber);
    Optional<ParkingRecord> findActiveRecordByVehicle(String vehicleNumber);
    ParkingRecord exitVehicle(String vehicleNumber, double fee);
    List<ParkingRecord> getRecentRecords();
    boolean authenticate(String username, String password);
}
