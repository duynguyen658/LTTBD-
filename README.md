# Ứng dụng Quản lý Sự kiện/Lịch

Ứng dụng Android quản lý sự kiện cá nhân với nhắc nhở thông báo và tích hợp Gmail.

## 📱 Tính năng

### ✨ Quản lý sự kiện
- ✅ Tạo, xem, sửa, xóa sự kiện
- ✅ Lưu trữ thông tin: Tiêu đề, Mô tả, Thời gian, Địa điểm
- ✅ Sắp xếp sự kiện theo thời gian
- ✅ Chế độ chọn nhiều để xóa/gửi email nhiều sự kiện cùng lúc

### 🔔 Nhắc nhở thông báo
- ✅ Đặt nhắc nhở 15 phút trước khi sự kiện diễn ra
- ✅ Thông báo với âm thanh và rung
- ✅ Tự động hủy thông báo khi xóa sự kiện

### 📧 Tích hợp Gmail
- ✅ Đăng nhập bằng Google Account
- ✅ Gửi thông tin sự kiện qua Gmail
- ✅ Tự động điền email người nhận là chính bạn
- ✅ Chế độ tự động gửi hoặc mở Gmail app

### 🔐 Xác thực
- ✅ Đăng nhập/Đăng ký với Google Sign-In
- ✅ Lưu trạng thái đăng nhập
- ✅ Đăng xuất

## 🛠️ Công nghệ sử dụng

- **Ngôn ngữ**: Java
- **Platform**: Android
- **Database**: SQLite
- **UI**: Material Design Components
- **Authentication**: Google Sign-In
- **Notifications**: AlarmManager, NotificationManager

## 📦 Cài đặt

### Yêu cầu
- Android Studio (Arctic Fox trở lên)
- Android SDK 24 (Android 7.0) trở lên
- JDK 11

### Các bước cài đặt

1. **Clone repository**
   ```bash
   git clone <repository-url>
   cd cuoiky
   ```

2. **Mở project trong Android Studio**
   - File → Open → Chọn thư mục `cuoiky`

3. **Sync Gradle**
   - Android Studio sẽ tự động sync dependencies
   - Hoặc: File → Sync Project with Gradle Files

