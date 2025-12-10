# Hệ Thống Quản Lý Điểm - Trung Học Cơ Sở (Java)

## 📋 Giới Thiệu

Ứng dụng quản lý điểm học sinh trường cấp 2 được xây dựng bằng Java, áp dụng OOP, Collections, xử lý ngoại lệ, và hai giao diện (Console + Swing).

## ✨ Tính Năng

- **Dashboard**: Thống kê HS, phân loại học lực, Top 5 DTBC cao nhất
- **Quản Lý HS**: Thêm/Sửa/Xóa, kiểm tra trùng mã
- **Quản Lý Điểm**: TX (nhiều lần), GK, CK; Tính DTB môn tự động
- **Báo Cáo**: Xếp hạng, thống kê theo môn

## 🚀 Chạy Nhanh

### 1. Tải Thư Viện JSON
```
lib/json-simple-1.1.1.jar
```
Tải từ: https://repo1.maven.org/maven2/com/googlecode/json-simple/json-simple/1.1.1/json-simple-1.1.1.jar

### 2. Biên Dịch
```powershell
javac -cp lib/json-simple-1.1.1.jar -d bin src/*.java
```

### 3. Chạy
```powershell
java -cp bin;lib/json-simple-1.1.1.jar App
```

(Thêm `console` vào cuối để dùng giao diện console)

## 📊 Công Thức Tính DTB Môn

```
DTB_Môn = (Σ(Điểm_TX × 1) + Điểm_GK × 2 + Điểm_CK × 3) / (Số_lần_TX × 1 + 2 + 3)
