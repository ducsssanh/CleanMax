# CleanMax Demo Test Script

## 1. Mục tiêu demo

Kịch bản này dùng để kiểm thử và demo các chức năng chính của CleanMax trên emulator hoặc thiết bị Android:

- Cấp quyền truy cập bộ nhớ theo mô hình Android hiện đại.
- Tạo dữ liệu demo trong shared storage.
- Phân tích dung lượng file/thư mục.
- Phát hiện file rác phổ biến.
- Tìm file trùng lặp theo nội dung.
- Nén ảnh JPEG/PNG có kiểm tra an toàn.
- Lập lịch scan nền ở chế độ scan-only.
- Chuyển hướng tới system settings để người dùng tự dọn app cache.
- Kiểm tra dashboard và recent logs.

Lưu ý: dùng APK debug để demo vì bản debug có nút tạo dữ liệu mẫu. Bản release không chứa demo data seeder.

## 2. Chuẩn bị

### Thiết bị

- Emulator hoặc máy Android thật.
- Khuyến nghị Android 11 trở lên để demo luồng All files access.
- Nếu dùng Android 13 trở lên, app sẽ cần thêm quyền notification/media.

### APK

APK debug sau khi build nằm tại:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Cài APK bằng ADB

Từ thư mục project:

```powershell
cd D:\Ducsssanh\TTTN\CleanMax
adb devices
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Nếu muốn test như fresh install:

```powershell
adb uninstall com.cleanmax
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## 3. Luồng test tổng quát

### Bước 1: Mở app lần đầu

1. Mở CleanMax.
2. Xác nhận dialog `Enable CleanMax scan` xuất hiện.
3. Bấm `Enable full scan`.
4. Android mở màn hình All files access của hệ thống.
5. Bật quyền cho CleanMax.
6. Quay lại app.

Kết quả mong đợi:

- App không crash khi quay lại từ Settings.
- Trạng thái trên Dashboard chuyển sang `Full device scan`.
- Các chức năng Analyzer, Cleaner, Duplicate được mở khóa.

Nếu không bật All files access:

- Chọn limited mode hoặc quay lại app.
- Dashboard phải hiển thị trạng thái chưa đủ quyền full scan.
- Các chức năng cần full scan không được chạy tự do.

### Bước 2: Kiểm tra Permission Center

1. Từ Dashboard, mở `Permission Center`.
2. Quan sát các trạng thái:
   - Storage access.
   - Media read.
   - Notifications.
   - Folder access.
3. Nếu dùng Android 13 trở lên, bấm `Request media and notifications`.

Kết quả mong đợi:

- Storage access hiển thị đúng theo quyền vừa cấp.
- Notification hiển thị ready nếu đã cấp quyền thông báo.
- App không hiển thị raw path phức tạp cho người dùng.

### Bước 3: Tạo dữ liệu demo

1. Quay về Dashboard.
2. Trong panel `Developer data`, bấm `Feed demo data`.

Kết quả mong đợi:

- App báo tạo dữ liệu demo thành công.
- Dữ liệu demo được tạo dưới shared storage trong thư mục:

```text
/storage/emulated/0/CleanMaxDump
```

Dữ liệu mẫu gồm:

- File `.log`.
- File `.tmp`, `.temp`, `.bak`.
- Thư mục cache.
- Thumbnail cache.
- Thư mục rỗng.
- File lớn dạng `.tmp`.
- 3 file report có nội dung giống nhau.
- Ảnh JPEG/PNG lớn.

## 4. Test Analyzer

### Thao tác

1. Mở tab `Analyzer`.
2. Bấm `Analyze`.
3. Đợi quá trình scan kết thúc.

### Kết quả mong đợi

- Danh sách file/thư mục xuất hiện.
- Các mục được sắp xếp theo dung lượng giảm dần.
- Thư mục hoặc file trong `CleanMaxDump` phải xuất hiện.
- App hiển thị tổng số mục đã quét.

### Test xóa bằng Analyzer

1. Chọn một hoặc vài mục demo không quan trọng.
2. Bấm nút xóa.
3. Xác nhận trong dialog.

