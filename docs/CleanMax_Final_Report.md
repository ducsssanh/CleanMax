# CleanMax: Báo cáo kỹ thuật ứng dụng Android Cleaner

## Thông tin nộp bài

| Trường thông tin | Nội dung |
|---|---|
| Sinh viên | Trần Đức Anh |
| MSV | 22025509 |
| Lớp | K67I-CN |
| Giảng viên hướng dẫn | TS.Trần Trúc Mai |
| Tên đề tài | Xây dựng ứng dụng Android Cleaner: phân tích, phát hiện rác, xóa file trùng lặp, nén ảnh và lập lịch quét |
| Repository | CleanMax |

## Tóm tắt

CleanMax là ứng dụng Android Cleaner được xây dựng bằng Kotlin và Jetpack Compose, hướng tới bài toán phân tích và tối ưu dung lượng lưu trữ trên thiết bị Android. Ứng dụng tập trung vào các nhóm chức năng chính: phân tích cây thư mục, phát hiện file rác hệ thống, nhận diện dữ liệu còn sót sau khi gỡ ứng dụng, tìm file trùng lặp bằng hàm băm, nén ảnh JPEG/PNG, lập lịch quét nền bằng WorkManager và ghi nhận lịch sử thao tác vào Room Database.

Điểm quan trọng của dự án là xử lý đúng mô hình quyền của Android hiện đại. Từ Android 10 trở đi, đặc biệt Android 11 trở lên, quyền truy cập file bị giới hạn mạnh bởi scoped storage. Vì vậy CleanMax không giả định rằng ứng dụng có thể đọc mọi vùng nhớ riêng tư của ứng dụng khác. Thay vào đó, hệ thống xây dựng abstraction `StorageScope` để biểu diễn phạm vi quét thực tế: toàn bộ shared storage khi được cấp All files access, media-only mode khi chỉ có quyền media, hoặc SAF tree khi người dùng chọn thư mục nâng cao. UI không hiển thị đường dẫn thô phức tạp như `/storage/emulated/0`, mà chỉ hiển thị trạng thái thân thiện như `Full device scan`, `Limited media scan` hoặc `Enable full scan`.

Ở giai đoạn phát triển, CleanMax có module debug-only `feature-devtools` để sinh dữ liệu demo vào shared storage. Module này chỉ được liên kết bằng `debugImplementation`; bản release sử dụng no-op implementation, bật minify/resource shrink và không chứa chuỗi hay class của dữ liệu demo. Điều này giúp APK nộp bài có thể chạy ngay trong emulator thiếu dữ liệu thật, đồng thời vẫn mô phỏng được quy trình production khi đóng gói release.

## Mục lục

1. Bối cảnh và mục tiêu
2. Phạm vi chức năng
3. Ràng buộc kỹ thuật của Android
4. Công nghệ sử dụng
5. Kiến trúc tổng thể
6. Mô hình quyền và phạm vi quét
7. Thiết kế dữ liệu với Room và DataStore
8. Luồng khởi động ứng dụng
9. Phân tích từng module chức năng
10. Thiết kế UI/UX
11. Cơ chế demo data trong môi trường phát triển
12. Build, đóng gói và release
13. Kiểm thử và đánh giá
14. An toàn dữ liệu và bảo mật
15. Hạn chế hiện tại
16. Hướng phát triển
17. Kết luận
18. Phụ lục
19. Tài liệu tham khảo

## 1. Bối cảnh và mục tiêu

### 1.1 Bối cảnh

Thiết bị Android sau một thời gian sử dụng thường phát sinh nhiều loại dữ liệu chiếm dung lượng:

- File log và file tạm do ứng dụng sinh ra.
- Thư mục cache, thumbnail, backup tạm.
- File tải xuống hoặc media bị trùng lặp.
- Ảnh có kích thước lớn nhưng chưa được nén tối ưu.
- Dữ liệu ứng dụng còn sót lại sau khi gỡ cài đặt, đặc biệt ở các vùng shared storage như `Android/data` hoặc `Android/media`.

Bản kế hoạch ban đầu của đề tài mô tả một Android Cleaner có nhiều công cụ: `CorpseFinder`, `SystemCleaner`, `AppCleaner`, `Deduplicator`, `Analyzer`, `Squeezer`, `Scheduler` và `Hibernator`. Trong implementation hiện tại, CleanMax hiện thực hóa các phần cốt lõi phù hợp với quyền truy cập của một ứng dụng Android thông thường: scan shared storage, nhận diện rác theo rule, tìm file trùng lặp, nén ảnh, lập lịch scan-only, dashboard thống kê, onboarding quyền, và module dev-only để sinh dữ liệu test.

### 1.2 Mục tiêu sản phẩm

CleanMax hướng tới các mục tiêu sau:

| Mục tiêu | Mô tả |
|---|---|
| Dễ cài đặt | Người dùng tải APK về, cài đặt và mở app, sau đó được hướng dẫn cấp quyền cần thiết. |
| Dễ sử dụng | UI không yêu cầu nhập raw path phức tạp. Người dùng chỉ cần chọn công cụ và bấm scan. |
| Có kiểm soát | Các thao tác xóa/nén có màn xác nhận, tránh xóa nhầm. |
| Tôn trọng giới hạn Android | Không hứa quét private sandbox của app khác khi không có root/system privilege. |
| Module hóa | Mỗi nhóm chức năng nằm trong module Gradle riêng, dễ mở rộng hoặc thay thế. |
| Có khả năng demo | Debug APK có nút sinh dữ liệu demo để kiểm thử trong emulator. |
| Sẵn sàng release hơn | Release APK loại bỏ devtools, bật R8 minify và resource shrinking. |

### 1.3 Mục tiêu kỹ thuật

Từ góc nhìn kỹ thuật, dự án đặt ra các yêu cầu:

- Áp dụng Kotlin coroutine để chạy scan, hash, xóa, nén ảnh trên `Dispatchers.IO`.
- Tách domain model, scanner, database và feature module để giảm coupling.
- Dùng Hilt Dependency Injection để quản lý object graph.
- Dùng Room để lưu rule, log và cấu hình scheduler.
- Dùng DataStore để lưu setting nhẹ như onboarding và SAF tree URI.
- Dùng Jetpack Compose + Navigation Compose cho UI.
- Dùng WorkManager cho tác vụ scan định kỳ.
- Dùng MediaStore khi chỉ có quyền media access.
- Dùng abstraction `StorageScope` để không leak raw path ra UI.

## 2. Phạm vi chức năng

