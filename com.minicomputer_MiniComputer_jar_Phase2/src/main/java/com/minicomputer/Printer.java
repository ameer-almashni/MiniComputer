package com.minicomputer;

public class Printer implements Connectable {

    private String deviceName;
    private int pagesPerMinute;
    private boolean connected;

    public Printer(String deviceName, int pagesPerMinute) {
        if (deviceName == null || deviceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Printer name cannot be empty.");
        }
        if (pagesPerMinute <= 0) {
            throw new IllegalArgumentException("Pages per minute must be greater than zero.");
        }
        this.deviceName = deviceName.trim();
        this.pagesPerMinute = pagesPerMinute;
        this.connected = false;
    }

    @Override
    public boolean connect() {
        if (connected) {
            return false;
        }
        connected = true;
        System.out.println("[Printer] " + deviceName + " connected via USB. Ready to print.");
        return true;
    }

    @Override
    public boolean disconnect() {
        if (!connected) {
            return false;
        }
        connected = false;
        System.out.println("[Printer] " + deviceName + " disconnected. Print queue cleared.");
        return true;
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public String getDeviceName() {
        return deviceName;
    }

    @Override
    public String getDeviceInfo() {
        return "Printer | " + deviceName + " | " + pagesPerMinute + " pages/min";
    }

    public int getPagesPerMinute() {
        return pagesPerMinute;
    }
}
