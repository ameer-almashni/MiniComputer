package com.minicomputer.hardware;

import com.minicomputer.exceptions.ComputerException;

/** Hard disk drive: mechanical, so every access pays a seek + rotational latency. */
public class HDD extends Storage {
    private static final double READ_MBPS = 120;
    private static final double WRITE_MBPS = 100;
    private final int rpm;

    public HDD(String name, int capacityMB, int rpm) {
        super(name, capacityMB);
        if (rpm <= 0) throw new IllegalArgumentException("RPM must be positive");
        this.rpm = rpm;
    }

    public int getRpm() { return rpm; }

    @Override public String getType() { return "HDD"; }

    private double latencyMs() { return 8.5 + 30000.0 / rpm; } // seek + half a rotation

    @Override
    public double read(String fileName) throws ComputerException {
        int size = sizeOf(fileName);
        return latencyMs() + size / READ_MBPS * 1000;
    }

    @Override
    public double write(String fileName, int sizeMB) throws ComputerException {
        store(fileName, sizeMB);
        return latencyMs() + sizeMB / WRITE_MBPS * 1000;
    }

    @Override
    public String describe() { return super.describe() + ", " + rpm + " RPM"; }
}
