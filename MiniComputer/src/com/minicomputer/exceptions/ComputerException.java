package com.minicomputer.exceptions;

/** Base class of every checked error raised by the simulator. */
public class ComputerException extends Exception {
    private static final long serialVersionUID = 1L;
    public ComputerException(String message) { super(message); }
    public ComputerException(String message, Throwable cause) { super(message, cause); }
}
