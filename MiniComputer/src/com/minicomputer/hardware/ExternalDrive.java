package com.minicomputer.hardware;

public class ExternalDrive extends PeripheralDevice {
    private final int capacityMB;

    public ExternalDrive(String name, int capacityMB) {
        super(name);
        if (capacityMB <= 0) throw new IllegalArgumentException("Capacity must be positive");
        this.capacityMB = capacityMB;
    }

    @Override public String getDeviceType() { return "External Drive"; }
    @Override public String operate() { return getDeviceName() + " is mounted (" + capacityMB + " MB available for backup)"; }
}
