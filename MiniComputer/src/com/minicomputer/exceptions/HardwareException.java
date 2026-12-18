package com.minicomputer.exceptions;

/** Raised for invalid hardware operations (upgrade while ON, duplicate device, ...). */
public class HardwareException extends ComputerException {
    private static final long serialVersionUID = 1L;
    public HardwareException(String message) { super(message); }
}
