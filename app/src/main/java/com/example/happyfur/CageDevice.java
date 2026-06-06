package com.example.happyfur;

import com.google.firebase.database.DatabaseReference;

// Abstraction: คลาสนามธรรมที่กำหนดโครงสร้างพื้นฐานของอุปกรณ์
public abstract class CageDevice {
    private String deviceName;
    private String dbKey;
    protected boolean state;

    public CageDevice(String deviceName, String dbKey) {
        this.deviceName = deviceName;
        this.dbKey = dbKey;
    }

    // Abstract method: บังคับให้ลูกๆ ต้องกำหนดวิธีควบคุมของตัวเอง
    public abstract void syncWithFirebase(DatabaseReference dbRef, boolean newState);

    // Getter & Setter (Encapsulation)
    public String getDeviceName() { return deviceName; }
    public String getDbKey() { return dbKey; }
    public boolean getState() { return state; }
    public void setState(boolean state) { this.state = state; }
}
