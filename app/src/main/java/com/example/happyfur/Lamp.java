package com.example.happyfur;

import com.google.firebase.database.DatabaseReference;

public class Lamp extends CageDevice {
    public Lamp() {
        super("ไฟส่องสว่าง", "lightOn");
    }

    @Override
    public void syncWithFirebase(DatabaseReference dbRef, boolean newState) {
        // Polymorphism: ไฟสามารถมีลอจิกการอัปเดตต่างจากพัดลมได้ (ถ้าในอนาคตต้องการขยาย)
        this.state = newState;
        dbRef.child(getDbKey()).setValue(newState ? 1 : 0);
    }
}