### 2.1 Các chức năng đã triển khai

| Nhóm chức năng | Trạng thái | Mô tả implementation |
|---|---:|---|
| Dashboard | Hoàn thành mức demo/production-ready cơ bản | Hiển thị trạng thái quyền, số liệu scan gần nhất và recent logs từ Room. |
| Permission onboarding | Hoàn thành | First-run dialog hướng dẫn bật full scan hoặc limited mode. |
| Permission Center | Hoàn thành | Hiển thị trạng thái storage/media/notification/SAF, cung cấp CTA cấp quyền. |
| Analyzer | Hoàn thành | Quét đệ quy cây thư mục, tính size file/folder, sort giảm dần, hỗ trợ xóa mục đã chọn. |
| SystemCleaner | Hoàn thành | Match file rác bằng regex rule trong Room, phát hiện folder rỗng, xóa có confirm. |
| CorpseFinder | Hoàn thành mức demo | So sánh thư mục package trong `Android/data` và `Android/media` với package đã cài. |
| Duplicate Finder | Hoàn thành | Group theo size, xác nhận bằng SHA-256, giữ file mới nhất, xóa bản sao. |
| Squeezer | Hoàn thành | Tìm JPEG/PNG, decode bitmap, giảm kích thước lớn, nén theo quality, preserve EXIF cho JPEG. |
| Scheduler | Hoàn thành mức scan-only | WorkManager periodic worker scan Downloads và gửi notification nếu có quyền. |
| AppCleaner/Hibernator | Mức điều hướng demo | Màn hình extension hướng người dùng tới App Info/Usage Access/Battery Optimization. |
| Dev demo data | Hoàn thành debug-only | Module `feature-devtools` sinh dữ liệu test dưới shared storage. |
| Release hardening | Hoàn thành cơ bản | `minifyEnabled`, `shrinkResources`, release no-op devtools binding. |

### 2.2 Các chức năng nằm ngoài phạm vi hiện tại

Một số ý tưởng trong bản kế hoạch ban đầu chưa triển khai đầy đủ vì yêu cầu đặc quyền cao hoặc cần thêm thời gian:

- Root shell hoặc Shizuku để xóa vùng `/data/data`, Dalvik cache hoặc private sandbox.
- Accessibility Service để tự động thao tác Clear Cache trong App Info.
- StorageStatsManager để đo dung lượng từng app ở private storage.
- ClutterDB lớn với hàng nghìn package thực tế.
- SAF DocumentFile full implementation cho scan/xóa mọi tree URI.
- UI preview ảnh nâng cao bằng Coil.
- Telemetry hoặc benchmark scan trên thiết bị thật nhiều hãng.

Phần báo cáo này tập trung vào phiên bản CleanMax hiện tại, đồng thời nêu rõ hướng mở rộng cho các phần còn lại.

## 3. Ràng buộc kỹ thuật của Android

### 3.1 Scoped storage và quyền truy cập file

Android hiện đại giới hạn mạnh quyền truy cập file để bảo vệ dữ liệu người dùng. Ứng dụng thông thường không thể tự do đọc private data của ứng dụng khác. Có ba cấp truy cập chính:

| Cấp truy cập | Điều kiện | Khả năng |
|---|---|---|
| Media permissions | `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO` trên Android 13+ | Đọc media collection qua MediaStore hoặc file path khả dụng. |
| All files access | `MANAGE_EXTERNAL_STORAGE` và user bật trong system settings | Đọc/ghi phần lớn shared storage như `/storage/emulated/0`. |
| SAF tree | User chọn thư mục qua Storage Access Framework | Truy cập tree URI đã cấp persistable permission. |

CleanMax sử dụng `MANAGE_EXTERNAL_STORAGE` vì bài toán cleaner/file-management cần scan nhiều loại file không chỉ media. Tuy nhiên app vẫn phải mở system settings để người dùng tự xác nhận; Android không cho ứng dụng tự động grant quyền này.

### 3.2 Giới hạn về private app data

Các vùng như `/data/data/<package>` hoặc `/data/user/0/<package>` là sandbox riêng của từng app. Một app bình thường không thể đọc/xóa trực tiếp các vùng này nếu không có root, system privilege hoặc cơ chế trung gian được user cấp quyền đặc biệt. Vì vậy CleanMax chỉ cam kết quét shared storage hợp pháp. Màn AppCleaner/Hibernator hiện tại được thiết kế như extension hướng dẫn người dùng mở setting hệ thống, không tự ý can thiệp vào app khác.

### 3.3 Lập lịch nền

Android giới hạn background service để tiết kiệm pin. WorkManager là lựa chọn phù hợp cho tác vụ trì hoãn, có ràng buộc và không yêu cầu chạy ngay lập tức. CleanMax dùng WorkManager để lập lịch scan-only, với constraints như đang sạc hoặc pin không thấp.

## 4. Công nghệ sử dụng

### 4.1 Ngôn ngữ, SDK và build system

| Thành phần | Phiên bản/cấu hình |
|---|---|
| Ngôn ngữ | Kotlin |
| Android Gradle Plugin | 8.13.1 |
| Gradle wrapper | 8.13 |
| Kotlin plugin | 2.2.10 |
| compileSdk | 36 |
| minSdk | 26 |
| targetSdk | 36 |
| UI | Jetpack Compose, Material 3 |
| DI | Hilt |
| Database | Room |
| Local settings | Jetpack DataStore Preferences |
| Background work | WorkManager |
| Image metadata | ExifInterface |
| Async | Kotlin Coroutines, Flow |

### 4.2 Lý do chọn stack

Kotlin phù hợp với Android hiện đại nhờ null-safety, coroutine và khả năng biểu diễn domain model gọn. Jetpack Compose giúp xây UI declarative, state-driven và phù hợp với MVVM. Room cung cấp persistence typed query và Flow observable. Hilt giảm boilerplate khi inject database, repository và feature service. WorkManager là API chuẩn để xử lý periodic background task an toàn với giới hạn nền của Android.

## 5. Kiến trúc tổng thể

### 5.1 Cấu trúc module Gradle

CleanMax được chia thành nhiều module:

```text
CleanMax
├── app
├── core
├── feature-analyzer
├── feature-cleaner
├── feature-duplicate
├── feature-squeezer
├── feature-scheduler
└── feature-devtools
```

Vai trò từng module:

