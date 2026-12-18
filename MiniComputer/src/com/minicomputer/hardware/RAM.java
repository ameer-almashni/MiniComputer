package com.minicomputer.hardware;

import com.minicomputer.exceptions.InsufficientMemoryException;
import com.minicomputer.exceptions.InvalidMemoryAddressException;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/**
 * Main memory.
 * <p>Memory model: capacity is measured in <b>words</b> (1 word = 1 cell, addresses 0..capacity-1).
 * A cell can hold an Instruction or a number. Memory is handed out as contiguous blocks
 * (first-fit); a cell can only be read/written if it lies inside an allocated block.</p>
 */
public class RAM {
    private final int capacity;
    private int used;
    private final Object[] cells;
    private final TreeMap<Integer, Integer> blocks = new TreeMap<>(); // base address -> size

    public RAM(int capacityWords) {
        if (capacityWords <= 0) throw new IllegalArgumentException("RAM capacity must be positive");
        this.capacity = capacityWords;
        this.cells = new Object[capacityWords];
    }

    public int getTotal() { return capacity; }
    public int getUsed() { return used; }
    public int getAvailable() { return capacity - used; }
    public Map<Integer, Integer> getBlocks() { return Collections.unmodifiableMap(blocks); }

    /** Allocates a contiguous block and returns its base address. */
    public int allocate(int size) throws InsufficientMemoryException {
        if (size <= 0) throw new IllegalArgumentException("Allocation size must be positive");
        if (size > getAvailable())
            throw new InsufficientMemoryException("Requested " + size + " words but only " + getAvailable() + " are available");
        int cursor = 0;
        boolean found = false;
        for (Map.Entry<Integer, Integer> b : blocks.entrySet()) {
            if (b.getKey() - cursor >= size) { found = true; break; }
            cursor = b.getKey() + b.getValue();
        }
        if (!found && capacity - cursor < size)
            throw new InsufficientMemoryException("Memory is fragmented: no contiguous block of " + size + " words");
        blocks.put(cursor, size);
        used += size;
        return cursor;
    }

    /** Releases the block that starts at the given base address. */
    public void release(int base) throws InvalidMemoryAddressException {
        Integer size = blocks.remove(base);
        if (size == null) throw new InvalidMemoryAddressException("No allocated block starts at address " + base);
        for (int i = base; i < base + size; i++) cells[i] = null;
        used -= size;
    }

    public Object read(int address) throws InvalidMemoryAddressException {
        checkAddress(address);
        return cells[address];
    }

    public void write(int address, Object value) throws InvalidMemoryAddressException {
        checkAddress(address);
        cells[address] = value;
    }

    /** Memory is volatile: used when the computer shuts down. */
    public void clear() {
        blocks.clear();
        java.util.Arrays.fill(cells, null);
        used = 0;
    }

    private void checkAddress(int address) throws InvalidMemoryAddressException {
        if (address < 0 || address >= capacity)
            throw new InvalidMemoryAddressException("Address " + address + " is outside RAM (0-" + (capacity - 1) + ")");
        Map.Entry<Integer, Integer> e = blocks.floorEntry(address);
        if (e == null || address >= e.getKey() + e.getValue())
            throw new InvalidMemoryAddressException("Address " + address + " is not allocated");
    }

    public String describe() {
        return "RAM: total=" + capacity + " words, used=" + used + ", available=" + getAvailable();
    }

    @Override
    public String toString() { return describe(); }
}
