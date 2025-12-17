package com.example.cuoiky;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class EmailHelper {
    public static void sendEventEmail(Context context, Event event) {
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
        
        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("message/rfc822");
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body.toString());
        
        // Tự động điền email người nhận là chính email của người dùng
        if (userEmail != null && !userEmail.isEmpty()) {
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{userEmail});
        }
        
        // Ưu tiên Gmail
        emailIntent.setPackage("com.google.android.gm");
        
        try {
            context.startActivity(Intent.createChooser(emailIntent, "Gửi email đến chính mình:"));
        } catch (android.content.ActivityNotFoundException ex) {
            // Nếu Gmail không có, mở ứng dụng email mặc định
            emailIntent.setPackage(null);
            context.startActivity(Intent.createChooser(emailIntent, "Gửi email đến chính mình:"));
        }
    }
    
    public static void sendAllEventsEmail(Context context, java.util.List<Event> events) {
        if (events == null || events.isEmpty()) {
            return;
        }
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        
        String subject = "Danh sách tất cả sự kiện của tôi";
        
        StringBuilder body = new StringBuilder();
        body.append("Xin chào,\n\n");
        body.append("Đây là danh sách tất cả sự kiện của bạn:\n\n");
        body.append("Tổng số sự kiện: ").append(events.size()).append("\n\n");
        body.append("═══════════════════════════════════════\n\n");
        
        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);
            body.append("Sự kiện ").append(i + 1).append(":\n");
            body.append("Tiêu đề: ").append(event.getTitle()).append("\n");
            
            if (event.getDescription() != null && !event.getDescription().isEmpty()) {
                body.append("Mô tả: ").append(event.getDescription()).append("\n");
            }
            
            body.append("Thời gian: ").append(dateFormat.format(event.getDateTime())).append("\n");
            
            if (event.getLocation() != null && !event.getLocation().isEmpty()) {
                body.append("Địa điểm: ").append(event.getLocation()).append("\n");
            }
            
            if (event.isReminderSet()) {
                body.append("Nhắc nhở: Đã bật\n");
            }
            
            body.append("\n───────────────────────────────────\n\n");
        }
        
        body.append("Trân trọng,\n");
        body.append("Ứng dụng Quản lý sự kiện");
        
        // Lấy email của người dùng từ AuthHelper
        String userEmail = AuthHelper.getUserEmail(context);
        
        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("message/rfc822");
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body.toString());
        
        // Tự động điền email người nhận là chính email của người dùng
        if (userEmail != null && !userEmail.isEmpty()) {
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{userEmail});
        }
        
        // Ưu tiên Gmail
        emailIntent.setPackage("com.google.android.gm");
        
        try {
            context.startActivity(Intent.createChooser(emailIntent, "Gửi email đến chính mình:"));
        } catch (android.content.ActivityNotFoundException ex) {
            // Nếu Gmail không có, mở ứng dụng email mặc định
            emailIntent.setPackage(null);
            context.startActivity(Intent.createChooser(emailIntent, "Gửi email đến chính mình:"));
        }
    }
}

