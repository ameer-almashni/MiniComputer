package com.minicomputer.app;

import com.minicomputer.exceptions.ComputerException;
import com.minicomputer.hardware.*;
import com.minicomputer.software.OpCode;
import com.minicomputer.software.Program;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Console application for the MiniComputer simulator. */
public class Main {
    private static final Scanner IN = new Scanner(System.in);
    private static Computer computer;

    public static void main(String[] args) {
        System.out.println("=== MiniComputer: An Object-Oriented Computer System Simulator ===");
        try {
            computer = new Computer("MiniPC", new CPU("Core i5", 4, 3.2), new RAM(1024), new HDD("HDD-500GB", 500_000, 7200));
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Choose: ");
                try {
                    running = handle(choice);
                } catch (ComputerException | IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());   // recoverable: back to the menu
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\n(input closed)");
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n---------------- MENU ----------------");
        System.out.println(" 1) Power on              2) Shut down           3) Show specifications");
        System.out.println(" 4) Power status          5) RAM info            6) Allocate RAM");
        System.out.println(" 7) Release RAM block     8) Read RAM cell       9) Write RAM cell");
        System.out.println("10) Storage info/files   11) Write file        12) Read file       13) Delete file");
        System.out.println("14) Replace storage      15) Replace RAM       16) Replace CPU");
        System.out.println("17) Connect device       18) Disconnect device 19) List devices    20) Use all devices");
        System.out.println("21) Run example program  22) Create & run program   23) Run program from file");
        System.out.println("24) Show CPU registers   25) Run automated demo      0) Exit");
    }

    private static boolean handle(int choice) throws ComputerException {
        switch (choice) {
            case 0: return false;
            case 1: System.out.println(computer.powerOn() ? "Computer powered ON." : "Already ON."); break;
            case 2: System.out.println(computer.shutDown() ? "Computer shut down (RAM cleared)." : "Already OFF."); break;
            case 3: System.out.println(computer.getSpecifications()); break;
            case 4: System.out.println(computer.getPowerStatus()); break;
            case 5: System.out.println(computer.getRamInfo()); break;
            case 6: {
                int base = computer.allocateMemory(readInt("Words to allocate: "));
                System.out.println("Allocated. Base address = " + base + " | " + computer.getRamInfo());
                break;
            }
            case 7: computer.releaseMemory(readInt("Base address of block: ")); System.out.println("Released. " + computer.getRamInfo()); break;
            case 8: {
                Object v = computer.readMemory(readInt("Address: "));
                System.out.println("Value: " + (v == null ? "(empty)" : v));
                break;
            }
            case 9: computer.writeMemory(readInt("Address: "), readDouble("Value: ")); System.out.println("Written."); break;
            case 10: System.out.println(computer.getStorageInfo() + "\n" + computer.listFiles()); break;
            case 11: {
                String f = readLine("File name: ");
                System.out.printf("Written in %.1f ms%n", computer.writeFile(f, readInt("Size (MB): ")));
                break;
            }
            case 12: System.out.printf("Read in %.1f ms%n", computer.readFile(readLine("File name: "))); break;
            case 13: System.out.println("Deleted, freed " + computer.deleteFile(readLine("File name: ")) + " MB"); break;
            case 14: replaceStorage(); break;
            case 15: {
                RAM old = computer.replaceRam(new RAM(readInt("New RAM capacity (words): ")));
                System.out.println("RAM replaced (old: " + old.getTotal() + " words).");
                break;
            }
            case 16: {
                String model = readLine("Model: ");
                CPU old = computer.replaceCpu(new CPU(model, readInt("Cores: "), readDouble("Clock (GHz): ")));
                System.out.println("CPU replaced (old: " + old.getModel() + ").");
                break;
            }
            case 17: connectDevice(); break;
            case 18: computer.disconnectDevice(readLine("Device name: ")); System.out.println("Disconnected."); break;
            case 19: System.out.println(computer.listPeripherals()); break;
            case 20: computer.operateAllDevices().forEach(s -> System.out.println("  " + s)); break;
            case 21: runExample(); break;
            case 22: createAndRun(); break;
            case 23: runFromFile(); break;
            case 24: System.out.println(computer.getCpuInfo()); break;
            case 25: Demo.run(); break;
            default: System.out.println("Unknown option.");
        }
        return true;
    }

    private static void replaceStorage() throws ComputerException {
        System.out.println("1) HDD   2) SSD");
        int type = readInt("Type: ");
        String name = readLine("Device name: ");
        int cap = readInt("Capacity (MB): ");
        Storage s = (type == 1) ? new HDD(name, cap, readInt("RPM: ")) : new SSD(name, cap);
        Storage old = computer.replaceStorage(s);
        System.out.println("Replaced " + old.getType() + " '" + old.getName() + "' with " + s.getType() + " '" + s.getName() + "'.");
    }

    private static void connectDevice() throws ComputerException {
        System.out.println("1) Printer  2) Keyboard  3) Monitor  4) External drive");
        int type = readInt("Type: ");
        String name = readLine("Device name: ");
        Connectable d;
        switch (type) {
            case 1: d = new Printer(name, readInt("Pages per minute: ")); break;
            case 2: d = new Keyboard(name, readLine("Layout: ")); break;
            case 3: d = new Monitor(name, readLine("Resolution: ")); break;
            case 4: d = new ExternalDrive(name, readInt("Capacity (MB): ")); break;
            default: System.out.println("Unknown device type."); return;
        }
        computer.connectDevice(d);
        System.out.println(d.getDeviceName() + " connected.");
    }

    private static void runExample() throws ComputerException {
        Program p = new Program("Calculator", 128);
        for (String s : new String[]{"LOAD 10", "ADD 20", "SUB 5", "STORE 100", "PRINT", "HALT"}) p.addInstruction(s);
        computer.runProgram(p, System.out);
    }

    private static void createAndRun() throws ComputerException {
        Program p = new Program(readLine("Program name: "), readInt("Required memory (words): "));
        StringBuilder ops = new StringBuilder();
        for (OpCode o : OpCode.values()) ops.append(o).append(o.needsOperand() ? " <n>" : "").append("  ");
        System.out.println("Instructions: " + ops);
        System.out.println("Type one instruction per line, empty line to finish.");
        while (true) {
            String line = readLine("> ");
            if (line.isBlank()) break;
            try {
                p.addInstruction(line);
            } catch (ComputerException e) {
                System.out.println("Rejected: " + e.getMessage());
            }
        }
        System.out.println(p);
        computer.runProgram(p, System.out);
    }

    private static void runFromFile() throws ComputerException {
        String path = readLine("Program file path (e.g. programs/calculator.txt): ");
        try {
            computer.runProgram(Program.fromLines(Files.readAllLines(Paths.get(path))), System.out);
        } catch (IOException e) {
            System.out.println("Cannot read file: " + e.getMessage());
        }
    }

    // ---------- input helpers with validation ----------
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return IN.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            String s = readLine(prompt);
            try { return Integer.parseInt(s); }
            catch (NumberFormatException e) { System.out.println("Please enter a whole number."); }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            String s = readLine(prompt);
            try { return Double.parseDouble(s); }
            catch (NumberFormatException e) { System.out.println("Please enter a number."); }
        }
    }
}
