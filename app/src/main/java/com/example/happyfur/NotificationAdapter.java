package com.example.happyfur;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private List<NotificationModel> list;

    public NotificationAdapter(List<NotificationModel> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationModel model = list.get(position);
        
        // ลบอิโมจิออกก่อนแสดงผลเพื่อป้องกันรูปสี่เหลี่ยม และตั้งค่าสีตามข้อความ
        String cleanLevel = model.getLevel().replace("🔴 ", "").replace("🟠 ", "").replace("🟢 ", "").replace("🔵 ", "").replace("🟡 ", "");
        holder.tvLevel.setText(cleanLevel);
        
        holder.tvTitle.setText(model.getTitle());
        holder.tvMessage.setText(model.getMessage());
        holder.tvDetail.setText(model.getDetail());
        holder.tvTime.setText(model.getTime());

        // ตั้งสีตัวอักษรตามประเภทการแจ้งเตือน
        if (model.getLevel().contains("🔴")) {
            holder.tvLevel.setTextColor(Color.parseColor("#FF3B30")); // แดง
        } else if (model.getLevel().contains("🟠")) {
            holder.tvLevel.setTextColor(Color.parseColor("#FF9500")); // ส้ม
        } else if (model.getLevel().contains("🟡")) {
            holder.tvLevel.setTextColor(Color.parseColor("#FFD700")); // เหลือง
        } else if (model.getLevel().contains("🔵")) {
            holder.tvLevel.setTextColor(Color.parseColor("#007AFF")); // ฟ้า
        } else {
            holder.tvLevel.setTextColor(Color.parseColor("#34C759")); // เขียว
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvLevel, tvTitle, tvMessage, tvDetail, tvTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLevel = itemView.findViewById(R.id.notiLevel);
            tvTitle = itemView.findViewById(R.id.notiTitle);
            tvMessage = itemView.findViewById(R.id.notiMessage);
            tvDetail = itemView.findViewById(R.id.notiDetail);
            tvTime = itemView.findViewById(R.id.notiTime);
        }
    }
}
