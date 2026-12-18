package com.minicomputer.exceptions;

/** Raised when the CPU or parser meets an unsupported / malformed instruction. */
public class InvalidInstructionException extends ComputerException {
    private static final long serialVersionUID = 1L;
    public InvalidInstructionException(String message) { super(message); }
}
