package com.minicomputer.hardware;

import com.minicomputer.exceptions.*;
import com.minicomputer.software.Program;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The complete computer. It is composed of a CPU, RAM and a Storage device (has-a) and manages
 * a collection of Connectable peripherals. It talks to storage and peripherals only through the
 * abstract Storage type and the Connectable interface (runtime polymorphism).
 */
public class Computer {
    private final String name;
    private CPU cpu;
    private RAM ram;
    private Storage storage;
    private boolean poweredOn;
    private final List<Connectable> peripherals = new ArrayList<>();

    public Computer(String name, CPU cpu, RAM ram, Storage storage) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Computer name must not be empty");
        if (cpu == null || ram == null || storage == null) throw new IllegalArgumentException("CPU, RAM and storage are required");
        this.name = name.trim();
        this.cpu = cpu;
        this.ram = ram;
        this.storage = storage;
    }

    // ---------- power ----------
    /** Returns false if the computer was already on. */
    public boolean powerOn() {
        if (poweredOn) return false;
        poweredOn = true;
        return true;
    }

    /** Returns false if the computer was already off. RAM is volatile so it is cleared. */
    public boolean shutDown() {
        if (!poweredOn) return false;
        poweredOn = false;
        cpu.reset();
        ram.clear();
        return true;
    }

    public boolean isPoweredOn() { return poweredOn; }
    public String getPowerStatus() { return "Power: " + (poweredOn ? "ON" : "OFF"); }
    public String getName() { return name; }

    private void requirePower(String action) throws ComputerPoweredOffException {
        if (!poweredOn) throw new ComputerPoweredOffException("Cannot " + action + ": the computer is powered off");
    }

    // ---------- information ----------
    public String getSpecifications() {
        StringBuilder sb = new StringBuilder("=== " + name + " ===\n");
        sb.append(cpu.describe()).append('\n').append(ram.describe()).append('\n')
          .append(storage.describe()).append('\n').append(getPowerStatus());
        return sb.toString();
    }

    public String getCpuInfo() { return cpu.describe() + " | " + cpu.registers(); }
    public String getRamInfo() { return ram.describe(); }
    public String getStorageInfo() { return storage.describe(); }
    public double getAccumulator() { return cpu.getAccumulator(); }
    public int getProgramCounter() { return cpu.getProgramCounter(); }

    // ---------- RAM ----------
    public int allocateMemory(int size) throws ComputerException {
        requirePower("allocate memory");
        return ram.allocate(size);
    }

    public void releaseMemory(int base) throws ComputerException {
        requirePower("release memory");
        ram.release(base);
    }

    public Object readMemory(int address) throws ComputerException {
        requirePower("read memory");
        return ram.read(address);
    }

    public void writeMemory(int address, double value) throws ComputerException {
        requirePower("write memory");
        ram.write(address, value);
    }

    // ---------- storage (polymorphic calls on Storage) ----------
    public double writeFile(String fileName, int sizeMB) throws ComputerException {
        requirePower("write to storage");
        return storage.write(fileName, sizeMB);
    }

    public double readFile(String fileName) throws ComputerException {
        requirePower("read from storage");
        return storage.read(fileName);
    }

    public int deleteFile(String fileName) throws ComputerException {
        requirePower("delete from storage");
        return storage.remove(fileName);
    }

    public String listFiles() {
        if (storage.getFiles().isEmpty()) return "(no files)";
        StringBuilder sb = new StringBuilder();
        storage.getFiles().forEach((f, s) -> sb.append("  ").append(f).append(" - ").append(s).append(" MB\n"));
        return sb.toString().stripTrailing();
    }

    // ---------- upgrades: only allowed while powered OFF ----------
    private void requireOff(String what) throws HardwareException {
        if (poweredOn) throw new HardwareException("Cannot replace " + what + " while the computer is ON - shut it down first");
    }

    public Storage replaceStorage(Storage newStorage) throws HardwareException {
        requireOff("storage");
        if (newStorage == null) throw new IllegalArgumentException("New storage must not be null");
        Storage old = storage;
        storage = newStorage;
        return old;
    }

    public RAM replaceRam(RAM newRam) throws HardwareException {
        requireOff("RAM");
        if (newRam == null) throw new IllegalArgumentException("New RAM must not be null");
        RAM old = ram;
        ram = newRam;
        return old;
    }

    public CPU replaceCpu(CPU newCpu) throws HardwareException {
        requireOff("CPU");
        if (newCpu == null) throw new IllegalArgumentException("New CPU must not be null");
        CPU old = cpu;
        cpu = newCpu;
        return old;
    }

    // ---------- peripherals (polymorphic calls on Connectable) ----------
    public void connectDevice(Connectable device) throws HardwareException {
        if (device == null) throw new IllegalArgumentException("Device must not be null");
        if (peripherals.contains(device)) throw new HardwareException(device.getDeviceName() + " is already attached to this computer");
        device.connect();
        peripherals.add(device);
    }

    public void disconnectDevice(String deviceName) throws HardwareException {
        Connectable found = findDevice(deviceName);
        found.disconnect();
        peripherals.remove(found);
    }

    private Connectable findDevice(String deviceName) throws HardwareException {
        for (Connectable d : peripherals)
            if (d.getDeviceName().equalsIgnoreCase(deviceName)) return d;
        throw new HardwareException("No connected device named '" + deviceName + "'");
    }

    public List<Connectable> getPeripherals() { return Collections.unmodifiableList(peripherals); }

    public String listPeripherals() {
        if (peripherals.isEmpty()) return "(no connected devices)";
        StringBuilder sb = new StringBuilder();
        for (Connectable d : peripherals) sb.append("  ").append(d).append('\n');
        return sb.toString().stripTrailing();
    }

    /** Same call on every device, different behaviour for each type. */
    public List<String> operateAllDevices() {
        List<String> results = new ArrayList<>();
        for (Connectable d : peripherals) results.add(d.operate());
        return results;
    }

    // ---------- program execution ----------
    /**
     * Verify power, check/allocate RAM, load instructions, run the CPU, then ALWAYS release RAM.
     * Errors are propagated to the caller so the application can report them and carry on.
     */
    public void runProgram(Program program, PrintStream out) throws ComputerException {
        if (program == null) throw new IllegalArgumentException("Program must not be null");
        requirePower("run a program");
        out.println("Program: " + program.getName());
        if (program.getInstructionCount() > program.getRequiredMemory())
            throw new InsufficientMemoryException("Program has " + program.getInstructionCount()
                    + " instructions but declares only " + program.getRequiredMemory() + " words of memory");
        int base = ram.allocate(program.getRequiredMemory());
        try {
            out.println("Loading program into RAM...");
            for (int i = 0; i < program.getInstructionCount(); i++)
                ram.write(base + i, program.getInstructions().get(i));
            out.println("Starting CPU execution...");
            cpu.execute(ram, base, program.getInstructionCount(), program.getRequiredMemory(), out);
            out.println("Program completed successfully.");
        } finally {
            try {
                ram.release(base);
                out.println("Memory released.");
            } catch (InvalidMemoryAddressException e) {
                out.println("Warning: could not release memory - " + e.getMessage());
            }
        }
    }

    @Override
    public String toString() { return getSpecifications(); }
}
