package com.minicomputer.exceptions;

/** Raised when a RAM address is out of range, unallocated, or not allowed. */
public class InvalidMemoryAddressException extends ComputerException {
    private static final long serialVersionUID = 1L;
    public InvalidMemoryAddressException(String message) { super(message); }
}
