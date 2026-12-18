package com.minicomputer.hardware;

public class Monitor extends PeripheralDevice {
    private final String resolution;

    public Monitor(String name, String resolution) {
        super(name);
        this.resolution = (resolution == null || resolution.isBlank()) ? "1920x1080" : resolution.trim();
    }

    @Override public String getDeviceType() { return "Monitor"; }
    @Override public String operate() { return getDeviceName() + " is displaying the desktop at " + resolution; }
}
