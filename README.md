# Movie Ticket App (Kotlin + Firebase)

Ứng dụng đặt vé xem phim dùng Android Views + Firebase.

## Chức năng đã làm

- Đăng ký/đăng nhập Firebase Authentication (Email/Password)
- Hiển thị danh sách phim từ Firestore (`movies`)
- Xem chi tiết phim + suất chiếu (`showtimes`)
- Đặt vé và lưu Firestore (`tickets`)
- Xem danh sách "Vé của tôi" theo `userId` hiện tại
- Xem profile từ Firestore (`users`)
- Nhận thông báo:
  - FCM test message từ Firebase Console
  - Local notification ngay khi đặt vé thành công
  - Local reminder tới giờ chiếu sau khi đặt vé

## Cấu trúc Firebase

- `users/{uid}`
- `movies/{movieId}`
- `theaters/{theaterId}`
- `showtimes/{showtimeId}`
- `tickets/{ticketId}`

## Cấu trúc thư mục project

```text
Bai05_Firebase/
├── app/
├── firebase/
│   └── firestore.rules
├── gradle/
├── screenshots/
│   ├── authen.jpg
│   ├── danh sách phim.jpg
│   ├── database.png
│   ├── profile.jpg
│   ├── thông báo.jpg
│   ├── vé của tôi.jpg
│   ├── đăng ký.jpg
│   └── đăng nhập.jpg
└── README.md
```

## Cài đặt Firebase

1. Tạo Firebase project trên Firebase Console.
2. Add Android app package: `com.buivan.bai05_firebase`.
3. Tải `google-services.json` và đặt vào `app/google-services.json`.
4. Bật các dịch vụ:
   - Authentication -> Email/Password
   - Firestore Database
   - Cloud Messaging
5. Sync Gradle và chạy app.

## Dữ liệu mẫu cần có để test

Tạo dữ liệu cho các collection:

- `movies`
- `theaters`
- `showtimes`

Collection `users` và `tickets` sẽ được app tự tạo khi đăng ký/đặt vé.

## Firestore rules

File mẫu: `firebase/firestore.rules`

## Ảnh minh chứng hiện có

- `screenshots/đăng nhập.jpg`
- `screenshots/đăng ký.jpg`
- `screenshots/danh sách phim.jpg`
- `screenshots/vé của tôi.jpg`
- `screenshots/profile.jpg`
- `screenshots/thông báo.jpg`
- `screenshots/database.png`
- `screenshots/authen.jpg`
