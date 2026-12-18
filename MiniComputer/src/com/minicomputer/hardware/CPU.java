package com.minicomputer.hardware;

import com.minicomputer.exceptions.*;
import com.minicomputer.software.Instruction;

import java.io.PrintStream;

/**
 * Central processing unit. The CPU alone controls execution through the
 * Fetch-Decode-Execute cycle; Instruction objects only describe operations.
 */
public class CPU {
    private final String model;
    private final int cores;
    private final double clockSpeedGHz;
    private final ALU alu = new ALU();      // composition: CPU has-a ALU
    private double accumulator;             // ACC register
    private int programCounter;             // PC register

    public CPU(String model, int cores, double clockSpeedGHz) {
        if (model == null || model.isBlank()) throw new IllegalArgumentException("CPU model must not be empty");
        if (cores <= 0) throw new IllegalArgumentException("Number of cores must be positive");
        if (clockSpeedGHz <= 0) throw new IllegalArgumentException("Clock speed must be positive");
        this.model = model.trim();
        this.cores = cores;
        this.clockSpeedGHz = clockSpeedGHz;
    }

    public String getModel() { return model; }
    public int getCores() { return cores; }
    public double getClockSpeedGHz() { return clockSpeedGHz; }
    public double getAccumulator() { return accumulator; }
    public int getProgramCounter() { return programCounter; }

    public void reset() {
        accumulator = 0;
        programCounter = 0;
    }

    /**
     * Runs the program stored in RAM.
     * @param base       absolute RAM address of the program's block
     * @param codeLength number of instructions (stored at logical addresses 0..codeLength-1)
     * @param regionSize size of the program's block; data addresses are logical (relative to base)
     *                   and must lie in [codeLength, regionSize)
     */
    public void execute(RAM ram, int base, int codeLength, int regionSize, PrintStream out) throws ComputerException {
        reset();
        boolean halted = false;
        while (!halted) {
            Instruction instruction = fetch(ram, base, codeLength);
            halted = decodeAndExecute(instruction, ram, base, codeLength, regionSize, out);
            programCounter++;
        }
    }

    private Instruction fetch(RAM ram, int base, int codeLength) throws ComputerException {
        if (programCounter >= codeLength)
            throw new InvalidInstructionException("PC=" + programCounter + ": program ended without a HALT instruction");
        Object cell = ram.read(base + programCounter);
        if (!(cell instanceof Instruction))
            throw new InvalidInstructionException("PC=" + programCounter + ": memory cell does not contain an instruction");
        return (Instruction) cell;
    }

    /** Decodes and executes one instruction. Returns true when HALT was executed. */
    private boolean decodeAndExecute(Instruction ins, RAM ram, int base, int codeLength, int regionSize, PrintStream out)
            throws ComputerException {
        double v = ins.getOperand();
        switch (ins.getOpCode()) {
            case LOAD:  accumulator = v; break;
            case ADD:   accumulator = alu.add(accumulator, v); break;
            case SUB:   accumulator = alu.subtract(accumulator, v); break;
            case MUL:   accumulator = alu.multiply(accumulator, v); break;
            case DIV:
                try {
                    accumulator = alu.divide(accumulator, v);
                } catch (DivisionByZeroException e) {   // add context and propagate
                    throw new DivisionByZeroException(e.getMessage() + " at PC=" + programCounter + " (" + ins + ")");
                }
                break;
            case STORE: ram.write(base + toLogicalAddress(v, codeLength, regionSize), accumulator); break;
            case LOADM: {
                Object cell = ram.read(base + toLogicalAddress(v, codeLength, regionSize));
                if (!(cell instanceof Double))
                    throw new InvalidMemoryAddressException("Address " + (int) v + " holds no value (nothing was stored there)");
                accumulator = (Double) cell;
                break;
            }
            case PRINT: out.println("Output: " + format(accumulator)); break;
            case HALT:  return true;
            default:    throw new InvalidInstructionException("Unsupported opcode " + ins.getOpCode());
        }
        return false;
    }

    private int toLogicalAddress(double operand, int codeLength, int regionSize) throws InvalidMemoryAddressException {
        if (operand != Math.rint(operand))
            throw new InvalidMemoryAddressException("Address must be an integer but was " + operand);
        int a = (int) operand;
        if (a < codeLength || a >= regionSize)
            throw new InvalidMemoryAddressException("Address " + a + " is outside the program's data area ["
                    + codeLength + ", " + regionSize + ")");
        return a;
    }

    private static String format(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }

    public String describe() {
        return "CPU: " + model + ", cores=" + cores + ", clock=" + clockSpeedGHz + " GHz";
    }

    public String registers() {
        return "ACC=" + format(accumulator) + ", PC=" + programCounter;
    }

    @Override
    public String toString() { return describe(); }
}
