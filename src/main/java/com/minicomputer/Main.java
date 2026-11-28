/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.minicomputer;


import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Computer computer;
        try {
            computer = new Computer(
                    "MiniPC-X1",
                    new CPU("Intel Core i5", 4, 3.2),
                    new RAM(8192),
                    new Storage("Samsung SSD", 512));
        } catch (IllegalArgumentException e) {
            System.out.println("Failed to create computer: " + e.getMessage());
            return;
        }
        System.out.println("Computer created successfully: " + computer.getName());

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            handleChoice(choice, computer);
        } while (choice != 0);
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("========== MiniComputer Menu ==========");
        System.out.println("1.  Display computer specifications");
        System.out.println("2.  Power ON the computer");
        System.out.println("3.  Power OFF the computer");
        System.out.println("4.  Display CPU information");
        System.out.println("5.  Display RAM information");
        System.out.println("6.  Allocate RAM");
        System.out.println("7.  Release RAM");
        System.out.println("8.  Display storage information");
        System.out.println("9.  Store data");
        System.out.println("10. Remove data");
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
                computer.getCpu().displaySpecifications();
                break;
            case 5:
                computer.getRam().displayMemoryInfo();
                break;
            case 6:
                int allocateAmount = readInt("Enter amount of RAM to allocate (MB): ");
                if (computer.getRam().allocate(allocateAmount)) {
                    System.out.println(allocateAmount + " MB allocated successfully.");
                } else {
                    System.out.println("Allocation failed: the amount must be positive "
                            + "and not more than the available memory.");
                }
                break;
            case 7:
                int releaseAmount = readInt("Enter amount of RAM to release (MB): ");
                if (computer.getRam().release(releaseAmount)) {
                    System.out.println(releaseAmount + " MB released successfully.");
                } else {
                    System.out.println("Release failed: the amount must be positive "
                            + "and not more than the used memory.");
                }
                break;
            case 8:
                computer.getStorage().displaySpecifications();
                break;
            case 9:
                int storeSize = readInt("Enter data size to store (GB): ");
                if (computer.getStorage().storeData(storeSize)) {
                    System.out.println(storeSize + " GB stored successfully.");
                } else {
                    System.out.println("Store failed: the size must be positive "
                            + "and not more than the available space.");
                }
                break;
            case 10:
                int removeSize = readInt("Enter data size to remove (GB): ");
                if (computer.getStorage().removeData(removeSize)) {
                    System.out.println(removeSize + " GB removed successfully.");
                } else {
                    System.out.println("Remove failed: the size must be positive "
                            + "and not more than the stored data.");
                }
                break;
            case 0:
                System.out.println("Exiting MiniComputer. Goodbye!");
                break;
            default:
                System.out.println("Invalid menu choice. Please select a number from 0 to 10.");
        }
    }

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
}