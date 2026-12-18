package com.minicomputer.hardware;

public class Keyboard extends PeripheralDevice {
    private final String layout;

    public Keyboard(String name, String layout) {
        super(name);
        this.layout = (layout == null || layout.isBlank()) ? "US" : layout.trim();
    }

    @Override public String getDeviceType() { return "Keyboard"; }
    @Override public String operate() { return getDeviceName() + " is waiting for key presses (layout " + layout + ")"; }
}
