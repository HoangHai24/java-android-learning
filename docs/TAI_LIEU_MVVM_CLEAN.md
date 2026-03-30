# MVVM + Clean Architecture trong ứng dụng Video Viewer

> Tài liệu này giải thích **từng lớp, từng file** của project. Đọc song song với mã nguồn trong `app/src/main/java/com/example/videoviewer/`.

---

## 1. Tại sao cần kiến trúc?

Khi mới chuyển từ JavaScript, bạn quen viết mọi logic vào một file (component/page). Với Android Java, cách đó dẫn đến:

- **Activity/Fragment "béo"**: xử lý mạng, business logic, và hiển thị lẫn lộn.
- **Khó test**: không mock được API hay database.
- **Khó mở rộng**: đổi nguồn dữ liệu (giả → API thật) phải sửa khắp nơi.

**MVVM + Clean Architecture** chia project thành 3 lớp tách biệt hoàn toàn:

```
┌─────────────────────────────────────────────────────┐
│              PRESENTATION (MVVM)                    │
│  Fragment (View)  →  ViewModel  →  UseCase          │
└──────────────────────────────┬──────────────────────┘
                               │ chỉ gọi interface domain
┌──────────────────────────────▼──────────────────────┐
│                   DOMAIN (Clean Core)                │
│  Model  ·  Repository (interface)  ·  UseCase        │
└──────────────────────────────┬──────────────────────┘
                               │ implement interface
┌──────────────────────────────▼──────────────────────┐
│                   DATA                               │
│  RepositoryImpl  ·  DataSource (Fake / API / Room)   │
└─────────────────────────────────────────────────────┘
```

**Quy tắc phụ thuộc (Dependency Rule):** mũi tên chỉ đi **từ ngoài vào trong**. Domain không phụ thuộc Data hay Presentation. Presentation không biết Data tồn tại.

---

## 2. Cấu trúc package trong project

```
com.example.videoviewer/
│
├── domain/                         ← DOMAIN (business logic thuần Java)
│   ├── model/
│   │   ├── Category.java
│   │   ├── ContentItem.java
│   │   ├── Channel.java
│   │   └── HomeSection.java
│   ├── repository/
│   │   └── ContentRepository.java  ← interface
│   └── usecase/
│       ├── GetHomeSectionsUseCase.java
│       ├── GetChannelsUseCase.java
│       └── GetItemsByCategoryUseCase.java
│
├── data/                           ← DATA (nguồn dữ liệu, thay được)
│   ├── datasource/
│   │   └── FakeContentLocalDataSource.java
│   └── repository/
│       └── ContentRepositoryImpl.java
│
├── presentation/                   ← PRESENTATION (MVVM)
│   ├── home/
│   │   ├── HomeFragment.java       ← View
│   │   ├── HomeViewModel.java      ← ViewModel
│   │   ├── HomeSectionAdapter.java
│   │   └── ContentRowAdapter.java
│   ├── channel/
│   │   ├── ChannelFragment.java
│   │   ├── ChannelViewModel.java
│   │   └── ChannelAdapter.java
│   ├── listing/
│   │   ├── ListingGridFragment.java
│   │   ├── ListingViewModel.java
│   │   └── ListingGridAdapter.java
│   ├── player/
│   │   └── PlayerFragment.java
│   └── common/
│       └── ViewModelFactory.java
│
├── di/
│   └── AppContainer.java           ← Composition Root (thay Hilt)
│
├── VideoViewerApplication.java     ← Application, giữ AppContainer
└── MainActivity.java               ← host Activity (Drawer, Nav, BottomNav)
```

---

## 3. Lớp Domain — "trái tim" không biết gì về Android

### 3.1. Model

Các class dữ liệu **thuần Java**, không import bất kỳ lớp Android nào:

```java
// domain/model/ContentItem.java
public final class ContentItem {
    private final String id;
    private final String title;
    private final String categoryId;
    private final String hlsUrl;
    // constructor + getter
}
```

- `final` trên class → không kế thừa (immutable design).
- `final` trên field → không gán lại → dữ liệu chỉ đọc sau khi tạo.
- **Không có `@Entity`, `@SerializedName`** — không phụ thuộc Room hay Gson. Đây là điểm mạnh của Clean Architecture: model domain "sạch".

`HomeSection` là **aggregate** gộp `Category` + danh sách `ContentItem` — đây là dữ liệu trả về sẵn sàng cho UI để tránh Fragment tự ghép.

### 3.2. Repository Interface

```java
// domain/repository/ContentRepository.java
public interface ContentRepository {
    List<HomeSection> getHomeSections();
    List<Channel> getChannels();
    List<ContentItem> getItemsByCategoryId(String categoryId);
}
```

