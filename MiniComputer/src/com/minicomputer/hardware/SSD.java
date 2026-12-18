package com.minicomputer.hardware;

import com.minicomputer.exceptions.ComputerException;

/** Solid state drive: no moving parts, tiny latency and high throughput. */
public class SSD extends Storage {
    private static final double READ_MBPS = 550;
    private static final double WRITE_MBPS = 500;
    private static final double LATENCY_MS = 0.1;

    public SSD(String name, int capacityMB) { super(name, capacityMB); }

    @Override public String getType() { return "SSD"; }

    @Override
    public double read(String fileName) throws ComputerException {
        int size = sizeOf(fileName);
        return LATENCY_MS + size / READ_MBPS * 1000;
    }

    @Override
    public double write(String fileName, int sizeMB) throws ComputerException {
        store(fileName, sizeMB);
        return LATENCY_MS + sizeMB / WRITE_MBPS * 1000;
    }
}
