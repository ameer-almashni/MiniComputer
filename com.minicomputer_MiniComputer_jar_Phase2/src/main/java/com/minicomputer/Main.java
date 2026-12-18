package com.minicomputer;

import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Computer computer = createComputer();
        System.out.println("Computer created successfully: " + computer.getName());

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            handleChoice(choice, computer);
        } while (choice != 0);
    }

    // Keeps asking until a valid computer can be created.
    private static Computer createComputer() {
        while (true) {
            try {
                Storage storage = askForStorage();
                return new Computer("MiniPC-X1",
                        new CPU("Intel Core i5", 4, 3.2),
                        new RAM(8192),
                        storage);
            } catch (IllegalArgumentException e) {
                System.out.println("Failed to create computer: " + e.getMessage());
            }
        }
    }

    // The return type is Storage, but the real object is an HDD or an SSD.
    private static Storage askForStorage() {
        int type;
        while (true) {
            type = readInt("Storage type (1 = HDD, 2 = SSD): ");
            if (type == 1 || type == 2) {
                break;
            }
            System.out.println("Invalid choice. Enter 1 for HDD or 2 for SSD.");
        }
        int capacity = readInt("Storage capacity (GB): ");
        if (type == 1) {
            return new HDD("Seagate Barracuda", capacity);
        }
        return new SSD("Samsung 870 EVO", capacity);
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("========== MiniComputer Menu ==========");
        System.out.println("1.  Display computer specifications");
        System.out.println("2.  Power ON");
        System.out.println("3.  Power OFF");
        System.out.println("4.  Display RAM information");
        System.out.println("5.  Allocate RAM");
        System.out.println("6.  Release RAM");
        System.out.println("7.  Display storage information");
        System.out.println("8.  Read from storage");
        System.out.println("9.  Write to storage");
        System.out.println("10. Replace storage device");
        System.out.println("11. Upgrade RAM");
        System.out.println("12. Replace CPU");
        System.out.println("13. Connect peripheral device");
        System.out.println("14. Disconnect peripheral device");
        System.out.println("15. Display connected devices");
        System.out.println("16. Remove data from storage");
        System.out.println("17. Run polymorphism demonstration");
        System.out.println("0.  Exit");
        System.out.println("=======================================");
    }

    private static void handleChoice(int choice, Computer computer) {
        System.out.println();
        switch (choice) {
            case 1:
                computer.displaySpecifications();
                break;
            case 2:
                if (computer.powerOn()) {
                    System.out.println("Computer powered ON.");
                } else {
                    System.out.println("The computer is already ON.");
                }
                break;
            case 3:
                if (computer.shutDown()) {
                    System.out.println("Computer shut down. CPU registers were reset.");
                } else {
                    System.out.println("The computer is already OFF.");
                }
                break;
            case 4:
                computer.getRam().displayMemoryInfo();
                break;
            case 5:
                int allocateAmount = readInt("Enter amount of RAM to allocate (MB): ");
                if (computer.getRam().allocate(allocateAmount)) {
                    System.out.println(allocateAmount + " MB allocated successfully.");
                } else {
                    System.out.println("Allocation failed: the amount must be positive "
                            + "and not more than the available memory.");
                }
                break;
            case 6:
                int releaseAmount = readInt("Enter amount of RAM to release (MB): ");
                if (computer.getRam().release(releaseAmount)) {
                    System.out.println(releaseAmount + " MB released successfully.");
                } else {
                    System.out.println("Release failed: the amount must be positive "
                            + "and not more than the used memory.");
                }
                break;
            case 7:
                computer.getStorage().displaySpecifications();
                break;
            case 8:
                readFromStorage(computer);
                break;
            case 9:
                writeToStorage(computer);
                break;
            case 10:
                replaceStorage(computer);
                break;
            case 11:
                upgradeRam(computer);
                break;
            case 12:
                replaceCpu(computer);
                break;
            case 13:
                connectDevice(computer);
                break;
            case 14:
                disconnectDevice(computer);
                break;
            case 15:
                computer.displayConnectedDevices();
                break;
            case 16:
                removeFromStorage(computer);
                break;
            case 17:
                demonstratePolymorphism();
                break;
            case 0:
                System.out.println("Exiting MiniComputer. Goodbye!");
                break;
            default:
                System.out.println("Invalid menu choice. Please select a number from 0 to 17.");
        }
    }

    // ---------- Storage operations ----------
    private static void readFromStorage(Computer computer) {
        Storage storage = computer.getStorage();   // HDD or SSD: we do not care which
        int size = readInt("Enter data size to read (GB): ");
        if (storage.read(size)) {
            System.out.println(size + " GB read successfully.");
        } else {
            System.out.println("Read failed: the size must be positive "
                    + "and not more than the stored data.");
        }
    }

    private static void writeToStorage(Computer computer) {
        Storage storage = computer.getStorage();
        int size = readInt("Enter data size to write (GB): ");
        if (storage.write(size)) {
            System.out.println(size + " GB written successfully.");
        } else {
            System.out.println("Write failed: the size must be positive "
                    + "and not more than the available space.");
        }
    }

    private static void removeFromStorage(Computer computer) {
        int size = readInt("Enter data size to remove (GB): ");
        if (computer.getStorage().removeData(size)) {
            System.out.println(size + " GB removed successfully.");
        } else {
            System.out.println("Remove failed: the size must be positive "
                    + "and not more than the stored data.");
        }
    }

    // ---------- Hardware replacement and upgrades ----------
    // Prints a clear message when the computer is ON. Computer enforces the rule too.
    private static boolean checkPoweredOff(Computer computer) {
        if (computer.isPoweredOn()) {
            System.out.println("Denied: internal hardware can only be replaced or upgraded "
                    + "while the computer is powered OFF.");
            System.out.println("Please power OFF the computer first (option 3).");
            return false;
        }
        return true;
    }

    private static void replaceStorage(Computer computer) {
        if (!checkPoweredOff(computer)) {
            return;
        }
        try {
            Storage newStorage = askForStorage();
            if (computer.replaceStorage(newStorage)) {
                System.out.println("Storage replaced with " + newStorage.getStorageType()
                        + ". The new device is empty.");
            } else {
                System.out.println("Replacement failed.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Replacement failed: " + e.getMessage());
        }
    }

    private static void upgradeRam(Computer computer) {
        if (!checkPoweredOff(computer)) {
            return;
        }
        int newCapacity = readInt("Enter new RAM capacity (MB): ");
        try {
            if (computer.upgradeRam(new RAM(newCapacity))) {
                System.out.println("RAM upgraded to " + newCapacity
                        + " MB. The new module is empty.");
            } else {
                System.out.println("Upgrade failed: the new capacity must be larger than the current "
                        + computer.getRam().getTotalCapacityMB() + " MB.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Upgrade failed: " + e.getMessage());
        }
    }

    private static void replaceCpu(Computer computer) {
        if (!checkPoweredOff(computer)) {
            return;
        }
        String model = readText("Enter new CPU model: ");
        int cores = readInt("Enter number of cores: ");
        double speed = readDouble("Enter clock speed (GHz): ");
        try {
            CPU newCpu = new CPU(model, cores, speed);
            if (computer.replaceCpu(newCpu)) {
                System.out.println("CPU replaced with " + newCpu.getModel() + ".");
            } else {
                System.out.println("Replacement failed.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Replacement failed: " + e.getMessage());
        }
    }

    // ---------- Peripheral devices ----------
    private static void connectDevice(Computer computer) {
        System.out.println("1. Printer");
        System.out.println("2. Keyboard");
        int type = readInt("Select device type: ");
        if (type != 1 && type != 2) {
            System.out.println("Invalid device type.");
            return;
        }
        String name = readText("Enter device name: ");
        try {
            Connectable device;                       // interface reference
            if (type == 1) {
                device = new Printer(name, 20);       // holds a Printer object
            } else {
                device = new Keyboard(name, "QWERTY"); // holds a Keyboard object
            }
            if (computer.connectDevice(device)) {
                System.out.println("Device connected successfully.");
            } else {
                System.out.println("Connection failed: a device with this name "
                        + "is already connected.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }

    private static void disconnectDevice(Computer computer) {
        if (computer.getConnectedDeviceCount() == 0) {
            System.out.println("No devices are connected.");
            return;
        }
        computer.displayConnectedDevices();
        int number = readInt("Enter the device number to disconnect: ");
        if (computer.disconnectDevice(number)) {
            System.out.println("Device disconnected successfully.");
        } else {
            System.out.println("Disconnect failed: invalid device number.");
        }
    }

    // ---------- Polymorphism demonstration ----------
    private static void demonstratePolymorphism() {
        System.out.println("=== Storage polymorphism demo ===");
        Storage[] drives = {new HDD("Demo HDD", 500), new SSD("Demo SSD", 500)};
        for (Storage drive : drives) {
            System.out.println("Reference type: Storage | Actual object: " + drive.getStorageType());
            drive.write(10);   // same call, different behavior
            drive.read(10);
        }

        System.out.println();
        System.out.println("=== Connectable polymorphism demo ===");
        Connectable[] devices = {
            new Printer("Demo Printer", 20),
            new Keyboard("Demo Keyboard", "QWERTY")
        };
        for (Connectable device : devices) {
            device.connect();  // same call, different behavior
            System.out.println(device.getDeviceInfo());
            device.disconnect();
        }
    }

    // ---------- Input helpers ----------
    // Keeps asking until the user enters a valid whole number.
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
