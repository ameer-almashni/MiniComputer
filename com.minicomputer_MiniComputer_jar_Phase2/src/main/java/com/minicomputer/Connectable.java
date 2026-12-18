package com.minicomputer;

public interface Connectable {

    // Returns false if the device is already connected.
    boolean connect();

    // Returns false if the device is not connected.
    boolean disconnect();

    boolean isConnected();

    String getDeviceName();

    String getDeviceInfo();
}