4. **Cấu hình Google Sign-In** (Tùy chọn)
   - Tạo project trên [Google Cloud Console](https://console.cloud.google.com/)
   - Bật Google Sign-In API
   - Tạo OAuth 2.0 Client ID cho Android
   - Thêm SHA-1 fingerprint vào Google Cloud Console

5. **Build và chạy**
   - Kết nối thiết bị Android hoặc khởi động emulator
   - Nhấn Run (▶️) hoặc Shift + F10

## 📖 Hướng dẫn sử dụng

### Đăng nhập
1. Mở ứng dụng
2. Nhấn "Đăng nhập với Google"
3. Chọn tài khoản Google của bạn
4. Cấp quyền cho ứng dụng

### Tạo sự kiện
1. Nhấn nút **+** (Floating Action Button)
2. Điền thông tin:
   - **Tiêu đề*** (bắt buộc)
   - Mô tả
   - **Thời gian*** (bắt buộc) - Nhấn vào ô để chọn
   - Địa điểm
3. Chọn "Đặt nhắc nhở" nếu muốn nhận thông báo
4. Chọn "Gửi thông tin qua Gmail" nếu muốn gửi email
5. Chọn chế độ gửi email:
   - **Mở Gmail app**: Mở Gmail, bạn có thể chọn người nhận
   - **Tự động gửi đến chính mình**: Mở Gmail với email đã điền sẵn, chỉ cần nhấn "Gửi"
6. Nhấn **Lưu**

### Chỉnh sửa sự kiện
- Nhấn vào sự kiện để chỉnh sửa
- Hoặc giữ lâu vào sự kiện để xem menu tùy chọn

### Xóa sự kiện
- **Xóa một sự kiện**: Giữ lâu vào sự kiện → Chọn "Xóa"
- **Xóa nhiều sự kiện**: 
  1. Nhấn menu → "Chọn nhiều"
  2. Chọn các sự kiện cần xóa
  3. Menu sẽ hiển thị "Xóa đã chọn" và "Gửi email đã chọn"

### Gửi email
- **Gửi một sự kiện**: Nhấn vào sự kiện → Chọn "Gửi email"
- **Gửi nhiều sự kiện**: 
  1. Nhấn menu → "Chọn nhiều"
  2. Chọn các sự kiện cần gửi
  3. Menu sẽ hiển thị "Gửi email đã chọn"

### Menu
- **Làm mới**: Tải lại danh sách sự kiện
- **Chọn nhiều**: Bật/tắt chế độ chọn nhiều
- **Đăng xuất**: Đăng xuất khỏi ứng dụng

## 📁 Cấu trúc dự án

```
cuoiky/
├── src/
│   ├── main/
│   │   ├── java/com/example/cuoiky/
│   │   │   ├── MainActivity.java          # Màn hình chính
│   │   │   ├── LoginActivity.java         # Màn hình đăng nhập
│   │   │   ├── AddEditEventActivity.java  # Màn hình tạo/sửa sự kiện
│   │   │   ├── Event.java                 # Model sự kiện
│   │   │   ├── DatabaseHelper.java        # SQLite database helper
│   │   │   ├── EventAdapter.java          # RecyclerView adapter
│   │   │   ├── AuthHelper.java            # Helper xác thực
│   │   │   ├── EmailHelper.java           # Helper gửi email
│   │   │   ├── AutoEmailHelper.java       # Helper gửi email tự động
│   │   │   ├── NotificationHelper.java    # Helper thông báo
│   │   │   └── AlarmReceiver.java         # BroadcastReceiver cho thông báo
│   │   ├── res/
│   │   │   ├── layout/                    # Layout files
│   │   │   ├── menu/                      # Menu files
│   │   │   └── values/                    # Resources
│   │   └── AndroidManifest.xml
│   └── test/
├── build.gradle.kts
└── README.md
```

## 🔑 Các class chính

### Models
- **Event**: Model lưu trữ thông tin sự kiện

### Database
- **DatabaseHelper**: Quản lý SQLite database, CRUD operations

### UI
- **MainActivity**: Màn hình chính hiển thị danh sách sự kiện
- **AddEditEventActivity**: Màn hình tạo/sửa sự kiện
- **LoginActivity**: Màn hình đăng nhập
- **EventAdapter**: Adapter cho RecyclerView

### Helpers
- **AuthHelper**: Quản lý trạng thái đăng nhập (SharedPreferences)
- **EmailHelper**: Gửi email qua Gmail Intent
- **AutoEmailHelper**: Gửi email tự động với mailto: URI
- **NotificationHelper**: Đặt/hủy thông báo
- **AlarmReceiver**: Xử lý thông báo khi đến giờ

## 📝 Permissions

Ứng dụng yêu cầu các quyền sau:
- `INTERNET`: Kết nối internet cho Google Sign-In và email
- `POST_NOTIFICATIONS`: Hiển thị thông báo (Android 13+)
- `SCHEDULE_EXACT_ALARM`: Đặt thông báo chính xác
- `USE_EXACT_ALARM`: Sử dụng thông báo chính xác
- `WAKE_LOCK`: Đánh thức thiết bị khi thông báo
- `VIBRATE`: Rung thiết bị khi thông báo

## 🐛 Xử lý lỗi thường gặp

### Lỗi "Cannot resolve symbol 'gms'"
- Sync Gradle: File → Sync Project with Gradle Files
- Invalidate caches: File → Invalidate Caches... → Invalidate and Restart

### Thông báo không hoạt động
- Kiểm tra quyền thông báo trong Settings
- Đảm bảo ứng dụng không bị tối ưu pin

### Gmail không mở được
- Kiểm tra đã cài đặt Gmail app
- Kiểm tra kết nối internet

## 📄 License

Dự án này được phát triển cho mục đích học tập.

## 👨‍💻 Tác giả

Được phát triển bởi [Tên của bạn]

## 📞 Liên hệ

Nếu có câu hỏi hoặc góp ý, vui lòng tạo issue trên repository.

---

**Lưu ý**: Để sử dụng Google Sign-In, bạn cần cấu hình OAuth 2.0 credentials trong Google Cloud Console.

