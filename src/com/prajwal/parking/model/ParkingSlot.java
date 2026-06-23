package com.prajwal.parking.model;

public class ParkingSlot {
    private final int id;
    private final String slotNumber;
    private boolean occupied;

    public ParkingSlot(int id, String slotNumber, boolean occupied) {
        this.id = id;
        this.slotNumber = slotNumber;
        this.occupied = occupied;
    }

    public int getId() {
        return id;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    @Override
    public String toString() {
        return slotNumber;
    }
}
