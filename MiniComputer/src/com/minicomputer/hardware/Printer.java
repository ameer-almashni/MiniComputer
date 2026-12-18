package com.minicomputer.hardware;

public class Printer extends PeripheralDevice {
    private final int pagesPerMinute;

    public Printer(String name, int pagesPerMinute) {
        super(name);
        if (pagesPerMinute <= 0) throw new IllegalArgumentException("Pages per minute must be positive");
        this.pagesPerMinute = pagesPerMinute;
    }

    @Override public String getDeviceType() { return "Printer"; }
    @Override public String operate() { return getDeviceName() + " is printing a test page (" + pagesPerMinute + " ppm)"; }
}
