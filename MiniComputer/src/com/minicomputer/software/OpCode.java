package com.minicomputer.software;

import com.minicomputer.exceptions.InvalidInstructionException;

/** The instruction set supported by the simulated CPU. */
public enum OpCode {
    LOAD(true, "Load a value into ACC"),
    ADD(true, "ACC = ACC + value"),
    SUB(true, "ACC = ACC - value"),
    MUL(true, "ACC = ACC * value (extension)"),
    DIV(true, "ACC = ACC / value"),
    STORE(true, "Store ACC at a RAM address"),
    LOADM(true, "Load ACC from a RAM address (extension)"),
    PRINT(false, "Display ACC"),
    HALT(false, "Stop execution");

    private final boolean needsOperand;
    private final String description;

    OpCode(boolean needsOperand, String description) {
        this.needsOperand = needsOperand;
        this.description = description;
    }

    public boolean needsOperand() { return needsOperand; }
    public String getDescription() { return description; }

    public static OpCode fromString(String text) throws InvalidInstructionException {
        try {
            return valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidInstructionException("Unsupported instruction: '" + text + "'");
        }
    }
}
