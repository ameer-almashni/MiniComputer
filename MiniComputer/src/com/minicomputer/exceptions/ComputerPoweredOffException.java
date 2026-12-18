package com.minicomputer.exceptions;

/** Raised when an operation needs the computer to be ON but it is OFF. */
public class ComputerPoweredOffException extends ComputerException {
    private static final long serialVersionUID = 1L;
    public ComputerPoweredOffException(String message) { super(message); }
}
