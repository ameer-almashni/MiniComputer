
package com.minicomputer;


public class CPU {

    private String model;
    private int cores;
    private double clockSpeedGHz;
    private int accumulator;
    private int programCounter;

    public CPU(String model, int cores, double clockSpeedGHz) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("CPU model cannot be empty.");
        }
        if (cores <= 0) {
            throw new IllegalArgumentException("Number of cores must be greater than zero.");
        }
        if (clockSpeedGHz <= 0) {
            throw new IllegalArgumentException("Clock speed must be greater than zero.");
        }
        this.model = model.trim();
        this.cores = cores;
        this.clockSpeedGHz = clockSpeedGHz;
        this.accumulator = 0;
        this.programCounter = 0;
    }

    public String getModel() {
        return model;
    }

    public int getCores() {
        return cores;
    }

    public double getClockSpeedGHz() {
        return clockSpeedGHz;
    }

    public int getAccumulator() {
        return accumulator;
    }

    public void setAccumulator(int value) {
        this.accumulator = value;
    }

    public int getProgramCounter() {
        return programCounter;
    }

    // The program counter can never be negative.
    public boolean setProgramCounter(int value) {
        if (value < 0) {
            return false;
        }
        this.programCounter = value;
        return true;
    }

    public void resetRegisters() {
        accumulator = 0;
        programCounter = 0;
    }

    public void displaySpecifications() {
        System.out.println("=== CPU Specifications ===");
        System.out.println("Model           : " + model);
        System.out.println("Cores           : " + cores);
        System.out.printf("Clock Speed     : %.1f GHz%n", clockSpeedGHz);
        System.out.println("Accumulator     : " + accumulator);
        System.out.println("Program Counter : " + programCounter);
    }
}