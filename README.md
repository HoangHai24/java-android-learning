# Video Viewer (Android, Java)

Ứng dụng demo: **Home** (danh mục + hàng cuộn ngang), **Drawer** (menu trái), **Channel** (lưới 4 cột), **Listing** (lưới 2 cột theo danh mục), **Player** (HLS bằng **Media3 ExoPlayer** + thanh điều khiển), **Bottom navigation** (Home / Channel).

## Kiến trúc (MVVM + Clean)

| Layer | Package | Vai trò |
|-------|---------|---------|
| **Domain** | `domain.model`, `domain.repository`, `domain.usecase` | Entity, interface repository, use case |
| **Data** | `data.datasource`, `data.repository` | Nguồn giả lập + `ContentRepositoryImpl` |
| **Presentation** | `presentation.*` | `Fragment` + `ViewModel` + adapter |
| **DI** | `di.AppContainer`, `VideoViewerApplication` | Composition root đơn giản (thay Hilt sau) |

Điều hướng: **Navigation Component** + **Safe Args**. Host: `MainActivity` (`DrawerLayout`, `Toolbar`, `BottomNavigationView`).

## Tài liệu học (tiếng Việt)

| File | Nội dung |
|------|----------|
| [docs/TAI_LIEU_JAVA.md](docs/TAI_LIEU_JAVA.md) | Java cho người quen JavaScript |
| [docs/TAI_LIEU_ANDROID.md](docs/TAI_LIEU_ANDROID.md) | Android: Activity, UI, Gradle |
| [docs/TAI_LIEU_MVVM_CLEAN.md](docs/TAI_LIEU_MVVM_CLEAN.md) | MVVM + Clean Architecture giải thích theo từng file thực tế |

## Chạy project

1. Mở thư mục này bằng **Android Studio**.
2. Chờ Gradle sync (plugin **Safe Args** sinh `*Directions` / `*Args`), chọn thiết bị ảo hoặc máy thật.
3. Run (▶).

Cần **mạng** để phát các luồng HLS demo.
