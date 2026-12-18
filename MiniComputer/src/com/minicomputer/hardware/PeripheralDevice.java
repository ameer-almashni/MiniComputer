package com.minicomputer.hardware;

import com.minicomputer.exceptions.HardwareException;

/** Common state and behaviour for all peripherals; subclasses add their own operate(). */
public abstract class PeripheralDevice implements Connectable {
    private final String name;
    private boolean connected;

    protected PeripheralDevice(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Device name must not be empty");
        this.name = name.trim();
    }

    @Override public String getDeviceName() { return name; }
    @Override public boolean isConnected() { return connected; }

    @Override
    public void connect() throws HardwareException {
        if (connected) throw new HardwareException(name + " is already connected");
        connected = true;
    }

    @Override
    public void disconnect() throws HardwareException {
        if (!connected) throw new HardwareException(name + " is not connected");
        connected = false;
    }

    @Override
    public String toString() { return getDeviceType() + " '" + name + "'" + (connected ? " [connected]" : " [disconnected]"); }
}