| Module | Vai trò |
|---|---|
| `app` | Entry point Android, Compose UI, Navigation, ViewModel, Hilt binding. |
| `core` | Domain models, Room database, DataStore settings, scanner, file gateway, operation logging. |
| `feature-analyzer` | Logic scan dung lượng file/folder và xóa item được chọn. |
| `feature-cleaner` | SystemCleaner và CorpseFinder. |
| `feature-duplicate` | Tìm và xóa file trùng lặp bằng size + SHA-256. |
| `feature-squeezer` | Tìm ảnh, nén ảnh, preserve EXIF. |
| `feature-scheduler` | WorkManager repository và worker scan-only. |
| `feature-devtools` | Debug-only demo data seeding. Không nằm trong release runtime classpath của app. |

### 5.2 Dependency graph

```text
                  ┌────────────────────┐
                  │        app         │
                  │ UI + ViewModels +  │
                  │ Hilt composition   │
                  └───────┬────────────┘
                          │
    ┌─────────────────────┼─────────────────────┐
    │                     │                     │
┌───▼───────────┐ ┌───────▼──────────┐ ┌────────▼─────────┐
│ feature-      │ │ feature-cleaner  │ │ feature-         │
│ analyzer      │ │ System/Corpse    │ │ duplicate        │
└──────┬────────┘ └────────┬─────────┘ └────────┬─────────┘
       │                   │                    │
       │          ┌────────▼─────────┐          │
       │          │ feature-squeezer │          │
       │          └────────┬─────────┘          │
       │                   │                    │
       └───────────────────┼────────────────────┘
                           │
                    ┌──────▼──────┐
                    │    core     │
                    │ models, DB, │
                    │ scanner     │
                    └─────────────┘

Debug only:
app(debugImplementation) ──► feature-devtools ──► core
```

### 5.3 Pattern kiến trúc

Ứng dụng dùng biến thể MVVM kết hợp service/domain class:

```text
Composable Screen
      │ collects StateFlow
      ▼
ViewModel
      │ calls suspend use-case/service
      ▼
Feature service
      │ uses core scanner/database/gateway/logger
      ▼
Core infrastructure
      │ Room, DataStore, File API, MediaStore, WorkManager
      ▼
Android platform
```

ViewModel không tự thao tác file trực tiếp. Mỗi feature service chịu trách nhiệm thuật toán nghiệp vụ. Core cung cấp abstraction dùng chung như `FileScanner`, `FileGateway`, `OperationLogger`, `StorageAccessRepository`.

## 6. Mô hình quyền và phạm vi quét

### 6.1 StorageScope

`StorageScope` là abstraction quan trọng nhất trong phiên bản production-ready:

```kotlin
sealed class StorageScope {
    data class FullDevice(val rootPath: String) : StorageScope()
    data class LimitedMedia(val rootPath: String) : StorageScope()
    data class SafTree(val uri: String) : StorageScope()
}
```

Ý nghĩa:

| Scope | Khi nào dùng | Ý nghĩa kỹ thuật |
|---|---|---|
| `FullDevice` | App có All files access | Scan shared storage bằng File API. |
| `LimitedMedia` | App chỉ có media permission | Ưu tiên MediaStore cho ảnh/video, fallback tùy feature. |
| `SafTree` | User chọn thư mục SAF | Đại diện cho URI tree được cấp quyền. Bản hiện tại lưu trạng thái, chưa triển khai scan DocumentFile đầy đủ. |

### 6.2 StoragePermissionState

`StoragePermissionState` gom trạng thái quyền thành model duy nhất:

- `mediaGranted`
- `allFilesGranted`
- `notificationGranted`
- `safTreeGranted`
- `scanMode`

Nó cung cấp các property dẫn xuất:

- `canRunFullScan`: true nếu có All files access hoặc SAF tree.
- `canRunMediaScan`: true nếu có All files, media hoặc SAF.
- `statusLabel`: label thân thiện cho UI.

Nhờ vậy UI không cần biết raw path hay logic version Android. UI chỉ cần đọc `accessLabel` và `canScan`.

### 6.3 StorageAccessRepository

`StorageAccessRepository` kiểm tra quyền qua Android API:

- `Environment.isExternalStorageManager()` cho All files access trên Android 11+.
- `ContextCompat.checkSelfPermission()` cho media và notification.
- `SettingsRepository.selectedTreeUri` cho SAF tree.

Repository expose:

```kotlin
val permissionState: Flow<StoragePermissionState>
fun defaultScope(): StorageScope
fun canRunFullScan(): Boolean
fun refresh()
```

Thiết kế này có hai lợi ích:

1. Tập trung toàn bộ logic Android permission vào một nơi.
2. Tách UI khỏi chi tiết path và Android version.

### 6.4 First-run onboarding

`PermissionGate` được đặt ở root app, phía trên `NavHost`. Khi `onboardingCompleted` chưa true, app hiển thị dialog bắt buộc:

- Nút `Enable full scan`: mở All files access settings nếu Android 11+, fallback runtime storage permission cho Android cũ.
- Nút `Limited mode`: xin media và notification permission trên Android 13+, rồi cho vào app ở chế độ giới hạn.
- Khi user quay lại app, lifecycle `ON_RESUME` gọi `refreshPermissions()`.
- Nếu full scan đã được cấp, onboarding tự complete.

Luồng này giúp người dùng cài APK xong mở app là được dẫn qua quyền cần thiết, không phải tự tìm setting hoặc nhập path.

## 7. Thiết kế dữ liệu với Room và DataStore

### 7.1 Room Database

Database `cleanmax.db` gồm 4 bảng:

| Bảng | Entity | Mục đích |
|---|---|---|
| `operation_logs` | `OperationLogEntity` | Lưu lịch sử scan/xóa/nén/scheduler. |
| `cleanup_rules` | `CleanupRuleEntity` | Rule nhận diện file rác. |
| `clutter_rules` | `ClutterRuleEntity` | Rule nhận diện dữ liệu app còn sót. |
| `schedule_config` | `ScheduleConfigEntity` | Cấu hình WorkManager periodic scan. |

Database version hiện tại là 1, `exportSchema = false`. Trong giai đoạn production thật, nên bật export schema và viết migration thay vì phụ thuộc destructive migration.

### 7.2 Operation logs

Mọi thao tác quan trọng đều ghi log qua `OperationLogger`:

```kotlin
suspend fun log(
    type: OperationType,
    status: OperationStatus,
    message: String,
    affectedItems: Int,
    affectedBytes: Long,
    createdAt: Long = System.currentTimeMillis()
)
```

Dashboard đọc `operationLogger.observeRecent(8)` để hiển thị lịch sử gần nhất. Các số liệu trên dashboard cũng được suy ra từ log gần nhất theo từng loại operation:

