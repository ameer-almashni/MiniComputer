package com.minicomputer;

public class Keyboard implements Connectable {

    private String deviceName;
    private String layout;
    private boolean connected;

    public Keyboard(String deviceName, String layout) {
        if (deviceName == null || deviceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Keyboard name cannot be empty.");
        }
        if (layout == null || layout.trim().isEmpty()) {
            throw new IllegalArgumentException("Keyboard layout cannot be empty.");
        }
        this.deviceName = deviceName.trim();
        this.layout = layout.trim();
        this.connected = false;
    }

    @Override
    public boolean connect() {
        if (connected) {
            return false;
        }
        connected = true;
        System.out.println("[Keyboard] " + deviceName + " connected via USB. Layout: "
                + layout + ". Ready for typing.");
        return true;
    }

    @Override
    public boolean disconnect() {
        if (!connected) {
            return false;
        }
        connected = false;
        System.out.println("[Keyboard] " + deviceName + " disconnected. Input stopped.");
        return true;
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public String getDeviceName() {
        return deviceName;
    }

    @Override
    public String getDeviceInfo() {
        return "Keyboard | " + deviceName + " | Layout: " + layout;
    }

    public String getLayout() {
        return layout;
    }
}
