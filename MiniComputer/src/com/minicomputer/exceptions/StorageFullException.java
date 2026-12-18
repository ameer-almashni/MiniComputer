package com.minicomputer.exceptions;

/** Raised when a storage device has no room for the requested data. */
public class StorageFullException extends ComputerException {
    private static final long serialVersionUID = 1L;
    public StorageFullException(String message) { super(message); }
}
