package com.minicomputer.app;

import com.minicomputer.exceptions.ComputerException;
import com.minicomputer.hardware.*;
import com.minicomputer.software.Program;

import java.util.List;

/** Automated demonstration of all three phases, including error recovery. */
public class Demo {
    private static final java.io.PrintStream OUT = System.out;

    public static void main(String[] args) { run(); }

    public static void run() {
        phase1();
        phase2();
        phase3();
    }

    private static void title(String t) { OUT.println("\n==================== " + t + " ===================="); }
    private static void step(String t) { OUT.println("\n--- " + t); }

    private static Computer build() {
        return new Computer("Lab-PC", new CPU("Core i5", 4, 3.2), new RAM(1024), new HDD("Seagate", 500_000, 7200));
    }

    // ------------------------------------------------------------------ Phase 1
    private static void phase1() {
        title("PHASE 1: basic computer, encapsulation, validation");
        Computer pc = build();
        OUT.println(pc.getSpecifications());

        step("Allocating RAM while powered OFF (must fail)");
        try { pc.allocateMemory(100); } catch (ComputerException e) { OUT.println("Error: " + e.getMessage()); }

        step("Power on, allocate and release RAM");
        pc.powerOn();
        OUT.println(pc.getPowerStatus());
        try {
            int base = pc.allocateMemory(300);
            OUT.println("Allocated 300 words at address " + base + " -> " + pc.getRamInfo());
            pc.releaseMemory(base);
            OUT.println("Released -> " + pc.getRamInfo());
            step("Allocating more RAM than available (must fail)");
            pc.allocateMemory(5000);
        } catch (ComputerException e) { OUT.println("Error: " + e.getMessage()); }

        step("Negative capacity (must fail)");
        try { new RAM(-8); } catch (IllegalArgumentException e) { OUT.println("Error: " + e.getMessage()); }
        try { new SSD("bad", 0); } catch (IllegalArgumentException e) { OUT.println("Error: " + e.getMessage()); }
        OUT.println(pc.getStorageInfo());
    }

    // ------------------------------------------------------------------ Phase 2
    private static void phase2() {
        title("PHASE 2: inheritance, interfaces, polymorphism, upgrades");
        Computer pc = build();
        pc.powerOn();

        step("Polymorphism: the same write/read calls on HDD and on SSD");
        try {
            Storage[] devices = {new HDD("HDD-1TB", 1_000_000, 7200), new SSD("SSD-512GB", 512_000)};
            for (Storage s : devices) {
                double w = s.write("movie.mkv", 2000);
                double r = s.read("movie.mkv");
                OUT.printf("%s: write 2000 MB = %.1f ms, read = %.1f ms%n", s.getType(), w, r);
            }
            pc.writeFile("report.pdf", 50);
            OUT.printf("Through Computer on %s: read report.pdf = %.1f ms%n", pc.getStorageInfo().split(" ")[0], pc.readFile("report.pdf"));
        } catch (ComputerException e) { OUT.println("Error: " + e.getMessage()); }

        step("Upgrade while ON (must fail)");
        try { pc.replaceStorage(new SSD("SSD-512GB", 512_000)); } catch (ComputerException e) { OUT.println("Error: " + e.getMessage()); }

        step("Shut down, then upgrade storage / RAM / CPU");
        pc.shutDown();
        try {
            Storage old = pc.replaceStorage(new SSD("SSD-512GB", 512_000));
            pc.replaceRam(new RAM(4096));
            pc.replaceCpu(new CPU("Core i9", 12, 4.8));
            OUT.println("Replaced " + old.getType() + " with SSD");
            OUT.println(pc.getSpecifications());
        } catch (ComputerException e) { OUT.println("Error: " + e.getMessage()); }

        step("Connect peripherals through the Connectable interface");
        try {
            pc.connectDevice(new Printer("HP-LaserJet", 30));
            pc.connectDevice(new Keyboard("Logitech-K120", "US"));
            Monitor monitor = new Monitor("Dell-24", "1920x1080");
            pc.connectDevice(monitor);
            pc.connectDevice(new ExternalDrive("USB-Backup", 64_000));
            OUT.println(pc.listPeripherals());
            step("Same method (operate) - different behaviour per device");
            pc.operateAllDevices().forEach(s -> OUT.println("  " + s));
            step("Connecting the same monitor twice (must fail)");
            pc.connectDevice(monitor);
        } catch (ComputerException e) { OUT.println("Error: " + e.getMessage()); }
        try {
            pc.disconnectDevice("HP-LaserJet");
            OUT.println("Disconnected HP-LaserJet. Remaining:\n" + pc.listPeripherals());
        } catch (ComputerException e) { OUT.println("Error: " + e.getMessage()); }
    }

    // ------------------------------------------------------------------ Phase 3
    private static void phase3() {
        title("PHASE 3: program execution and exception handling");
        Computer pc = build();

        step("Scenario 1: run while powered OFF -> ComputerPoweredOffException");
        attempt(pc, "Calculator", 128, "LOAD 10", "ADD 20", "SUB 5", "STORE 100", "PRINT", "HALT");

        pc.powerOn();
        step("Test 1: successful program (Calculator)");
        attempt(pc, "Calculator", 128, "LOAD 10", "ADD 20", "SUB 5", "STORE 100", "PRINT", "HALT");
        OUT.println("RAM after run: " + pc.getRamInfo() + " | " + pc.getCpuInfo());

        step("Test 2: memory operations (STORE / LOADM / MUL / DIV)");
        attempt(pc, "MemoryOps", 64, "LOAD 6", "MUL 7", "STORE 20", "LOAD 100", "DIV 4", "PRINT", "LOADM 20", "PRINT", "HALT");

        step("Test 3 / Scenario 2: division by zero -> DivisionByZeroException");
        attempt(pc, "BrokenDivision", 32, "LOAD 50", "DIV 0", "PRINT", "HALT");

        step("Scenario 3: insufficient memory -> InsufficientMemoryException");
        attempt(pc, "HugeProgram", 999_999, "LOAD 1", "HALT");

        step("Scenario 4: invalid memory address -> InvalidMemoryAddressException");
        attempt(pc, "BadAddress", 16, "LOAD 5", "STORE 500", "HALT");

        step("Scenario 5: unsupported instruction -> InvalidInstructionException");
        attempt(pc, "BadOpcode", 16, "LOAD 5", "JUMP 3", "HALT");

        step("Scenario 6: program without HALT -> InvalidInstructionException");
        attempt(pc, "NoHalt", 16, "LOAD 5", "PRINT");

        step("Recovery: the computer still works - run Calculator again");
        attempt(pc, "Calculator", 128, "LOAD 10", "ADD 20", "SUB 5", "STORE 100", "PRINT", "HALT");
        OUT.println("RAM: " + pc.getRamInfo());
    }

    /** Builds a program from text and runs it; any simulator error is reported and the demo carries on. */
    private static void attempt(Computer pc, String name, int memory, String... code) {
        try {
            Program p = new Program(name, memory);
            for (String c : code) p.addInstruction(c);   // may throw InvalidInstructionException
            pc.runProgram(p, OUT);
        } catch (ComputerException e) {
            OUT.println("Execution failed [" + e.getClass().getSimpleName() + "]: " + e.getMessage());
        }
    }
}
