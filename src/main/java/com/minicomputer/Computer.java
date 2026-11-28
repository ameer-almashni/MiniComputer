
package com.minicomputer;


public class Computer {

    private String name;
    private CPU cpu;
    private RAM ram;
    private Storage storage;
    private boolean poweredOn;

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
    }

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
        storage.displaySpecifications();
    }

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

    // Controlled access to the hardware components.
    public CPU getCpu() {
        return cpu;
    }

    public RAM getRam() {
        return ram;
    }

    public Storage getStorage() {
        return storage;
    }
}

