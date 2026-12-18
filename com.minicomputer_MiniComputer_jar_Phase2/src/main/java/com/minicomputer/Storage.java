package com.minicomputer;

public abstract class Storage {

    private String deviceName;
    private int totalCapacityGB;
    private int usedCapacityGB;

    public Storage(String deviceName, int totalCapacityGB) {
        if (deviceName == null || deviceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Storage device name cannot be empty.");
        }
        if (totalCapacityGB <= 0) {
            throw new IllegalArgumentException("Storage capacity must be greater than zero.");
        }
        this.deviceName = deviceName.trim();
        this.totalCapacityGB = totalCapacityGB;
        this.usedCapacityGB = 0;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public int getTotalCapacityGB() {
        return totalCapacityGB;
    }

    public int getUsedCapacityGB() {
        return usedCapacityGB;
    }

    public int getAvailableCapacityGB() {
        return totalCapacityGB - usedCapacityGB;
    }

    // Shared capacity logic (from Phase 1). Fails if size is invalid or there is not enough space.
    public boolean storeData(int sizeGB) {
        if (sizeGB <= 0 || sizeGB > getAvailableCapacityGB()) {
            return false;
        }
        usedCapacityGB += sizeGB;
        return true;
    }

    // Fails if size is invalid or larger than the stored data.
    public boolean removeData(int sizeGB) {
        if (sizeGB <= 0 || sizeGB > usedCapacityGB) {
            return false;
        }
        usedCapacityGB -= sizeGB;
        return true;
    }

    // You can only read data that actually exists on the device.
    protected boolean canRead(int sizeGB) {
        return sizeGB > 0 && sizeGB <= usedCapacityGB;
    }

    // Simulated transfer time in seconds = size / speed + latency.
    protected double calculateTransferTime(int sizeGB, int speedMBps, double latencyMs) {
        return (sizeGB * 1024.0) / speedMBps + latencyMs / 1000.0;
    }

    // Each concrete storage type implements these in its own way.
    public abstract boolean read(int sizeGB);

    public abstract boolean write(int sizeGB);

    public abstract String getStorageType();

    // Subclasses override this, call super, and then add their own details.
    public void displaySpecifications() {
        System.out.println("=== Storage Specifications ===");
        System.out.println("Type               : " + getStorageType());
        System.out.println("Device Name        : " + deviceName);
        System.out.println("Total Capacity     : " + totalCapacityGB + " GB");
        System.out.println("Used Capacity      : " + usedCapacityGB + " GB");
        System.out.println("Available Capacity : " + getAvailableCapacityGB() + " GB");
    }
}
