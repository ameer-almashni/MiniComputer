
package com.minicomputer;


public class RAM {

    private int totalCapacityMB;
    private int usedMemoryMB;

    public RAM(int totalCapacityMB) {
        if (totalCapacityMB <= 0) {
            throw new IllegalArgumentException("RAM capacity must be greater than zero.");
        }
        this.totalCapacityMB = totalCapacityMB;
        this.usedMemoryMB = 0;
    }

    public int getTotalCapacityMB() {
        return totalCapacityMB;
    }

    public int getUsedMemoryMB() {
        return usedMemoryMB;
    }

    public int getAvailableMemoryMB() {
        return totalCapacityMB - usedMemoryMB;
    }

    // Returns false if the amount is invalid or larger than the available memory.
    public boolean allocate(int amountMB) {
        if (amountMB <= 0 || amountMB > getAvailableMemoryMB()) {
            return false;
        }
        usedMemoryMB += amountMB;
        return true;
    }

    // Returns false if the amount is invalid or larger than the used memory.
    public boolean release(int amountMB) {
        if (amountMB <= 0 || amountMB > usedMemoryMB) {
            return false;
        }
        usedMemoryMB -= amountMB;
        return true;
    }

    public void displayMemoryInfo() {
        System.out.println("=== RAM Information ===");
        System.out.println("Total Capacity   : " + totalCapacityMB + " MB");
        System.out.println("Used Memory      : " + usedMemoryMB + " MB");
        System.out.println("Available Memory : " + getAvailableMemoryMB() + " MB");
    }
}