/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.minicomputer;

public class HDD extends Storage {

    private static final int ROTATION_SPEED_RPM = 7200;
    private static final int READ_SPEED_MBPS = 120;
    private static final int WRITE_SPEED_MBPS = 100;
    private static final double SEEK_TIME_MS = 12.0;

    public HDD(String deviceName, int totalCapacityGB) {
        super(deviceName, totalCapacityGB);
    }

    @Override
    public boolean read(int sizeGB) {
        if (!canRead(sizeGB)) {
            return false;
        }
        double seconds = calculateTransferTime(sizeGB, READ_SPEED_MBPS, SEEK_TIME_MS);
        System.out.println("[HDD] Spinning the platters and moving the read head...");
        System.out.println("[HDD] Reading " + sizeGB + " GB at " + READ_SPEED_MBPS + " MB/s.");
        System.out.printf("[HDD] Read completed in about %.2f seconds.%n", seconds);
        return true;
    }

    @Override
    public boolean write(int sizeGB) {
        if (!storeData(sizeGB)) {
            return false;
        }
        double seconds = calculateTransferTime(sizeGB, WRITE_SPEED_MBPS, SEEK_TIME_MS);
        System.out.println("[HDD] Moving the write head over the spinning platters...");
        System.out.println("[HDD] Writing " + sizeGB + " GB at " + WRITE_SPEED_MBPS + " MB/s.");
        System.out.printf("[HDD] Write completed in about %.2f seconds.%n", seconds);
        return true;
    }

    @Override
    public String getStorageType() {
        return "HDD (Hard Disk Drive)";
    }

    @Override
    public void displaySpecifications() {
        super.displaySpecifications();
        System.out.println("Rotation Speed     : " + ROTATION_SPEED_RPM + " RPM");
        System.out.println("Read Speed         : " + READ_SPEED_MBPS + " MB/s");
        System.out.println("Write Speed        : " + WRITE_SPEED_MBPS + " MB/s");
        System.out.printf("Seek Time          : %.1f ms%n", SEEK_TIME_MS);
    }
}