- Domain **khai báo** cổng lấy dữ liệu bằng `interface`.
- Domain **không biết** ai implement nó (Fake, API, Room).
- Đây là **Dependency Inversion Principle (DIP)** — lớp cao (Domain) không phụ thuộc lớp thấp (Data), mà cả hai phụ thuộc *abstraction* (interface).

### 3.3. Use Case

```java
// domain/usecase/GetHomeSectionsUseCase.java
public final class GetHomeSectionsUseCase {
    private final ContentRepository repository;

    public GetHomeSectionsUseCase(ContentRepository repository) {
        this.repository = repository;
    }

    public List<HomeSection> execute() {
        return repository.getHomeSections();
    }
}
```

Mỗi use case = **một tác vụ nghiệp vụ cụ thể**. Hiện `execute()` chỉ gọi thẳng repository, nhưng khi mở rộng bạn có thể thêm:
- Lọc nội dung theo quyền người dùng.
- Sắp xếp theo thứ tự ưu tiên.
- Cache trong bộ nhớ.

Tất cả logic đó nằm **trong use case**, không làm bẩn ViewModel.

> **So sánh JS:** Use case ≈ service function trong Angular, hoặc Redux thunk/saga — logic nghiệp vụ tách khỏi UI.

---

## 4. Lớp Data — nguồn dữ liệu có thể thay thế

### 4.1. FakeContentLocalDataSource

```java
// data/datasource/FakeContentLocalDataSource.java
public final class FakeContentLocalDataSource {
    // Seed cứng trong bộ nhớ — thay bằng Retrofit/Room sau
    public List<HomeSection> getHomeSections() { ... }
    public List<Channel> getChannels() { ... }
    public List<ContentItem> getItemsByCategoryId(String categoryId) { ... }
}
```

Trong thực tế bạn có thể có nhiều data source:
- `RemoteDataSource` — gọi REST API (Retrofit).
- `LocalDataSource` — đọc Room database.
- `FakeDataSource` — dùng khi test.

### 4.2. ContentRepositoryImpl

```java
// data/repository/ContentRepositoryImpl.java
public final class ContentRepositoryImpl implements ContentRepository {
    private final FakeContentLocalDataSource localDataSource;

    public List<HomeSection> getHomeSections() {
        return localDataSource.getHomeSections();
    }
    // ...
}
```

- `implements ContentRepository` → Data **lấp đầy** hợp đồng Domain khai báo.
- Nếu mai bạn thêm API thật, chỉ đổi `ContentRepositoryImpl` (hoặc tạo `ContentRepositoryNetworkImpl`) rồi wire lại trong `AppContainer` — **không đụng tới Domain hay Presentation**.

> **So sánh JS:** `ContentRepositoryImpl` ≈ `apiService.js` (fetch wrapper), `ContentRepository` interface ≈ TypeScript `interface ApiService`.

---

## 5. Lớp Presentation — MVVM

### 5.1. ViewModel

```java
// presentation/home/HomeViewModel.java
public class HomeViewModel extends ViewModel {
    private final GetHomeSectionsUseCase getHomeSectionsUseCase;
    private final MutableLiveData<List<HomeSection>> sections = new MutableLiveData<>();

    public HomeViewModel(GetHomeSectionsUseCase getHomeSectionsUseCase) {
        this.getHomeSectionsUseCase = getHomeSectionsUseCase;
        load();
    }

    private void load() {
        sections.setValue(getHomeSectionsUseCase.execute());
    }

    public LiveData<List<HomeSection>> getSections() {
        return sections; // chỉ đọc
    }
}
```

ViewModel đóng vai trò:
- **Gọi Use Case** để lấy dữ liệu.
- **Giữ trạng thái** bằng `LiveData` — sống qua rotation (xoay màn hình).
- **Không giữ tham chiếu** tới `Fragment`/`Context` → không rò rỉ bộ nhớ.

`MutableLiveData` là private — bên ngoài chỉ thấy `LiveData` (chỉ đọc), tránh Fragment tự ý cập nhật dữ liệu.

> **So sánh JS:** ViewModel ≈ React component state + Redux slice, nhưng không biết UI cụ thể là gì.

#### ViewModel đặc biệt: ListingViewModel (nhận tham số)

```java
// presentation/listing/ListingViewModel.java
public class ListingViewModel extends ViewModel {
    public ListingViewModel(GetItemsByCategoryUseCase useCase, String categoryId) {
        this.getItemsByCategoryUseCase = useCase;
        this.categoryId = categoryId; // tham số từ navigation
        load();
    }
}
```

