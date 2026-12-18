package com.minicomputer;

import java.util.ArrayList;

public class Computer {

    private String name;
    private CPU cpu;
    private RAM ram;
    private Storage storage;               // abstract type: can hold an HDD or an SSD
    private boolean poweredOn;
    private ArrayList<Connectable> connectedDevices;

    public Computer(String name, CPU cpu, RAM ram, Storage storage) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Computer name cannot be empty.");
        }
        if (cpu == null || ram == null || storage == null) {
            throw new IllegalArgumentException("CPU, RAM and Storage are required.");
        }
        this.name = name.trim();
        this.cpu = cpu;
        this.ram = ram;
        this.storage = storage;
        this.poweredOn = false;
        this.connectedDevices = new ArrayList<>();
    }

    // ---------- Power (Phase 1) ----------
    // Returns false if the computer is already ON.
    public boolean powerOn() {
        if (poweredOn) {
            return false;
        }
        poweredOn = true;
        return true;
    }

    // Returns false if the computer is already OFF. Registers are reset on shutdown.
    public boolean shutDown() {
        if (!poweredOn) {
            return false;
        }
        poweredOn = false;
        cpu.resetRegisters();
        return true;
    }

    public boolean isPoweredOn() {
        return poweredOn;
    }

    public void displayPowerStatus() {
        System.out.println("Power Status : " + (poweredOn ? "ON" : "OFF"));
    }

    public void displaySpecifications() {
        System.out.println("===== Computer Specifications =====");
        System.out.println("Computer Name : " + name);
        displayPowerStatus();
        System.out.println();
        cpu.displaySpecifications();
        System.out.println();
        ram.displayMemoryInfo();
        System.out.println();
        storage.displaySpecifications();   // HDD or SSD version runs here
        System.out.println();
        displayConnectedDevices();
    }

    // ---------- Getters (Phase 1) ----------
    public String getName() {
        return name;
    }

    public boolean setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        this.name = name.trim();
        return true;
    }

    public CPU getCpu() {
        return cpu;
    }

    public RAM getRam() {
        return ram;
    }

    public Storage getStorage() {
        return storage;
    }

    // ---------- Hardware replacement and upgrades (Phase 2) ----------
    // Rule: internal hardware can only be changed while the computer is OFF.
    // Works for HDD -> SSD, SSD -> HDD, or any other Storage object.
    public boolean replaceStorage(Storage newStorage) {
        if (poweredOn || newStorage == null || newStorage == storage) {
            return false;
        }
        storage = newStorage;
        return true;
    }

    // The new RAM module must have a larger capacity than the current one.
    public boolean upgradeRam(RAM newRam) {
        if (poweredOn || newRam == null
                || newRam.getTotalCapacityMB() <= ram.getTotalCapacityMB()) {
            return false;
        }
        ram = newRam;
        return true;
    }

    public boolean replaceCpu(CPU newCpu) {
        if (poweredOn || newCpu == null || newCpu == cpu) {
            return false;
        }
        cpu = newCpu;
        return true;
    }

    // ---------- Peripheral devices (Phase 2) ----------
    // Fails if the device is null, already connected, or another device has the same name.
    public boolean connectDevice(Connectable device) {
        if (device == null || isDeviceNameUsed(device.getDeviceName())) {
            return false;
        }
        if (!device.connect()) {
            return false;
        }
        connectedDevices.add(device);
        return true;
    }

    // deviceNumber is the number shown by displayConnectedDevices() (starts from 1).
    public boolean disconnectDevice(int deviceNumber) {
        if (deviceNumber < 1 || deviceNumber > connectedDevices.size()) {
            return false;
        }
        Connectable device = connectedDevices.get(deviceNumber - 1);
        if (!device.disconnect()) {
            return false;
        }
        connectedDevices.remove(deviceNumber - 1);
        return true;
    }

    public void displayConnectedDevices() {
        System.out.println("=== Connected Devices ===");
        if (connectedDevices.isEmpty()) {
            System.out.println("No peripheral devices are connected.");
            return;
        }
        for (int i = 0; i < connectedDevices.size(); i++) {
            System.out.println((i + 1) + ". " + connectedDevices.get(i).getDeviceInfo());
        }
    }

    public int getConnectedDeviceCount() {
        return connectedDevices.size();
    }

    private boolean isDeviceNameUsed(String deviceName) {
        for (Connectable device : connectedDevices) {
            if (device.getDeviceName().equalsIgnoreCase(deviceName)) {
                return true;
            }
        }
        return false;
    }
}