Kết quả mong đợi:

- Mục đã chọn biến mất khỏi danh sách.
- Dashboard recent logs có log thao tác xóa.
- Nếu xóa được một phần, app ghi nhận trạng thái partial thay vì crash.

Gợi ý khi demo: không nên xóa toàn bộ demo data ở bước này, vì các bước Cleaner/Duplicate/Squeezer còn cần dữ liệu mẫu.

## 5. Test System Cleaner

### Thao tác

1. Mở tab `Cleaner`.
2. Bấm `System scan`.

### Kết quả mong đợi

Cleaner phải tìm được các nhóm file demo như:

- Log file.
- Temporary file.
- Backup file.
- Cache folder.
- Thumbnail cache.
- Empty folder.

Mỗi item cần có:

- Tên file/thư mục.
- Dung lượng.
- Lý do bị đánh dấu là file có thể dọn.
- Checkbox chọn/xóa.

### Test xóa bằng Cleaner

1. Giữ các mục được chọn mặc định hoặc chọn lại thủ công.
2. Bấm `Delete selected`.
3. Xác nhận trong dialog.

Kết quả mong đợi:

- Các item đã xóa biến mất khỏi danh sách.
- Dashboard cập nhật log `CLEAN`.
- Không có thao tác xóa tự động trước khi người dùng xác nhận.

## 6. Test Duplicate Finder

Nếu đã xóa demo data bằng Cleaner, hãy quay về Dashboard và bấm `Feed demo data` lại trước khi test Duplicate.

### Thao tác

1. Mở tab `Duplicate`.
2. Bấm scan duplicate.
3. Đợi quá trình scan kết thúc.

### Kết quả mong đợi

- App tìm được một nhóm duplicate từ các file:

```text
report-a.txt
report-b-copy.txt
report-c-copy.txt
```

- Các file này được coi là trùng vì nội dung giống nhau, không phải vì tên giống nhau.
- Trong nhóm duplicate, app giữ lại một file và đánh dấu các bản sao có thể xóa.
- App hiển thị dung lượng có thể giải phóng.

### Test xóa duplicate

1. Bấm xóa bản sao.
2. Xác nhận nếu UI yêu cầu.

Kết quả mong đợi:

- App chỉ xóa các bản sao, không xóa file được giữ lại.
- Log thao tác được ghi vào Dashboard.

## 7. Test Image Squeezer

Nếu ảnh demo đã bị xóa, hãy bấm `Feed demo data` lại trước khi test.

### Thao tác

1. Mở tab `Squeezer`.
2. Bấm tìm ảnh.
3. Chọn ảnh demo JPEG/PNG nếu chưa được chọn.
4. Chỉnh quality nếu UI có thanh điều chỉnh.
5. Bấm nén ảnh đã chọn.

### Kết quả mong đợi

- App tìm được ảnh demo:

```text
cleanmax-large.jpg
cleanmax-large.png
```

- Với ảnh JPEG:
  - App nén theo quality đã chọn.
  - App giữ lại một số EXIF quan trọng nếu có.
  - App chỉ thay thế ảnh gốc nếu file mới nhỏ hơn.

- Với ảnh PNG:
  - Có thể không nhỏ hơn sau khi encode lại.
  - Nếu không nhỏ hơn, app giữ nguyên file gốc.

- Kết quả hiển thị rõ ảnh nào được thay thế, ảnh nào không.
- Dashboard có log `SQUEEZE`.

Điểm cần nói khi demo:

- Squeezer không ép mọi ảnh phải nhỏ hơn.
- Nếu ảnh gốc đã tối ưu hoặc PNG không giảm được, app sẽ không replace.
- Đây là cơ chế an toàn để tránh làm file lớn hơn hoặc mất ảnh gốc.

## 8. Test Scheduler

### Thao tác

1. Từ Dashboard, mở `Scheduler`.
2. Bật scheduler.
3. Chọn interval phù hợp.
4. Bật/tắt điều kiện:
   - Requires charging.
   - Battery not low.