- `ANALYZE`
- `CLEAN`
- `CORPSE_SCAN`
- `DUPLICATE_SCAN`
- `SQUEEZE`
- `SCHEDULED_SCAN`

### 7.3 CleanupRule

`CleanupRule` mô tả pattern nhận diện rác:

| Field | Ý nghĩa |
|---|---|
| `id` | ID ổn định của rule. |
| `name` | Tên rule. |
| `pattern` | Regex match normalized absolute path. |
| `reason` | Lý do hiển thị cho người dùng. |
| `riskLevel` | NORMAL, COMMON hoặc KEEPER. |

Seed rule mặc định:

| Rule | Pattern | Ý nghĩa |
|---|---|---|
| Log files | `.*\.log$` | File log demo. |
| Temporary files | `.*\.(tmp|temp|bak)$` | File tạm hoặc backup cũ. |
| Cache folders | `.*/cache(/.*)?$` | Thư mục cache có thể tạo lại. |
| Thumbnails | `.*(\.thumbnails|thumbs?|thumbnail).*` | Thumbnail cache. |

### 7.4 ClutterRule

`ClutterRule` phục vụ CorpseFinder:

| Field | Ý nghĩa |
|---|---|
| `packageName` | Package app, ví dụ `com.facebook.katana`. |
| `label` | Tên hiển thị. |
| `relativePath` | Đường dẫn tương đối trong shared storage. |
| `riskLevel` | Mức rủi ro khi xóa. |

Bản demo seed một số package phổ biến như Facebook, Instagram, Spotify, PUBG Mobile và TikTok. Trong production thật, bảng này có thể mở rộng thành ClutterDB lớn hơn.

### 7.5 DataStore Preferences

`SettingsRepository` dùng DataStore để lưu:

| Key | Ý nghĩa |
|---|---|
| `selected_tree_uri` | SAF tree URI nếu user chọn thư mục nâng cao. |
| `scan_root_path` | Root path nội bộ, mặc định là external storage root. UI không expose field này. |
| `onboarding_completed` | Đánh dấu người dùng đã đi qua first-run permission onboarding. |

DataStore phù hợp vì các setting này nhỏ, không cần relational query.

## 8. Luồng khởi động ứng dụng

### 8.1 Application và MainActivity

`CleanMaxApplication` được annotate `@HiltAndroidApp`, tạo Hilt component cấp application. `MainActivity` annotate `@AndroidEntryPoint`, set content bằng Compose:

```text
MainActivity.onCreate
  └── setContent
      └── CleanMaxTheme
          └── CleanMaxApp
              ├── Scaffold + Bottom Navigation
              ├── NavHost
              └── PermissionGate
```

`NavHost` có start destination là `dashboard`.

### 8.2 Navigation

Các route chính:

| Route | Màn hình |
|---|---|
| `dashboard` | Dashboard/Home |
| `permissions` | Permission Center |
| `analyzer` | Analyzer |
| `cleaner` | Cleaner |
| `duplicate` | Duplicate Finder |
| `squeezer` | Image Squeezer |
| `scheduler` | Scheduler |
| `extensions` | AppCleaner/Hibernator demo |

Bottom navigation chỉ chứa 5 tab chính:

```text
Home | Analyzer | Cleaner | Duplicate | Squeezer
```

Tab Home có logic riêng: nếu đang ở màn khác thì `popBackStack` về `dashboard`, tránh restore nhầm state của tab Analyzer. Các tab còn lại dùng `navigate(route)` với `launchSingleTop` và `restoreState`.

### 8.3 Seed rule mặc định

`DashboardViewModel` gọi:

```kotlin
DefaultSeedData.seedIfNeeded(database.cleanupRuleDao(), database.clutterRuleDao())
```

Điều này đảm bảo app có cleanup rules và clutter rules ngay cả sau fresh install.

## 9. Phân tích từng module chức năng

## 9.1 Analyzer

### Mục tiêu

Analyzer giúp người dùng biết file/thư mục nào đang chiếm nhiều dung lượng trong phạm vi scan.

### Class chính

- `StorageAnalyzer`
- `FileScanner`
- `AnalyzerViewModel`
- `AnalyzerScreen`

### Thuật toán

`FileScanner.scan(root)` gọi hàm đệ quy `measure(root, file)`:

```text
measure(file):
  nếu file là file thường:
      size = file.length()
  nếu file là thư mục:
      size = tổng measure(child)
  nếu file != root:
      thêm ScanItem(path, size, isDirectory, category)
  trả về size
```

Sau đó danh sách được sort giảm dần theo `sizeBytes`.

### Độ phức tạp

Giả sử có `n` file/thư mục trong cây scan:

- Time complexity: `O(n)` cho traversal, cộng `O(n log n)` cho sort.
- Space complexity: `O(n)` để lưu `ScanItem`.

### Xóa từ Analyzer

Người dùng có thể chọn item rồi xóa. `StorageAnalyzer.delete(items)` dùng `FileGateway.delete(File(item.path))`. Với thư mục, `StandardFileGateway` gọi `deleteRecursively()`. Kết quả được ghi `OperationLog` với type `CLEAN`.

### Điểm an toàn

- Xóa chỉ diễn ra sau khi user chọn item.
- Có confirm dialog.
- Log lại số item và số byte đã xóa.
- Coroutine gọi `ensureActive()` trong vòng lặp để có thể hủy nếu scope bị cancel.

## 9.2 SystemCleaner

### Mục tiêu

SystemCleaner tìm các file/thư mục có khả năng là rác hệ thống:

- `.log`
- `.tmp`, `.temp`, `.bak`
- thư mục `cache`
- thumbnail cache
- thư mục rỗng

### Class chính

- `SystemCleaner`
- `CleanupRuleDao`
- `CleanerViewModel`
- `CleanerScreen`

### Thuật toán scan

1. Lấy root path từ `StorageScope`.
2. Load cleanup rules từ Room.
3. Walk đệ quy cây thư mục.
4. Tính size từng node.
5. Với mỗi file/thư mục, gọi `matchRule(file, rules, size)`.
6. Nếu match, tạo `ScanItem` với reason và risk level.
7. Sort giảm dần theo size.
8. Ghi operation log.

### Rule matching

`SystemCleaner.matchRule` có hai nhánh:

- Nếu là thư mục và computed size bằng 0: trả về rule synthetic `empty-dir`.
- Nếu không: normalize path về dấu `/`, sau đó chạy regex ignore-case.

Điều này giúp rule không phụ thuộc vào separator Windows/Unix trong test.