`ListingViewModel` cần `categoryId` từ navigation args → phải dùng factory riêng trong `ListingGridFragment` thay vì `ViewModelFactory` chung.

### 5.2. Fragment (View)

Fragment đóng đúng **một vai**: quan sát ViewModel và render UI.

```java
// presentation/home/HomeFragment.java — onViewCreated
HomeViewModel viewModel =
    new ViewModelProvider(this, new ViewModelFactory(container))
        .get(HomeViewModel.class);

// Quan sát LiveData → cập nhật adapter khi data thay đổi
viewModel.getSections().observe(getViewLifecycleOwner(), adapter::submitList);
```

Fragment **không** gọi use case, **không** biết FakeDataSource hay API. Fragment chỉ:
1. Lấy ViewModel.
2. `observe` LiveData → cập nhật adapter.
3. Xử lý sự kiện người dùng (click) → điều hướng.

**`getViewLifecycleOwner()`** (không phải `this`): lifecycle của view, ngắn hơn lifecycle của fragment — tránh observer zombie khi fragment quay lại từ back stack.

```java
// Điều hướng khi click tiêu đề danh mục
public void onCategoryTitleClick(Category category) {
    Navigation.findNavController(view).navigate(
        HomeFragmentDirections.actionHomeFragmentToListingGridFragment(
            category.getId(), category.getTitle()));
}
```

Safe Args sinh `HomeFragmentDirections` — type-safe navigation, thay thế bundle thủ công.

### 5.3. Adapter

Adapter không phải MVVM stricto sensu nhưng là phần *View layer*:

- `HomeSectionAdapter` — danh sách dọc, mỗi hàng là `HomeSection`.
- `ContentRowAdapter` — hàng ngang trong mỗi section.
- `ChannelAdapter` — lưới 4 cột kênh TV.
- `ListingGridAdapter` — lưới 2 cột listing.

Mỗi adapter nhận một **Listener interface** → callback tới Fragment → Fragment điều hướng. Adapter không import `NavController`.

---

## 6. Dependency Injection thủ công (AppContainer)

```java
// di/AppContainer.java
public final class AppContainer {
    public AppContainer() {
        ContentRepository repository =
            new ContentRepositoryImpl(new FakeContentLocalDataSource());

        this.getHomeSectionsUseCase = new GetHomeSectionsUseCase(repository);
        this.getChannelsUseCase     = new GetChannelsUseCase(repository);
        this.getItemsByCategoryUseCase = new GetItemsByCategoryUseCase(repository);
    }
}
```

`AppContainer` là **Composition Root** — nơi duy nhất biết `FakeContentLocalDataSource` tồn tại và nối mọi thứ lại. Fragment không `new` repository hay use case — nhận từ `AppContainer`.

```java
// VideoViewerApplication.java
public class VideoViewerApplication extends Application {
    private AppContainer appContainer;

    @Override
    public void onCreate() {
        super.onCreate();
        appContainer = new AppContainer(); // singleton trong process
    }
}
```

`Application.onCreate()` chạy một lần → `appContainer` sống cùng process. Fragment lấy nó qua `(VideoViewerApplication) requireActivity().getApplication()`.

> **Thay thế Hilt:** khi cần tiêm phụ thuộc tự động, thêm plugin Hilt và dùng `@HiltViewModel`, `@Inject`. Logic trên không đổi, chỉ bỏ `AppContainer` và `ViewModelFactory` thủ công.

---

## 7. ViewModelFactory

```java
// presentation/common/ViewModelFactory.java
public final class ViewModelFactory implements ViewModelProvider.Factory {
    @Override
    public <T extends ViewModel> T create(Class<T> modelClass) {
        if (modelClass == HomeViewModel.class)
            return (T) new HomeViewModel(container.getGetHomeSectionsUseCase());
        if (modelClass == ChannelViewModel.class)
            return (T) new ChannelViewModel(container.getGetChannelsUseCase());
        throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
    }
}
```

`ViewModel` cần tham số (use case) → không thể dùng constructor mặc định của `ViewModelProvider`. `ViewModelFactory` bridge giữa `AppContainer` và `ViewModelProvider`.

---

## 8. Luồng dữ liệu hoàn chỉnh — ví dụ Home

```
User mở app
    │
    ▼
MainActivity.setupNavigation()
    → NavController → HomeFragment
                          │
                          ▼
            HomeFragment.onViewCreated()
                → ViewModelProvider + ViewModelFactory
                          │
                          ▼
                    HomeViewModel (constructor)
                        → GetHomeSectionsUseCase.execute()
                                   │
                                   ▼
                          ContentRepository (interface)
                                   │ implement
                                   ▼
                          ContentRepositoryImpl
                              → FakeContentLocalDataSource
                                   │
                                   ▼  trả về List<HomeSection>
                          sections.setValue(...)
                                   │ LiveData emit
                                   ▼
                    HomeFragment.observe(sections)
                        → HomeSectionAdapter.submitList()
                                   │
                                   ▼
                         RecyclerView hiển thị danh sách
```

