/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.minicomputer;

public class SSD extends Storage {

    private static final int READ_SPEED_MBPS = 550;
    private static final int WRITE_SPEED_MBPS = 500;
    private static final double ACCESS_LATENCY_MS = 0.1;

    public SSD(String deviceName, int totalCapacityGB) {
        super(deviceName, totalCapacityGB);
    }

    @Override
    public boolean read(int sizeGB) {
        if (!canRead(sizeGB)) {
            return false;
        }
        double seconds = calculateTransferTime(sizeGB, READ_SPEED_MBPS, ACCESS_LATENCY_MS);
        System.out.println("[SSD] Accessing flash memory cells directly (no moving parts)...");
        System.out.println("[SSD] Reading " + sizeGB + " GB at " + READ_SPEED_MBPS + " MB/s.");
        System.out.printf("[SSD] Read completed in about %.2f seconds.%n", seconds);
        return true;
    }

    @Override
    public boolean write(int sizeGB) {
        if (!storeData(sizeGB)) {
            return false;
        }
        double seconds = calculateTransferTime(sizeGB, WRITE_SPEED_MBPS, ACCESS_LATENCY_MS);
        System.out.println("[SSD] Writing directly to flash memory cells (no moving parts)...");
        System.out.println("[SSD] Writing " + sizeGB + " GB at " + WRITE_SPEED_MBPS + " MB/s.");
        System.out.printf("[SSD] Write completed in about %.2f seconds.%n", seconds);
        return true;
    }

    @Override
    public String getStorageType() {
        return "SSD (Solid State Drive)";
    }

    @Override
    public void displaySpecifications() {
        super.displaySpecifications();
        System.out.println("Technology         : Flash memory (no moving parts)");
        System.out.println("Read Speed         : " + READ_SPEED_MBPS + " MB/s");
        System.out.println("Write Speed        : " + WRITE_SPEED_MBPS + " MB/s");
        System.out.printf("Access Latency     : %.1f ms%n", ACCESS_LATENCY_MS);
    }
}
