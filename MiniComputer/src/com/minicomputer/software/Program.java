package com.minicomputer.software;

import com.minicomputer.exceptions.InvalidInstructionException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A program: a name, the amount of RAM it needs (in words) and a list of instructions. */
public class Program {
    private final String name;
    private final int requiredMemory;
    private final List<Instruction> instructions = new ArrayList<>();

    public Program(String name, int requiredMemory) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Program name must not be empty");
        if (requiredMemory <= 0) throw new IllegalArgumentException("Required memory must be positive");
        this.name = name.trim();
        this.requiredMemory = requiredMemory;
    }

    public Program addInstruction(Instruction instruction) {
        if (instruction == null) throw new IllegalArgumentException("Instruction must not be null");
        instructions.add(instruction);
        return this;
    }

    public Program addInstruction(String text) throws InvalidInstructionException {
        return addInstruction(Instruction.parse(text));
    }

    public String getName() { return name; }
    public int getRequiredMemory() { return requiredMemory; }
    public int getInstructionCount() { return instructions.size(); }
    public List<Instruction> getInstructions() { return Collections.unmodifiableList(instructions); }

    /**
     * Builds a program from text lines. Format:
     * <pre>
     * NAME Calculator
     * MEMORY 128
     * LOAD 10 ...   (blank lines and lines starting with # are ignored)
     * </pre>
     */
    public static Program fromLines(List<String> lines) throws InvalidInstructionException {
        String name = null;
        Integer memory = null;
        List<String> code = new ArrayList<>();
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String upper = line.toUpperCase();
            if (upper.startsWith("NAME ")) name = line.substring(5).trim();
            else if (upper.startsWith("MEMORY ")) {
                try {
                    memory = Integer.parseInt(line.substring(7).trim());
                } catch (NumberFormatException e) {
                    throw new InvalidInstructionException("Invalid MEMORY value in '" + line + "'");
                }
            } else code.add(line);
        }
        if (name == null || memory == null)
            throw new InvalidInstructionException("Program file must define NAME and MEMORY");
        Program p = new Program(name, memory);
        for (String c : code) p.addInstruction(c);
        return p;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Program '" + name + "' (memory=" + requiredMemory
                + " words, " + instructions.size() + " instructions)");
        for (int i = 0; i < instructions.size(); i++) sb.append("\n  ").append(i).append(": ").append(instructions.get(i));
        return sb.toString();
    }
}
