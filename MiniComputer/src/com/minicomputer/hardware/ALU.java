package com.minicomputer.hardware;

import com.minicomputer.exceptions.DivisionByZeroException;

/** Arithmetic Logic Unit: performs the arithmetic on behalf of the CPU (CPU "has-a" ALU). */
public class ALU {
    public double add(double a, double b) { return a + b; }
    public double subtract(double a, double b) { return a - b; }
    public double multiply(double a, double b) { return a * b; }

    public double divide(double a, double b) throws DivisionByZeroException {
        if (b == 0) throw new DivisionByZeroException("Division by zero");
        return a / b;
    }
}
