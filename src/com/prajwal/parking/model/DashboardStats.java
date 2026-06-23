package com.prajwal.parking.model;

public class DashboardStats {
    private final int totalSlots;
    private final int occupiedSlots;
    private final int freeSlots;
    private final int todayVehicles;
    private final double todayRevenue;

    public DashboardStats(int totalSlots, int occupiedSlots, int freeSlots, int todayVehicles, double todayRevenue) {
        this.totalSlots = totalSlots;
        this.occupiedSlots = occupiedSlots;
        this.freeSlots = freeSlots;
        this.todayVehicles = todayVehicles;
        this.todayRevenue = todayRevenue;
    }

    public int getTotalSlots() { return totalSlots; }
    public int getOccupiedSlots() { return occupiedSlots; }
    public int getFreeSlots() { return freeSlots; }
    public int getTodayVehicles() { return todayVehicles; }
    public double getTodayRevenue() { return todayRevenue; }
}