5. Lưu cấu hình.

### Kết quả mong đợi

- Cấu hình scheduler được lưu lại.
- App tạo lịch scan nền bằng WorkManager.
- Scheduler chỉ scan và ghi log, không tự động xóa file.
- Nếu có quyền notification, app có thể gửi thông báo kết quả scan.

Lưu ý khi demo trực tiếp:

- WorkManager periodic task không đảm bảo chạy ngay lập tức.
- Trong buổi demo, nên trình bày cấu hình scheduler và giải thích worker scan-only thay vì chờ task nền chạy thật.

## 9. Test App Cache

### Thao tác

1. Từ Dashboard, mở `App cache`.
2. Bấm `Open apps settings`.
3. Trong màn hình hệ thống, chọn một ứng dụng bất kỳ.
4. Vào mục Storage/Storage & cache của ứng dụng đó.
5. Người dùng tự bấm clear cache nếu muốn.
6. Quay lại CleanMax.
7. Bấm `Open storage settings` để kiểm tra màn quản lý dung lượng chung của Android.

### Kết quả mong đợi

- CleanMax chỉ mở màn hình settings của Android.
- CleanMax không yêu cầu quyền thống kê app, không liệt kê toàn bộ app đã cài.
- CleanMax không tự xóa cache của ứng dụng khác.
- Việc xóa cache diễn ra trong màn hình hệ thống và do người dùng xác nhận.

Lý do thiết kế:

- Cache của từng ứng dụng nằm trong sandbox riêng.
- All files access không cho phép một app tự xóa cache private của app khác.
- Chuyển hướng sang system settings là cách trung thực và an toàn hơn.

## 10. Kiểm tra Dashboard và logs

### Thao tác

1. Quay lại Dashboard.
2. Quan sát các metric và recent logs.

### Kết quả mong đợi

- Dashboard phản ánh kết quả các thao tác gần nhất:
  - Analyzer.
  - Cleaner.
  - Duplicate.
  - Squeezer.
  - Scheduler nếu đã chạy.
- Recent logs có message, số item ảnh hưởng và dung lượng tương ứng.

## 11. Dọn dữ liệu demo sau test

1. Quay về Dashboard.
2. Bấm `Clear demo data`.
3. Chạy lại Analyzer hoặc Cleaner nếu muốn xác nhận.

Kết quả mong đợi:

- Thư mục `CleanMaxDump` bị xóa khỏi shared storage.
- Các lần scan sau không còn thấy dữ liệu demo cũ.

## 12. Checklist nhanh cho người test

```text
[ ] Cài được APK debug
[ ] First-run permission dialog xuất hiện
[ ] Bật được All files access
[ ] Dashboard hiển thị Full device scan
[ ] Feed demo data thành công
[ ] Analyzer thấy dữ liệu demo và sort theo size
[ ] Cleaner tìm được log/tmp/cache/thumbnail/empty folder
[ ] Duplicate tìm được nhóm report trùng nội dung
[ ] Squeezer tìm được JPEG/PNG demo
[ ] Squeezer chỉ replace khi file mới nhỏ hơn
[ ] Scheduler lưu được cấu hình scan-only
[ ] App cache chỉ mở system settings, không tự xóa cache app khác
[ ] Dashboard hiển thị recent logs
[ ] Clear demo data thành công
```

## 13. Các lỗi cần ghi lại nếu gặp

Nếu test fail, ghi lại:

- Thiết bị/emulator và phiên bản Android.
- App đang ở trạng thái quyền nào.
- Bước test bị lỗi.
- Message hiển thị trên UI.
- App có crash hay không.
- Nếu có thể, chụp màn hình trạng thái lỗi.

Các lỗi quan trọng cần ưu tiên:

- App crash khi thiếu quyền.
- App vẫn scan full storage dù chưa có All files access.
- App xóa file mà không cần xác nhận.
- Squeezer replace ảnh dù file mới lớn hơn.
- Duplicate xóa cả file được đánh dấu giữ lại.
- Release build hiển thị nút demo data.
