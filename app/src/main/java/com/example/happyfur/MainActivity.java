package com.example.happyfur;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "happyfur_noti";
    private static final int NOTI_PERMISSION_CODE = 101;

    private Button btnNotice;
    private TextView txtStatus, txtTemp, txtHumidity, txtTime, txtBadge;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch swLamp, swFan;

    private DatabaseReference dbRef;
    private CageDevice lampDevice;
    private CageDevice fanDevice;
    private String lastNotiType = "";
    private boolean isNotiSeen = false;
    private double lastTemp = -999, lastHum = -999; // เก็บค่าล่าสุดเพื่อเปรียบเทียบ

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        applyWindowInsets();
        initObjects(); 
        initUI();
        createNotificationChannel();
        checkNotificationPermission();

        FirebaseDatabase database = FirebaseDatabase.getInstance("https://happyfur-86723-default-rtdb.asia-southeast1.firebasedatabase.app");
        dbRef = database.getReference();

        setupFirebaseListeners();
        setupSwitchListeners();

        btnNotice.setOnClickListener(v -> {
            isNotiSeen = true;
            txtBadge.setVisibility(android.view.View.GONE);
            startActivity(new Intent(MainActivity.this, Notice.class));
        });
    }

    private void initObjects() {
        lampDevice = new Lamp();
        fanDevice = new Fan();
    }

    private void initUI() {
        btnNotice = findViewById(R.id.Notice);
        txtStatus = findViewById(R.id.txtStatusValue);
        txtTemp = findViewById(R.id.txtTempValue);
        txtHumidity = findViewById(R.id.txtHumValue);
        txtTime = findViewById(R.id.txtUpdateTime);
        txtBadge = findViewById(R.id.txtBadge);
        swLamp = findViewById(R.id.switchLamp);
        swFan = findViewById(R.id.switchFan);
    }

    private void applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupFirebaseListeners() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;
                processSensorData(snapshot);
                processDeviceState(snapshot);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "เชื่อมต่อล้มเหลว", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void processSensorData(DataSnapshot snapshot) {
        try {
            double temp = 0, hum = 0;
            boolean hasTemp = false, hasHum = false;

            if (snapshot.hasChild("temperature")) {
                temp = Double.parseDouble(String.valueOf(snapshot.child("temperature").getValue()));
                txtTemp.setText(temp + " °C");
                hasTemp = true;
            }
            if (snapshot.hasChild("humidity")) {
                hum = Double.parseDouble(String.valueOf(snapshot.child("humidity").getValue()));
                txtHumidity.setText(hum + " %");
                hasHum = true;
            }

            // ตรวจสอบว่าค่า Temperature หรือ Humidity เปลี่ยนแปลงจริงๆ หรือไม่
            if (hasTemp || hasHum) {
                if (temp != lastTemp || hum != lastHum) {
                    // อัปเดตเวลาล่าสุดบนหน้าจอหลักเฉพาะเมื่อค่าเปลี่ยน
                    String currentTime = new SimpleDateFormat("dd/MM HH:mm น.", Locale.getDefault()).format(new Date());
                    txtTime.setText(currentTime);
                    
                    lastTemp = temp;
                    lastHum = hum;
                    
                    updateStatusLogic(temp, hum);
                }
            }
        } catch (Exception e) {
            txtTime.setText("Data Error");
        }
    }

    private void processDeviceState(DataSnapshot snapshot) {
        if (snapshot.hasChild(lampDevice.getDbKey())) {
            syncSwitchWithDB(swLamp, lampDevice, snapshot.child(lampDevice.getDbKey()).getValue());
        }
        if (snapshot.hasChild(fanDevice.getDbKey())) {
            syncSwitchWithDB(swFan, fanDevice, snapshot.child(fanDevice.getDbKey()).getValue());
        }
    }

    private void syncSwitchWithDB(Switch sw, CageDevice device, Object val) {
        if (val == null) return;
        boolean isOn = String.valueOf(val).equals("1") || String.valueOf(val).equalsIgnoreCase("true");
        device.setState(isOn);
        sw.setOnCheckedChangeListener(null);
        sw.setChecked(isOn);
        sw.setOnCheckedChangeListener((v, isChecked) -> device.syncWithFirebase(dbRef, isChecked));
    }

    private void setupSwitchListeners() {
        swLamp.setOnCheckedChangeListener((v, isChecked) -> lampDevice.syncWithFirebase(dbRef, isChecked));
        swFan.setOnCheckedChangeListener((v, isChecked) -> fanDevice.syncWithFirebase(dbRef, isChecked));
    }

    @SuppressLint("SetTextI18n")
    private void updateStatusLogic(double temp, double hum) {
        String status, type, level, title, msg, detail;
        int color;
        boolean showAlert = false;

        if (temp >= 30 || hum >= 75) {
            status = "อันตราย"; color = 0xFFFF3B30; showAlert = true; type = "danger";
            if (!fanDevice.getState()) fanDevice.syncWithFirebase(dbRef, true);
            level = "🔴 สำคัญ"; title = "สภาวะอันตราย"; 
            msg = "อุณหภูมิหรือความชื้นสูงเกินไป"; 
            detail = "T: " + temp + ", H: " + hum;
        } else if (temp >= 28 || hum >= 71) {
            status = "สุ่มเสี่ยง"; color = 0xFFFF9500; showAlert = true; type = "warning";
            level = "🟠 สำคัญ"; title = "สภาวะสุ่มเสี่ยง"; 
            msg = "กรุณาตรวจสอบระบบระบายอากาศ"; 
            detail = "T: " + temp + ", H: " + hum;
        } else if (temp < 18) {
            status = "หนาวเกินไป"; color = 0xFF007AFF; showAlert = true; type = "cold";
            level = "🔵 หนาวเกินไป"; title = "อุณหภูมิต่ำ"; 
            msg = "กรุณาเพิ่มความอบอุ่น"; 
            detail = "T: " + temp + ", H: " + hum;
        } else if ((temp >= 25 && temp <= 27) || (hum >= 61 && hum <= 70)) {
            status = "เฝ้าระวัง"; color = 0xFFFFD700; showAlert = true; type = "monitoring";
            level = "🟡 เฝ้าระวัง"; title = "สภาวะเปลี่ยนแปลง"; 
            msg = "ระบบกำลังติดตามความเคลื่อนไหว"; 
            detail = "T: " + temp + ", H: " + hum;
        } else {
            status = "ปกติ"; color = 0xFF49B37D; showAlert = false; type = "normal";
            level = "🟢 ข้อมูล"; title = "ระบบทำงานปกติ"; 
            msg = "สภาพแวดล้อมเหมาะสม"; 
            detail = "T: " + temp + ", H: " + hum;
        }

        if (!lastNotiType.equals(type)) {
            isNotiSeen = false;
            pushNotiToFirebase(level, title, msg, detail);
            if (showAlert) sendSystemNotification("⚠️ " + title, msg);
            lastNotiType = type;
        }
        
        txtStatus.setText(status);
        txtStatus.setTextColor(color);
        txtBadge.setVisibility((showAlert && !isNotiSeen) ? android.view.View.VISIBLE : android.view.View.GONE);
    }

    private void pushNotiToFirebase(String level, String title, String msg, String detail) {
        String time = new SimpleDateFormat("dd/MM HH:mm น.", Locale.getDefault()).format(new Date());
        NotificationModel noti = new NotificationModel(level, title, msg, detail, time);
        DatabaseReference notiRef = dbRef.child("Notification");
        notiRef.push().setValue(noti);

        notiRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.getChildrenCount() > 4) {
                    long toDelete = snapshot.getChildrenCount() - 4;
                    int deletedCount = 0;
                    for (DataSnapshot child : snapshot.getChildren()) {
                        child.getRef().removeValue();
                        deletedCount++;
                        if (deletedCount >= toDelete) break;
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "HappyFur", NotificationManager.IMPORTANCE_HIGH);
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTI_PERMISSION_CODE);
            }
        }
    }

    private void sendSystemNotification(String title, String message) {
        Intent intent = new Intent(this, Notice.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder b = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher).setContentTitle(title).setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH).setContentIntent(pi).setAutoCancel(true);
        
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(this).notify(1, b.build());
        }
    }
}