### Risk level

`riskLevel` giúp UI và logic tương lai phân biệt:

| Risk | Ý nghĩa |
|---|---|
| NORMAL | Có thể xóa an toàn hơn, ví dụ log/tmp/thumbnail. |
| COMMON | Có khả năng xóa được nhưng nên cân nhắc, ví dụ cache folder. |
| KEEPER | Nên giữ hoặc cần xác nhận mạnh hơn. |

### Xóa

Tương tự Analyzer, `SystemCleaner.delete(items)` dùng `FileGateway`. Kết quả log status:

- `SUCCESS` nếu xóa đủ.
- `PARTIAL` nếu chỉ xóa được một phần.

## 9.3 CorpseFinder

### Mục tiêu

CorpseFinder phát hiện dữ liệu shared storage còn sót sau khi app đã gỡ khỏi máy.

### Class chính

- `CorpseFinder`
- `ClutterRuleDao`
- `PackageManager`

### Thuật toán

1. Lấy danh sách package đang cài bằng `PackageManager.getInstalledPackages`.
2. Load `ClutterRule` từ Room.
3. Xác định candidate roots:
   - `<storageRoot>/Android/data`
   - `<storageRoot>/Android/media`
4. Liệt kê thư mục con.
5. Chỉ xét thư mục có tên giống package, tức có chứa dấu `.`.
6. Nếu tên thư mục không nằm trong installed packages, coi là corpse.
7. Gán reason:
   - Nếu có rule: dữ liệu còn sót của app có label tương ứng.
   - Nếu không có rule: thư mục package không còn app cài đặt.
8. Tính dung lượng thư mục và sort giảm dần.

### Giới hạn

Trên Android mới, `Android/data` có thể bị hạn chế tùy device và target SDK. Nếu scope hiện tại không hỗ trợ, module log message rằng vùng này bị giới hạn thay vì crash. Đây là thiết kế đúng về mặt trải nghiệm vì Android có thể từ chối access trên một số thiết bị.

## 9.4 Duplicate Finder

### Mục tiêu

Tìm file trùng lặp 100% để xóa bản sao, giữ lại một bản.

### Class chính

- `DuplicateFinder`
- `Hashing`
- `DuplicateViewModel`
- `DuplicateScreen`

### Thuật toán hai pha

Pha 1: group theo size

```text
collect tất cả file có length > 0
groupBy(file.length())
bỏ group chỉ có 1 file
```

Pha 2: hash xác nhận

```text
với mỗi group cùng size:
    groupBy(SHA-256)
    nếu group hash có nhiều hơn 1 file:
        đó là duplicate group thật
```

### Lý do dùng size trước hash

Hash toàn bộ file là thao tác tốn I/O và CPU, đặc biệt với file lớn. Group theo size là pre-filter rất rẻ. Hai file khác size chắc chắn không thể identical byte-for-byte, nên không cần hash. Chỉ những file cùng size mới đi vào SHA-256.

### Chính sách giữ file

Trong mỗi duplicate group, file được sort theo `lastModified` giảm dần. File mới nhất được đánh dấu `keep = true`, các file còn lại là bản sao có thể xóa.

### Độ phức tạp

Giả sử có `n` file và tổng dung lượng các file cần hash là `B`:

- Thu thập file: `O(n)`.
- Group theo size: `O(n)`.
- Hash: `O(B_candidate)`, chỉ tính các group cùng size.
- Sort group nhỏ theo lastModified: tổng xấp xỉ `O(n log n)` trong trường hợp xấu.

## 9.5 Squeezer

### Mục tiêu

Giảm dung lượng ảnh JPEG/PNG bằng cách nén lại ảnh, giữ metadata quan trọng cho JPEG.

### Class chính

- `ImageSqueezer`
- `SqueezeResult`
- `SqueezerViewModel`
- `SqueezerScreen`

### Tìm ảnh

`findImages(scope)` xử lý theo scope:

| Scope | Cách tìm |
|---|---|
| `FullDevice` | Walk root bằng File API, lọc extension `jpg`, `jpeg`, `png`. |
| `LimitedMedia` | Query MediaStore theo `MediaStore.Images.Media.EXTERNAL_CONTENT_URI`, sort size giảm dần. Nếu rỗng thì fallback file walk. |
| `SafTree` | Hiện tại trả về empty list, dành cho extension DocumentFile sau này. |

Kết quả giới hạn 200 ảnh lớn nhất để tránh UI quá tải và tránh scan quá lâu.

### Nén ảnh

Quy trình `squeezeOne(file, quality)`:

1. Kiểm tra file tồn tại và length > 0.
2. Decode bounds bằng `BitmapFactory.Options.inJustDecodeBounds`.
3. Tính `inSampleSize` để giới hạn chiều ảnh tối đa `4096`.
4. Decode bitmap thật với sample size.
5. Tạo file tạm `<name>.cleanmax.tmp`.
6. Chọn format:
   - PNG nếu extension là `png`.
   - JPEG cho `jpg/jpeg`.
7. `bitmap.compress(format, quality, output)`.
8. Nếu JPEG, copy EXIF quan trọng từ ảnh gốc sang ảnh tạm.
9. Chỉ replace ảnh gốc nếu file tạm nhỏ hơn ảnh gốc.
10. Nếu không nhỏ hơn, xóa file tạm và trả về result không thay thế.

### Preserve EXIF

Các tag được copy:

- DateTime
- DateTimeOriginal
- Make
- Model
- Orientation
- GPS latitude/longitude

Điều này tránh mất thông tin xoay ảnh, thời gian chụp và tọa độ với JPEG.

### Điểm an toàn

- Không replace nếu ảnh nén lớn hơn ảnh gốc.
- Dùng file tạm trước khi move để tránh ghi hỏng file gốc.
- Clamp quality trong khoảng 35 đến 95.
- Log số ảnh nén thành công và số byte tiết kiệm.

## 9.6 Scheduler

### Mục tiêu

Cho phép user bật scan định kỳ để app tự kiểm tra file rác trong nền theo điều kiện pin/sạc.

### Class chính

- `SchedulerRepository`
- `CleanMaxScanWorker`
- `ScheduleConfigDao`
- `SchedulerViewModel`

### Cấu hình

`ScheduleConfig` gồm:

- `enabled`
- `intervalHours`
- `requiresCharging`
- `requiresBatteryNotLow`

### WorkManager

`SchedulerRepository.schedule(config)` tạo `PeriodicWorkRequestBuilder<CleanMaxScanWorker>`:

