package com.minicomputer.hardware;

import com.minicomputer.exceptions.HardwareException;

/** Capability of a device that can be plugged into / removed from a computer. */
public interface Connectable {
    String getDeviceName();
    String getDeviceType();
    boolean isConnected();
    void connect() throws HardwareException;
    void disconnect() throws HardwareException;
    /** What the device does when used - each device answers differently (polymorphism). */
    String operate();
}
