package com.prajwal.parking.repository;

import com.prajwal.parking.model.DashboardStats;
import com.prajwal.parking.model.ParkingRecord;
import com.prajwal.parking.model.ParkingSlot;
import com.prajwal.parking.util.DatabaseConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlParkingRepository implements ParkingRepository {
    private final DatabaseConfig config;

    public MySqlParkingRepository(DatabaseConfig config) {
        this.config = config;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(config.url(), config.username(), config.password());
    }

    @Override
    public DashboardStats getDashboardStats() {
        String sql = """
                SELECT
                  (SELECT COUNT(*) FROM parking_slots) AS total_slots,
                  (SELECT COUNT(*) FROM parking_slots WHERE status='Occupied') AS occupied_slots,
                  (SELECT COUNT(*) FROM parking_slots WHERE status='Available') AS free_slots,
                  (SELECT COUNT(*) FROM parking_records WHERE DATE(entry_time)=CURDATE()) AS today_vehicles,
                  (SELECT COALESCE(SUM(fee),0) FROM parking_records WHERE DATE(exit_time)=CURDATE()) AS today_revenue
                """;
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new DashboardStats(rs.getInt("total_slots"), rs.getInt("occupied_slots"), rs.getInt("free_slots"),
                    rs.getInt("today_vehicles"), rs.getDouble("today_revenue"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ParkingSlot> getAllSlots() {
        List<ParkingSlot> slots = new ArrayList<>();
        String sql = "SELECT id, slot_number, status FROM parking_slots ORDER BY slot_number";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                slots.add(new ParkingSlot(rs.getInt("id"), rs.getString("slot_number"), "Occupied".equalsIgnoreCase(rs.getString("status"))));
            }
            return slots;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<ParkingSlot> findFirstAvailableSlot() {
        String sql = "SELECT id, slot_number, status FROM parking_slots WHERE status='Available' ORDER BY slot_number LIMIT 1";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Optional.of(new ParkingSlot(rs.getInt("id"), rs.getString("slot_number"), false));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ParkingRecord parkVehicle(String vehicleNumber, String ownerName, String vehicleType, String slotNumber) {
        String insert = "INSERT INTO parking_records(vehicle_number, owner_name, vehicle_type, slot_number, entry_time, status, fee) VALUES (?, ?, ?, ?, NOW(), 'Parked', 0)";
        String updateSlot = "UPDATE parking_slots SET status='Occupied' WHERE slot_number=?";
        try (Connection con = getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement ps2 = con.prepareStatement(updateSlot)) {
                ps1.setString(1, vehicleNumber);
                ps1.setString(2, ownerName);
                ps1.setString(3, vehicleType);
                ps1.setString(4, slotNumber);
                ps1.executeUpdate();
                int id;
                try (ResultSet keys = ps1.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }
                ps2.setString(1, slotNumber);
                ps2.executeUpdate();
                con.commit();
                return new ParkingRecord(id, vehicleNumber, ownerName, vehicleType, slotNumber, LocalDateTime.now(), null, 0.0, "Parked");
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<ParkingRecord> findActiveRecordByVehicle(String vehicleNumber) {
        String sql = "SELECT * FROM parking_records WHERE vehicle_number=? AND status='Parked' ORDER BY entry_time DESC LIMIT 1";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, vehicleNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRecord(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ParkingRecord exitVehicle(String vehicleNumber, double fee) {
        ParkingRecord record = findActiveRecordByVehicle(vehicleNumber)
                .orElseThrow(() -> new IllegalArgumentException("Active vehicle not found"));
        String updateRecord = "UPDATE parking_records SET exit_time=NOW(), fee=?, status='Exited' WHERE id=?";
        String updateSlot = "UPDATE parking_slots SET status='Available' WHERE slot_number=?";
        try (Connection con = getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(updateRecord);
                 PreparedStatement ps2 = con.prepareStatement(updateSlot)) {
                ps1.setDouble(1, fee);
                ps1.setInt(2, record.getId());
                ps1.executeUpdate();
                ps2.setString(1, record.getSlotNumber());
                ps2.executeUpdate();
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        record.markExited(LocalDateTime.now(), fee);
        return record;
    }

    @Override
    public List<ParkingRecord> getRecentRecords() {
        List<ParkingRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM parking_records ORDER BY entry_time DESC";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                records.add(mapRecord(rs));
            }
            return records;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean authenticate(String username, String password) {
        String sql = "SELECT COUNT(*) FROM users WHERE username=? AND password=?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private ParkingRecord mapRecord(ResultSet rs) throws SQLException {
        Timestamp exitTs = rs.getTimestamp("exit_time");
        return new ParkingRecord(
                rs.getInt("id"),
                rs.getString("vehicle_number"),
                rs.getString("owner_name"),
                rs.getString("vehicle_type"),
                rs.getString("slot_number"),
                rs.getTimestamp("entry_time").toLocalDateTime(),
                exitTs == null ? null : exitTs.toLocalDateTime(),
                rs.getDouble("fee"),
                rs.getString("status")
        );
    }
}
