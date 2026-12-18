package com.minicomputer.hardware;

import com.minicomputer.exceptions.ComputerException;
import com.minicomputer.exceptions.HardwareException;
import com.minicomputer.exceptions.StorageFullException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Abstract storage device (capacity in MB). Common bookkeeping lives here;
 * subclasses decide how long reading/writing takes.
 */
public abstract class Storage {
    private final String name;
    private final int capacityMB;
    private int usedMB;
    private final Map<String, Integer> files = new LinkedHashMap<>();

    protected Storage(String name, int capacityMB) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Storage name must not be empty");
        if (capacityMB <= 0) throw new IllegalArgumentException("Storage capacity must be positive");
        this.name = name.trim();
        this.capacityMB = capacityMB;
    }

    public String getName() { return name; }
    public int getCapacityMB() { return capacityMB; }
    public int getUsedMB() { return usedMB; }
    public int getAvailableMB() { return capacityMB - usedMB; }
    public Map<String, Integer> getFiles() { return Collections.unmodifiableMap(files); }

    /** Type label, e.g. "HDD" or "SSD". */
    public abstract String getType();

    /** Reads a file; returns the simulated access time in milliseconds. */
    public abstract double read(String fileName) throws ComputerException;

    /** Writes a file; returns the simulated access time in milliseconds. */
    public abstract double write(String fileName, int sizeMB) throws ComputerException;

    // ---- shared logic used by subclasses ----
    protected void store(String fileName, int sizeMB) throws ComputerException {
        if (fileName == null || fileName.isBlank()) throw new IllegalArgumentException("File name must not be empty");
        if (sizeMB <= 0) throw new IllegalArgumentException("File size must be positive");
        if (files.containsKey(fileName)) throw new HardwareException("File '" + fileName + "' already exists");
        if (sizeMB > getAvailableMB())
            throw new StorageFullException("Need " + sizeMB + " MB but only " + getAvailableMB() + " MB are free on " + name);
        files.put(fileName, sizeMB);
        usedMB += sizeMB;
    }

    protected int sizeOf(String fileName) throws HardwareException {
        Integer size = files.get(fileName);
        if (size == null) throw new HardwareException("File '" + fileName + "' not found on " + name);
        return size;
    }

    /** Removes a file and returns the space it used (MB). */
    public int remove(String fileName) throws HardwareException {
        int size = sizeOf(fileName);
        files.remove(fileName);
        usedMB -= size;
        return size;
    }

    public String describe() {
        return getType() + " '" + name + "': capacity=" + capacityMB + " MB, used=" + usedMB
                + " MB, available=" + getAvailableMB() + " MB";
    }

    @Override
    public String toString() { return describe(); }
}
