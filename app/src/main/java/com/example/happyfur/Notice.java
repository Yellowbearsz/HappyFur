package com.example.happyfur;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Notice extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    private List<NotificationModel> notificationList;
    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notice);

        recyclerView = findViewById(R.id.rvNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        notificationList = new ArrayList<>();
        adapter = new NotificationAdapter(notificationList);
        recyclerView.setAdapter(adapter);

        // ปุ่มย้อนกลับ
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        dbRef = FirebaseDatabase.getInstance("https://happyfur-86723-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("Notification");

        loadNotifications();
    }

    private void loadNotifications() {
        // ดึงข้อมูล 4 อันล่าสุด และเรียงตาม Key (ซึ่งคือเวลาที่บันทึก)
        dbRef.limitToLast(4).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                notificationList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    // ป้องกันการดึงคีย์ "latest" ตัวเก่ามาปน (ให้ดึงเฉพาะรายการที่เป็นประวัติจริงๆ)
                    if (!data.getKey().equals("latest")) {
                        NotificationModel model = data.getValue(NotificationModel.class);
                        if (model != null) {
                            notificationList.add(model);
                        }
                    }
                }
                // กลับด้านลิสต์เพื่อให้รายการใหม่ที่สุดอยู่บนสุด
                Collections.reverse(notificationList);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Notice.this, "ล้มเหลว: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
