package com.example.happyfur;

import com.google.firebase.database.DatabaseReference;

public class Fan extends CageDevice {
    public Fan() {
        super("พัดลมระบายอากาศ", "fanOn");
    }

    @Override
    public void syncWithFirebase(DatabaseReference dbRef, boolean newState) {
        // Polymorphism: พัดลมจะส่งค่าเป็น 1/0 ไปที่ฐานข้อมูล
        this.state = newState;
        dbRef.child(getDbKey()).setValue(newState ? 1 : 0);
    }
}