- Interval tối thiểu được clamp `coerceAtLeast(1)`.
- Required network: `NOT_REQUIRED`.
- Constraints:
  - `setRequiresCharging(config.requiresCharging)`
  - `setRequiresBatteryNotLow(config.requiresBatteryNotLow)`
- Enqueue bằng `enqueueUniquePeriodicWork` với name `cleanmax-scheduled-scan` và policy `UPDATE`.

### Worker

`CleanMaxScanWorker` hiện là scan-only:

1. Lấy singleton `CleanMaxDatabase`.
2. Seed rule nếu cần.
3. Tạo `OperationLogger`.
4. Tạo `SystemCleaner`.
5. Scan thư mục Downloads.
6. Ghi log `SCHEDULED_SCAN`.
7. Gửi notification nếu có quyền.

Worker không tự xóa file để tránh hành động nguy hiểm trong nền. Đây là thiết kế an toàn: background job chỉ phát hiện và thông báo, user mở app để xác nhận.

## 9.7 Dashboard và recent logs

Dashboard là trung tâm quan sát:

- Hiển thị trạng thái storage access.
- Hiển thị dung lượng từ log gần nhất của từng feature.
- Điều hướng tới Permission Center, Scheduler, AppCleaner/Hibernator.
- Trong debug build, hiển thị panel Developer data.

`DashboardViewModel` combine 3 flow:

```text
StorageAccessRepository.permissionState
OperationLogger.observeRecent(8)
actionMessage
```

Kết quả là `DashboardUiState` dùng trực tiếp bởi Compose.

## 9.8 AppCleaner và Hibernator

Trong bản kế hoạch, AppCleaner/Hibernator là hướng tối ưu app cache, RAM và pin. Bản hiện tại triển khai mức extension/demo:

- Mở App Info để user thao tác thủ công.
- Mở Usage Access để user cấp quyền thống kê sử dụng.
- Mở Battery Optimization để user cấu hình hạn chế nền.

Lý do chưa tự động hóa hoàn toàn:

- Xóa cache app khác bị Android hạn chế mạnh.
- Accessibility automation cần thiết kế policy và consent rõ ràng.
- Force-stop/hibernate app khác có thể ảnh hưởng trải nghiệm và vi phạm policy nếu tự động.

## 10. Thiết kế UI/UX

### 10.1 Triết lý UI

CleanMax là utility app, không phải landing page. Vì vậy UI ưu tiên:

- Thao tác trực tiếp ngay từ dashboard.
- Ít chữ giải thích dài trong màn chính.
- Trạng thái quyền rõ ràng.
- Button action nổi bật.
- Card 8dp radius hoặc nhỏ hơn theo style hiện đại, gọn và scan được.
- Không bắt user nhập path phức tạp.

### 10.2 Navigation

Bottom navigation gồm 5 công cụ thường dùng:

```text
Home | Analyzer | Cleaner | Duplicate | Squeezer
```

Icon được phân biệt:

- Home: nhà.
- Analyzer: kính lúp.
- Cleaner: thùng rác.
- Duplicate: copy/layers.
- Squeezer: ảnh.

### 10.3 Permission UX

Thay vì hiển thị `/storage/emulated/0`, UI dùng label:

- `Full device scan`
- `Folder access ready`
- `Limited media scan`
- `Enable full scan`

Điều này giảm cognitive load cho người dùng phổ thông. Raw path vẫn có thể tồn tại nội bộ trong `SettingsRepository` hoặc `StorageScope`, nhưng không xuất hiện ở màn chính.

### 10.4 Confirm trước khi destructive action

Các thao tác xóa/nén có confirm:

- Analyzer: confirm số mục và tổng dung lượng.
- Cleaner: confirm danh sách/rác cần xóa.
- Duplicate: confirm group duplicate và reclaimable bytes.
- Squeezer: chỉ replace nếu file mới nhỏ hơn.

## 11. Cơ chế demo data trong môi trường phát triển

### 11.1 Vấn đề

Emulator thường không có đủ dữ liệu thật để test cleaner. Nếu không có file `.log`, `.tmp`, duplicate hoặc ảnh lớn, app sẽ scan ra 0 B, khó chứng minh chức năng.

### 11.2 Giải pháp

Tạo module `feature-devtools` chứa `FileDemoDataSeeder`.

Trong `app/build.gradle.kts`:

```kotlin
debugImplementation(project(":feature-devtools"))
```

Debug source set binding:

```kotlin
fun provideDemoDataSeeder(): DemoDataSeeder = FileDemoDataSeeder()
```

Release source set binding:

```kotlin
fun provideDemoDataSeeder(): DemoDataSeeder = NoOpDemoDataSeeder()
```

### 11.3 Dữ liệu được seed

Seeder tạo dữ liệu dưới:

```text
/storage/emulated/0/CleanMaxDump
```

Cấu trúc:

```text
CleanMaxDump
├── Logs/app-debug.log
├── Temp/session.tmp
├── Temp/old.temp
├── Temp/config.bak
├── AppA/cache/blob-cache.bin
├── AppB/.thumbnails/thumb-001.bin
├── thumbnail-cache/thumb-002.bin
├── EmptyFolder
├── Large/video-cache.tmp
├── Duplicates/report-a.txt
├── Duplicates/report-b-copy.txt
├── Duplicates/report-c-copy.txt
└── Pictures
    ├── cleanmax-large.jpg
    └── cleanmax-large.png
```

### 11.4 Vì sao module hóa devtools

Module hóa giúp:

- Debug APK có nút `Feed demo data`.
- Release APK không chứa implementation seed thật.
- Dễ xóa module khi chuyển production.
- Tránh người dùng cuối nhìn thấy data generator.

Đã kiểm tra release APK không chứa chuỗi `Feed demo data`, `CleanMaxDump`, `FileDemoDataSeeder` hoặc package `feature.devtools`.

## 12. Build, đóng gói và release

### 12.1 Build debug

Command:

```powershell
.\gradlew.bat :app:assembleDebug --console=plain
```

APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### 12.2 Build release

Command:

```powershell
.\gradlew.bat :app:assembleRelease --console=plain
```

APK hiện tại:

```text
app/build/outputs/apk/release/app-release-unsigned.apk
```

### 12.3 R8 và shrink resources

Trong `app/build.gradle.kts`:

```kotlin
release {
    isMinifyEnabled = true
    isShrinkResources = true
    proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
}
```

Điều này giúp:

- Loại bỏ code không dùng.
- Giảm kích thước APK.
- R8 có thể loại bỏ nhánh `BuildConfig.DEBUG` trong release.