User click tiêu đề danh mục → `onCategoryTitleClick` → `navigate(ListingGridFragment, categoryId)`.

---

## 9. Luồng Navigation (Safe Args)

```
HomeFragment  ──────────────────────────────────────────────▶  ListingGridFragment
  actionHomeFragmentToListingGridFragment(categoryId, title)       ↓ args.getCategoryId()
                                                               ListingViewModel(useCase, categoryId)
                                                               items.observe → adapter

ListingGridFragment  ──────────────────────────────────────▶  PlayerFragment
  actionListingGridFragmentToPlayerFragment(hlsUrl, title)        ↓ args.getStreamUrl()
                                                               ExoPlayer.setMediaItem(Uri.parse(url))

ChannelFragment  ───────────────────────────────────────────▶  PlayerFragment
  actionChannelFragmentToPlayerFragment(hlsUrl, name)
```

`PlayerFragment` không quan tâm đến ai gọi nó, chỉ cần `streamUrl` và `title` từ bundle.

---

## 10. Player Fragment — không cần ViewModel?

```java
// presentation/player/PlayerFragment.java
player = new ExoPlayer.Builder(requireContext()).build();
binding.playerView.setPlayer(player);
player.setMediaItem(MediaItem.fromUri(Uri.parse(args.getStreamUrl())));
player.prepare();
player.play();
```

`PlayerFragment` **không có ViewModel riêng** vì:
- Không có dữ liệu cần fetch — URL đến từ navigation args.
- ExoPlayer tự quản lý trạng thái phát nội bộ.

Khi nâng cao (playlist, vị trí phát khi xoay màn hình), nên thêm `PlayerViewModel` giữ `player position` và `mediaItem`.

---

## 11. Quy tắc không được vi phạm

| Không được làm | Lý do |
|---|---|
| Domain import `android.*` | Domain phải test-able bằng JUnit thuần |
| Fragment gọi `repository` trực tiếp | Phá vỡ Clean — bỏ qua use case và ViewModel |
| ViewModel giữ `Context` hoặc `View` | Rò rỉ bộ nhớ (ViewModel sống lâu hơn Fragment) |
| Data layer import `presentation.*` | Phá vỡ Dependency Rule |
| Adapter gọi `NavController` | Adapter là View dumb — điều hướng thuộc Fragment |

---

## 12. Mở rộng theo kiến trúc này

### Thêm nguồn dữ liệu thật (Retrofit)
1. Tạo `RemoteContentDataSource` gọi API.
2. Sửa `ContentRepositoryImpl` dùng Remote thay Fake (hoặc kết hợp Local + Remote).
3. **Không sửa Domain và Presentation**.

### Thêm màn hình mới (ví dụ: Favorites)
1. Thêm `FavoriteItem` vào `domain/model/`.
2. Thêm method vào `ContentRepository` + implement trong `ContentRepositoryImpl`.
3. Tạo use case `AddFavoriteUseCase`, `GetFavoritesUseCase`.
4. Tạo `FavoritesFragment` + `FavoritesViewModel`.
5. Thêm destination vào `nav_graph.xml`.

### Thêm Unit Test
```java
// test/domain/usecase/GetHomeSectionsUseCaseTest.java
@Test
public void execute_returnsRepositoryData() {
    FakeContentRepository fakeRepo = new FakeContentRepository();
    GetHomeSectionsUseCase useCase = new GetHomeSectionsUseCase(fakeRepo);
    List<HomeSection> result = useCase.execute();
    assertFalse(result.isEmpty());
}
```
Domain không có Android dependency → test bằng JUnit thuần, không cần emulator.

---

## 13. Tóm tắt một câu mỗi lớp

| Lớp | Trả lời câu hỏi |
|-----|----------------|
| **Model** | Dữ liệu trông như thế nào? |
| **Repository interface** | Lấy dữ liệu ở đâu? (hợp đồng) |
| **Use Case** | Làm gì với dữ liệu trước khi trả cho UI? |
| **RepositoryImpl / DataSource** | Thực sự lấy dữ liệu từ đâu? (API, DB, fake) |
| **ViewModel** | Trạng thái UI hiện tại là gì? |
| **Fragment** | Hiển thị trạng thái đó như thế nào? |
| **AppContainer** | Ai tạo và nối tất cả lại? |
