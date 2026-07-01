# CleanMax

CleanMax la Android cleaner demo cho bai tap cuoi mon, viet bang Kotlin va Jetpack Compose.

## Feature da co

- Dashboard voi log scan/don/nen gan nhat.
- Permission Center: runtime media permission, all-files settings, SAF tree picker, an raw storage path khoi UI.
- Analyzer: quet cay thu muc va sap xep file/thu muc theo dung luong.
- SystemCleaner: nhan dien `.log`, `.tmp`, cache folder, thumbnail, empty folder; preview va confirm truoc khi xoa.
- CorpseFinder demo: so sanh folder `Android/data` va `Android/media` voi package dang cai, gan risk level tu ClutterDB mau.
- Deduplicator: group theo size, xac nhan trung bang SHA-256, mac dinh giu file moi nhat.
- Squeezer: tim JPEG/PNG, nen batch theo quality, giu mot so EXIF JPEG, chi replace neu file moi nho hon.
- Scheduler: WorkManager periodic scan-only, rang buoc charging/battery-not-low, notification ket qua.
- AppCleaner/Hibernator optional: man hinh dieu huong toi App Info, Usage Access, Battery Optimization.

## Build

Project dung Android Gradle Plugin 8.13.1 va Gradle wrapper 8.13.

```bash
./gradlew test
./gradlew assembleDebug
```

APK debug:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Demo flow

1. Cai APK debug len may/emulator.
2. Mo Permission Center, cap media permission, mo all-files settings neu may cho phep.
3. Lan dau mo app, di qua permission onboarding va cap full storage access neu may cho phep.
4. Trong debug APK, bam `Feed demo data` tren Dashboard de tao du lieu test trong shared storage.
5. Chay Analyzer, Cleaner, Duplicate, Squeezer.
6. Bam `Clear demo data` khi muon xoa bo data test.
7. Bat Scheduler de demo WorkManager scan-only.

Release APK khong chua UI/code seed demo data. App se quet shared storage mac dinh khi co quyen; cac vung bi Android han che se duoc bao la limited/restricted thay vi yeu cau nguoi dung nhap duong dan.

Moi thao tac xoa/nen deu co preview/confirm va ghi OperationLog vao Room database.
