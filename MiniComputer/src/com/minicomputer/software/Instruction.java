package com.minicomputer.software;

import com.minicomputer.exceptions.InvalidInstructionException;

/**
 * Immutable description of one CPU instruction (opcode + optional operand).
 * An instruction never executes itself - the CPU is in charge of execution.
 */
public final class Instruction {
    private final OpCode opCode;
    private final Double operand; // null when the opcode takes no operand

    public Instruction(OpCode opCode, Double operand) throws InvalidInstructionException {
        if (opCode == null) throw new InvalidInstructionException("Missing opcode");
        if (opCode.needsOperand() && operand == null)
            throw new InvalidInstructionException(opCode + " requires an operand");
        if (!opCode.needsOperand() && operand != null)
            throw new InvalidInstructionException(opCode + " does not take an operand");
        this.opCode = opCode;
        this.operand = operand;
    }

    public Instruction(OpCode opCode) throws InvalidInstructionException { this(opCode, null); }

    /** Parses text such as "LOAD 10" or "PRINT". */
    public static Instruction parse(String line) throws InvalidInstructionException {
        if (line == null || line.isBlank()) throw new InvalidInstructionException("Empty instruction");
        String[] parts = line.trim().split("\\s+");
        if (parts.length > 2) throw new InvalidInstructionException("Too many tokens in '" + line + "'");
        OpCode op = OpCode.fromString(parts[0]);
        Double value = null;
        if (parts.length == 2) {
            try {
                value = Double.parseDouble(parts[1]);
            } catch (NumberFormatException e) {
                throw new InvalidInstructionException("Invalid operand '" + parts[1] + "' in '" + line + "'");
            }
        }
        return new Instruction(op, value);
    }

    public OpCode getOpCode() { return opCode; }
    public boolean hasOperand() { return operand != null; }
    public double getOperand() { return operand == null ? 0 : operand; }

    @Override
    public String toString() {
        if (operand == null) return opCode.name();
        double v = operand;
        return opCode + " " + (v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v));
    }
}
