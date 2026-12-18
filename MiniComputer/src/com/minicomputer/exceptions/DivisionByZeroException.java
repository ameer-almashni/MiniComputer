package com.minicomputer.exceptions;

/** Raised by the ALU when a program divides by zero. */
public class DivisionByZeroException extends ComputerException {
    private static final long serialVersionUID = 1L;
    public DivisionByZeroException(String message) { super(message); }
}