### 12.4 Signing

Release APK hiện là unsigned vì chưa cấu hình keystore trong repo. Với production sideload, cần ký APK bằng keystore ngoài repo:

```powershell
apksigner sign --ks path\to\release.jks app-release-unsigned.apk
```

Keystore không nên commit vào repository.

## 13. Kiểm thử và đánh giá

### 13.1 Unit tests hiện có

| Test | Mục đích |
|---|---|
| `FileSizeFormatterTest` | Kiểm tra format bytes/KB. |
| `SystemCleanerTest` | Kiểm tra match log rule, empty directory, ignore unmatched file. |
| `DuplicateFinderTest` | Kiểm tra group duplicate bằng nội dung giống nhau. |

Command:

```powershell
.\gradlew.bat test --console=plain
```

### 13.2 Build verification

Đã verify:

```powershell
.\gradlew.bat :app:assembleDebug :app:assembleRelease --console=plain
```

Kết quả: build thành công.

### 13.3 Release verification

Các check nên chạy:

```powershell
jar tf app\build\outputs\apk\release\app-release-unsigned.apk |
  Select-String -Pattern "devtools|FileDemoDataSeeder|CleanMaxDump|DemoData|Feed demo data"

Select-String -Path app\build\outputs\apk\release\app-release-unsigned.apk `
  -Pattern "Feed demo data","CleanMaxDump","FileDemoDataSeeder","feature.devtools" `
  -SimpleMatch
```

Kỳ vọng: không có output.

### 13.4 Manual test flow trong emulator

1. Cài debug APK.
2. Mở app lần đầu.
3. Cấp quyền full scan hoặc chọn limited mode.
4. Trên Dashboard bấm `Feed demo data`.
5. Chạy Analyzer: phải thấy dữ liệu khác 0 B.
6. Chạy Cleaner: phải thấy `.log`, `.tmp`, `.temp`, `.bak`, cache, thumbnail và empty folder.
7. Chạy Duplicate: phải thấy group gồm 3 file `report-*`.
8. Chạy Squeezer: phải thấy ảnh JPEG/PNG demo.
9. Bấm `Clear demo data`, scan lại để xác nhận dữ liệu demo đã mất.

### 13.5 Tiêu chí đánh giá chức năng

| Chức năng | Tiêu chí đạt |
|---|---|
| Onboarding | Fresh install hiện dialog quyền trước khi user thao tác scan. |
| Analyzer | Scan shared storage, sort item theo size giảm dần. |
| Cleaner | Match đúng rule, xóa sau confirm, ghi log. |
| Duplicate | Chỉ group file trùng nội dung thật, không chỉ trùng tên. |
| Squeezer | Chỉ replace nếu file nén nhỏ hơn, không mất EXIF quan trọng của JPEG. |
| Scheduler | Lưu config, enqueue unique periodic work, gửi notification khi có quyền. |
| Release | Không chứa debug data seeder. |

## 14. An toàn dữ liệu và bảo mật

### 14.1 Nguyên tắc an toàn

CleanMax áp dụng các nguyên tắc:

- Không xóa tự động trong background.
- Không xóa trước khi user xác nhận.
- Không quét private app data nếu Android không cho phép.
- Không hiển thị raw path phức tạp cho user phổ thông.
- Không đưa dev-only code vào release APK.
- Log thao tác để user và developer kiểm tra lại.

### 14.2 Rủi ro và biện pháp giảm thiểu

| Rủi ro | Biện pháp |
|---|---|
| Xóa nhầm file quan trọng | Confirm dialog, risk level, chỉ xóa item user chọn. |
| App crash khi thiếu quyền | `StoragePermissionState` disable action hoặc limited mode. |
| Scan lâu trên storage lớn | Coroutine IO, giới hạn Squeezer 200 ảnh, future work thêm pagination/cancel UI. |
| Release chứa code dev | Tách `feature-devtools`, release no-op binding, R8 verify. |
| Android/data bị chặn | Log trạng thái restricted thay vì crash. |
| Nén ảnh làm tăng size | Chỉ replace nếu temp file nhỏ hơn ảnh gốc. |

### 14.3 Vấn đề Play Store

Ứng dụng mục tiêu hiện là APK sideload, không phải Play Store. Nếu đưa lên Play Store, quyền `MANAGE_EXTERNAL_STORAGE` cần được giải trình theo policy All files access. Với cleaner/file manager, cần chứng minh quyền này là core functionality và cung cấp privacy disclosure rõ ràng.

## 15. Hạn chế hiện tại

### 15.1 SAF chưa full implementation

`StorageScope.SafTree` hiện được lưu và phản ánh trạng thái quyền, nhưng nhiều feature chưa scan/xóa bằng `DocumentFile`. Đây là điểm cần làm nếu muốn hỗ trợ folder picker đầy đủ trên Android bị hạn chế File API.

### 15.2 CorpseFinder phụ thuộc khả năng đọc Android/data

Một số thiết bị/phiên bản Android hạn chế truy cập `Android/data`, kể cả với File API. Module hiện xử lý bằng cách trả empty/log fail khi scope không hỗ trợ. Để production mạnh hơn, cần thêm SAF flow cho `Android/data` hoặc giải pháp Shizuku/root nếu được user chủ động bật.

### 15.3 Rule database còn nhỏ

`CleanupRule` và `ClutterRule` hiện là seed demo. Production cần:

- Rule versioning.
- Rule update mechanism.
- Test set lớn hơn.
- Whitelist/blacklist do user tùy chỉnh.

### 15.4 Chưa có benchmark hiệu năng

Hiện chưa có benchmark trên storage thật lớn. Cần đo:

- Thời gian scan theo số file.
- Bộ nhớ sử dụng khi scan.
- Tốc độ hash duplicate.
- Tốc độ nén ảnh theo kích thước ảnh.

### 15.5 Release signing chưa hoàn tất

APK release build được tạo nhưng còn unsigned. Cần bổ sung quy trình signing bằng keystore ngoài repo trước khi phân phối.

## 16. Hướng phát triển

### 16.1 SAF DocumentFile gateway

Mở rộng `FileGateway` thành nhiều implementation:

```text
FileGateway
├── StandardFileGateway
├── SafFileGateway
└── PrivilegedFileGateway
```

`SafFileGateway` dùng `DocumentFile` để scan/xóa tree URI đã cấp quyền. Khi đó `StorageScope.SafTree` sẽ được hỗ trợ thật sự.

