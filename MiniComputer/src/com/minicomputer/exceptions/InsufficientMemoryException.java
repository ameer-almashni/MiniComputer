package com.minicomputer.exceptions;

/** Raised when there is not enough free RAM for a request. */
public class InsufficientMemoryException extends ComputerException {
    private static final long serialVersionUID = 1L;
    public InsufficientMemoryException(String message) { super(message); }
}
