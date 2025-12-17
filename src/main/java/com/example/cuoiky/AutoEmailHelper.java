package com.example.cuoiky;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class AutoEmailHelper {
    public static void sendEventEmailAuto(Context context, Event event) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        
        String subject = "Nhắc nhở sự kiện: " + event.getTitle();
        
        StringBuilder body = new StringBuilder();
        body.append("Xin chào,\n\n");
        body.append("Đây là thông tin về sự kiện của bạn:\n\n");
        body.append("Tiêu đề: ").append(event.getTitle()).append("\n");
        
        if (event.getDescription() != null && !event.getDescription().isEmpty()) {
            body.append("Mô tả: ").append(event.getDescription()).append("\n");
        }
        
        body.append("Thời gian: ").append(dateFormat.format(event.getDateTime())).append("\n");
        
        if (event.getLocation() != null && !event.getLocation().isEmpty()) {
            body.append("Địa điểm: ").append(event.getLocation()).append("\n");
        }
        
        body.append("\nTrân trọng,\n");
        body.append("Ứng dụng Quản lý sự kiện");
        
        // Lấy email của người dùng từ AuthHelper
        String userEmail = AuthHelper.getUserEmail(context);
        
        if (userEmail == null || userEmail.isEmpty()) {
            Toast.makeText(context, "Không tìm thấy email. Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Sử dụng mailto: URI để tự động điền và gửi
        String mailto = "mailto:" + Uri.encode(userEmail) +
                "?subject=" + Uri.encode(subject) +
                "&body=" + Uri.encode(body.toString());
        
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse(mailto));
        
        // Ưu tiên Gmail
        emailIntent.setPackage("com.google.android.gm");
        
        try {
            context.startActivity(emailIntent);
            Toast.makeText(context, "Đã mở Gmail với email đã điền sẵn", Toast.LENGTH_SHORT).show();
        } catch (android.content.ActivityNotFoundException ex) {
            // Nếu Gmail không có, thử mở ứng dụng email mặc định
            emailIntent.setPackage(null);
            try {
                context.startActivity(emailIntent);
                Toast.makeText(context, "Đã mở ứng dụng email với email đã điền sẵn", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(context, "Không tìm thấy ứng dụng email. Vui lòng cài đặt Gmail", Toast.LENGTH_LONG).show();
            }
        }
    }
    
    // Phương thức gửi email tự động trong nền
    public static void sendEventEmailBackground(Context context, Event event) {
        // Sử dụng cùng phương thức với sendEventEmailAuto
        sendEventEmailAuto(context, event);
    }
}