### 16.2 Quarantine/trash trước khi xóa vĩnh viễn

Với file rủi ro cao, có thể move vào thư mục quarantine:

```text
/storage/emulated/0/.CleanMaxTrash/<timestamp>/
```

Sau một số ngày hoặc khi user xác nhận, app mới xóa vĩnh viễn.

### 16.3 Incremental scan

Để tránh scan toàn bộ storage mỗi lần:

- Lưu snapshot file path, size, lastModified.
- Chỉ hash lại file thay đổi.
- Dùng MediaStore date modified cho media.
- Dùng paging trong UI để render danh sách lớn.

### 16.4 ClutterDB thực tế

Mở rộng `clutter_rules` thành database versioned:

- Nhiều package phổ biến.
- Pattern nhiều đường dẫn cho mỗi app.
- Risk score theo loại dữ liệu.
- User feedback để cập nhật rule.

### 16.5 AppCleaner/Hibernator nâng cao

Có thể bổ sung:

- UsageStatsManager để gợi ý app ít dùng.
- Shortcut tới app-specific storage settings.
- Accessibility Service tùy chọn với consent rõ ràng.
- Shizuku integration cho user nâng cao.

### 16.6 Test automation

Nên bổ sung:

- Instrumented tests cho permission flow.
- UI tests Compose cho navigation.
- Fake file system tests cho scan.
- Benchmark tests cho duplicate hashing.
- Screenshot tests cho responsive UI.

## 17. Kết luận

CleanMax đã hiện thực hóa một Android Cleaner có cấu trúc module rõ ràng, phù hợp với ràng buộc Android hiện đại và đủ khả năng demo các luồng chính: phân tích dung lượng, phát hiện file rác, tìm file trùng lặp, nén ảnh, lập lịch scan và ghi log. Điểm mạnh của dự án nằm ở cách tách core infrastructure khỏi feature module, dùng `StorageScope` để mô hình hóa quyền truy cập, và tách dev-only data seeding khỏi release APK.

So với bản kế hoạch ban đầu, phiên bản hiện tại tập trung vào các chức năng khả thi với quyền của app thông thường và APK sideload. Các phần cần quyền đặc biệt như root, Shizuku, Accessibility automation hoặc scan private app data được ghi nhận là hướng mở rộng thay vì triển khai vội. Đây là lựa chọn hợp lý về mặt an toàn dữ liệu, độ ổn định và tính trung thực kỹ thuật.

Với các bước tiếp theo như SAF gateway đầy đủ, quarantine delete, rule database lớn hơn, benchmark hiệu năng và release signing, CleanMax có thể phát triển từ demo cuối kỳ thành một ứng dụng utility thực tế hơn.

## 18. Phụ lục

### 18.1 File quan trọng

| File | Vai trò |
|---|---|
| `app/src/main/java/com/cleanmax/MainActivity.kt` | Entry point Compose, navigation, bottom bar. |
| `app/src/main/java/com/cleanmax/ui/PermissionGate.kt` | First-run permission onboarding. |
| `app/src/main/java/com/cleanmax/ui/screens/*Screen.kt` | Các màn UI Compose. |
| `app/src/main/java/com/cleanmax/viewmodel/*ViewModel.kt` | State management, gọi feature service. |
| `app/src/main/java/com/cleanmax/di/AppModule.kt` | Hilt bindings. |
| `core/src/main/java/com/cleanmax/core/model/StorageScope.kt` | Model scope và permission state. |
| `core/src/main/java/com/cleanmax/core/settings/StorageAccessRepository.kt` | Kiểm tra quyền và trả default scope. |
| `core/src/main/java/com/cleanmax/core/db/*` | Room database, DAO, entity. |
| `feature-analyzer/.../StorageAnalyzer.kt` | Analyzer. |
| `feature-cleaner/.../SystemCleaner.kt` | Cleaner rule engine. |
| `feature-cleaner/.../CorpseFinder.kt` | Corpse detection. |
| `feature-duplicate/.../DuplicateFinder.kt` | Duplicate detection. |
| `feature-squeezer/.../ImageSqueezer.kt` | Image compression. |
| `feature-scheduler/.../CleanMaxScanWorker.kt` | WorkManager worker. |
| `feature-devtools/.../FileDemoDataSeeder.kt` | Debug-only demo data. |

### 18.2 Build commands

```powershell
cd D:\Ducsssanh\TTTN\CleanMax

.\gradlew.bat test --console=plain
.\gradlew.bat :app:assembleDebug --console=plain
.\gradlew.bat :app:assembleRelease --console=plain
```

### 18.3 ADB install debug APK

```powershell
adb devices
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

### 18.4 Manual demo checklist

```text
[ ] Fresh install debug APK
[ ] First-run PermissionGate xuất hiện
[ ] Cấp full scan hoặc limited media
[ ] Dashboard không hiển thị raw path
[ ] Bấm Feed demo data
[ ] Analyzer tìm thấy dữ liệu
[ ] Cleaner tìm thấy log/tmp/cache/thumbnail/empty folder
[ ] Duplicate tìm thấy 3 report files giống nhau
[ ] Squeezer tìm thấy ảnh demo
[ ] Clear demo data xóa sạch dữ liệu demo
[ ] Release APK không có devtools strings/classes
```

### 18.5 Pseudocode tổng hợp luồng scan

```text
User taps Scan
  └── ViewModel checks permission state
      ├── if cannot scan: show action message
      └── else:
          └── scope = StorageAccessRepository.defaultScope()
              └── feature.scan(scope)
                  ├── File API / MediaStore / future SAF
                  ├── build domain result
                  ├── OperationLogger.log(...)
                  └── ViewModel updates StateFlow
                      └── Compose recomposes UI
```

## 19. Tài liệu tham khảo

1. Android Developers: Request app permissions.  
   https://developer.android.com/training/permissions/requesting

2. Android Developers: Manage all files on a storage device.  
   https://developer.android.com/training/data-storage/manage-all-files

3. Android Developers: WorkManager.  
   https://developer.android.com/topic/libraries/architecture/workmanager

4. Android Developers: Room persistence library.  
   https://developer.android.com/training/data-storage/room

5. Android Developers: Jetpack Compose.  
   https://developer.android.com/compose

6. Android Developers: Hilt dependency injection.  
   https://developer.android.com/training/dependency-injection/hilt-android

7. Android Developers: Storage Access Framework.  
   https://developer.android.com/guide/topics/providers/document-provider

8. Tài liệu kế hoạch ban đầu: `Android_Cleaner_Application_Plan.pdf`.
