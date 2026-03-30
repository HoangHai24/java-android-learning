# Android cho lập trình viên JavaScript

Tài liệu này bổ sung cho `TAI_LIEU_JAVA.md` và `TAI_LIEU_MVVM_CLEAN.md`. Tập trung vào **cách Android hoạt động**, **từng thành phần trong project Video Viewer**, và **lý do tại sao code được viết như vậy**. Tư duy tham chiếu:

| Thế giới JS/Web | Android |
|-----------------|---------|
| Browser process | Android process (mỗi app một process) |
| `window` / `document` | `Activity` / `View tree` |
| React component | `Fragment` |
| React Router / Next.js router | **Navigation Component** + `NavController` |
| `index.html` + CSS | XML layout + themes/styles |
| `document.getElementById` | `ViewBinding` (được sinh tự động) |
| `addEventListener('click')` | `setOnClickListener` |
| `fetch` + `<video>` | `ExoPlayer` (Media3) |
| `localStorage` / IndexedDB | `SharedPreferences` / `Room` |
| `npm` + `webpack/vite` | **Gradle** |
| `node_modules/` | Gradle cache (`~/.gradle`) |

---

## 1. Hệ thống build — Gradle

### 1.1. Tổng quan

```
java-learning/                   ← root project
├── build.gradle.kts             ← plugin Android + Navigation (apply false)
├── settings.gradle.kts          ← đặt tên project, include ":app"
├── gradle.properties            ← JVM args, AndroidX flag
├── gradle/wrapper/
│   └── gradle-wrapper.properties  ← phiên bản Gradle
└── app/
    └── build.gradle.kts         ← cấu hình module app
```

`settings.gradle.kts` là file Gradle **đọc đầu tiên** — tương đương `workspace.json` hay `package.json` ở root.

### 1.2. `app/build.gradle.kts` — đọc hiểu từng dòng

```kotlin
plugins {
    id("com.android.application")                      // plugin build APK/AAB
    id("androidx.navigation.safeargs") version "2.8.4" // sinh Directions/Args từ nav_graph
}

android {
    namespace = "com.example.videoviewer"  // tên gói Java — phải khớp package trong code
    compileSdk = 35                        // SDK dùng khi biên dịch (API level, không phải version name)

    defaultConfig {
        applicationId = "com.example.videoviewer" // ID duy nhất trên Play Store — không đổi sau khi publish
        minSdk = 24          // thiết bị cũ nhất hỗ trợ (Android 7.0 — ~98% thị phần)
        targetSdk = 35       // API bạn đã test, ảnh hưởng hành vi runtime (permission, intent)
        versionCode = 1      // số nguyên tăng dần mỗi lần upload Play Store
        versionName = "1.0"  // chuỗi hiển thị cho người dùng
    }

    buildFeatures {
        viewBinding = true   // sinh lớp Binding cho mỗi file layout — tránh dùng findViewById
    }
}

dependencies {
    // AndroidX core UI
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")  // Material 3

    // Layout
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.coordinatorlayout:coordinatorlayout:1.2.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // Fragment & Navigation
    implementation("androidx.fragment:fragment:1.8.5")
    implementation("androidx.navigation:navigation-fragment:2.8.4")
    implementation("androidx.navigation:navigation-ui:2.8.4")

    // Lifecycle (ViewModel + LiveData)
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.8.7")
    implementation("androidx.lifecycle:lifecycle-livedata:2.8.7")

    // ExoPlayer HLS
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.4.1")
    implementation("androidx.media3:media3-ui:1.4.1")
}
```

> **Từ JS sang:** `implementation(...)` ≈ `"dependencies"` trong `package.json`. Gradle tự tải từ Maven Central (≈ npm registry).

---

## 2. AndroidManifest.xml — "khai sinh" ứng dụng

```xml
<!-- app/src/main/AndroidManifest.xml -->
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Quyền cần khai báo TRƯỚC khi dùng -->
    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:name=".VideoViewerApplication"   <!-- Application class tùy chỉnh -->
        android:icon="@drawable/ic_app"
        android:label="@string/app_name"
        android:theme="@style/Theme.VideoViewer"
        android:usesCleartextTraffic="false">     <!-- chặn HTTP thuần, chỉ HTTPS -->

        <activity
            android:name=".MainActivity"
            android:exported="true"              <!-- bắt buộc Android 12+ với intent-filter -->
            android:configChanges="orientation|screenSize|keyboardHidden">
            <!-- configChanges: Activity tự xử lý xoay màn hình, không recreate -->
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
                <!-- Launcher = icon trên màn hình chính -->
            </intent-filter>
        </activity>
    </application>
</manifest>
```

**Điểm quan trọng:**

| Thuộc tính | Giải thích |
|-----------|-----------|
| `android:name=".VideoViewerApplication"` | Hệ thống tạo object `VideoViewerApplication` trước tất cả — nơi khởi tạo `AppContainer` |
| `android:exported="true"` | Cho phép hệ thống gọi Activity này (bắt buộc nếu có `intent-filter` trên Android 12+) |
| `android:configChanges` | Danh sách thay đổi cấu hình Activity tự xử lý thay vì bị destroy+recreate |
| `android:usesCleartextTraffic="false"` | Block mọi HTTP (chỉ cho HTTPS) — an toàn hơn |

---

## 3. Application class và vòng đời process

```java
// VideoViewerApplication.java
public class VideoViewerApplication extends Application {
    private AppContainer appContainer;

    @Override
    public void onCreate() {
        super.onCreate();
        appContainer = new AppContainer(); // chạy MỘT LẦN khi process khởi động
    }

    public AppContainer getAppContainer() { return appContainer; }
}
```

`Application.onCreate()` chạy **trước** bất kỳ Activity nào. Đây là nơi thích hợp để:
- Khởi tạo Dependency Injection (ở đây là `AppContainer`).
- Init thư viện logging (Timber, v.v.).
- Cấu hình crash reporter (Firebase Crashlytics).

Từ Fragment lấy `AppContainer`:
```java
AppContainer container =
    ((VideoViewerApplication) requireActivity().getApplication()).getAppContainer();
```

> **Từ JS sang:** `Application` ≈ module khởi tạo đầu tiên trong `main.ts` của Angular, hoặc `_app.tsx` của Next.js.

---

## 4. Activity — "vỏ" duy nhất của app này

### 4.1. Vòng đời Activity (Lifecycle)

```
           ┌──────────────────────────────────────┐
Khởi tạo   │  onCreate → onStart → onResume        │ ← đang chạy, tương tác
           │                  ▲            │       │
           │                  │       onPause       │ ← user mở app khác (video pause ở đây)
           │              onRestart   onStop        │ ← không nhìn thấy
           │                  │       onDestroy     │ ← bị hủy
           └──────────────────────────────────────┘
```

| Callback | Khi nào | Nên làm gì |
|----------|---------|-----------|
| `onCreate` | Tạo lần đầu / recreate | Inflate layout, khởi tạo ViewModel, setup nav |
| `onStart` | Trở nên visible | Bắt đầu animation nhẹ |
| `onResume` | Focus, tương tác được | Resume media, register sensor |
| `onPause` | Mất focus (dialog đè, chuyển app) | Pause media, lưu trạng thái quan trọng |
| `onStop` | Không còn nhìn thấy | Giải phóng tài nguyên nặng |
| `onDestroy` | Bị hủy hoàn toàn | Cleanup cuối cùng |

### 4.2. MainActivity trong project này

`MainActivity` **không hiển thị nội dung trực tiếp** — nó là **shell** chứa:
- `DrawerLayout` (navigation drawer trái)
- `MaterialToolbar` (thanh trên)
- `NavHostFragment` (container thay đổi nội dung)
- `BottomNavigationView` (tab dưới)

```java
// MainActivity.java — onCreate
binding = ActivityMainBinding.inflate(getLayoutInflater());
setContentView(binding.getRoot());
setSupportActionBar(binding.toolbar);  // gắn Toolbar làm ActionBar

// Không gọi NavController ngay — phải post() sau layout
binding.navHostFragment.post(this::setupNavigation);
```

**Tại sao phải `post()`?** `FragmentContainerView` gắn `NavController` **sau** khi layout pass đầu tiên. Gọi `findNavController` trực tiếp trong `onCreate` → crash *"does not have a NavController set"*.

```java
// setupNavigation() — chạy sau layout
NavHostFragment navHostFragment = (NavHostFragment)
    getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
navController = navHostFragment.getNavController();

// Top-level destinations = không có nút Back, có hamburger icon
AppBarConfiguration appBarConfig = new AppBarConfiguration.Builder(
        R.id.homeFragment, R.id.channelFragment)
    .setOpenableLayout(binding.drawerLayout)  // kết nối drawer với hamburger
    .build();

NavigationUI.setupActionBarWithNavController(this, navController, appBarConfig);
NavigationUI.setupWithNavController(binding.navView, navController);   // Drawer sync
NavigationUI.setupWithNavController(binding.bottomNav, navController); // BottomNav sync
```

`NavigationUI.setupWithNavController(...)` tự đồng bộ highlight và tiêu đề — không cần code thủ công.

**Ẩn/hiện UI theo destination:**

```java
navController.addOnDestinationChangedListener((ctrl, dest, args) -> {
    if (dest.getId() == R.id.playerFragment) {
        // Player: toàn màn hình, ẩn toolbar + bottom, khóa drawer
        binding.appBarLayout.setVisibility(View.GONE);
        binding.bottomNav.setVisibility(View.GONE);
        binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
    } else {
        binding.appBarLayout.setVisibility(View.VISIBLE);
        binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
        binding.bottomNav.setVisibility(
            dest.getId() == R.id.listingGridFragment ? View.GONE : View.VISIBLE);
    }
});
```

---

## 5. Fragment — "trang" thực sự của ứng dụng

Fragment là thành phần UI có **vòng đời riêng**, nằm bên trong Activity. Một Activity có thể chứa nhiều Fragment đồng thời hoặc thay thế nhau.

### 5.1. Vòng đời Fragment (khác Activity!)

```
Activity onCreate
    │
    ▼
Fragment onAttach → onCreate → onCreateView → onViewCreated → onStart → onResume
                                     ▲               ▲
                              inflate layout    khởi tạo ViewModel, adapter, observer
                                     │
                              trả về View cho Activity

Fragment onPause → onStop → onDestroyView → onDetach
                                 ▲
                          binding = null  ← QUAN TRỌNG: tránh memory leak
```

**Điểm khác biệt quan trọng:**
- `onCreateView` — inflate layout và trả về View (không nên làm logic).
- `onViewCreated` — View đã tồn tại, bắt đầu setup ViewModel/adapter/observer.
- `onDestroyView` — View bị destroy nhưng **Fragment object có thể còn sống** (back stack). **Phải** set `binding = null`.

### 5.2. Tại sao `binding = null` trong `onDestroyView`?

```java
// HomeFragment.java
@Override
public void onDestroyView() {
    super.onDestroyView();
    binding = null;  // View bị GC, Fragment vẫn sống trên back stack
}
```

Nếu không làm: Fragment giữ reference tới View đã bị destroy → **memory leak**.

> **Từ JS:** Tương đương cleanup effect trong React: `useEffect(() => { return () => cleanup(); }, [])`.

### 5.3. `getViewLifecycleOwner()` vs `this`

```java
// Đúng: observer gắn với lifecycle của View (shorter)
viewModel.getSections().observe(getViewLifecycleOwner(), adapter::submitList);

// Sai: observer gắn với lifecycle của Fragment (longer) → observer zombie
viewModel.getSections().observe(this, adapter::submitList);
```

Khi Fragment quay lại từ back stack: `onCreateView` chạy lại (View mới), nhưng Fragment object vẫn là cũ. Dùng `this` → observer cũ vẫn hoạt động + observer mới được thêm = **dữ liệu cập nhật 2 lần**.

### 5.4. HomeFragment — phân tích chi tiết

```java
public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;  // tham chiếu tới Views trong layout

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedState) {
        // Inflate layout XML thành View object — giống React render()
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedState) {
        // Lấy ViewModel — tạo mới hoặc dùng lại (nếu còn sống)
        AppContainer container = ((VideoViewerApplication) requireActivity()
                .getApplication()).getAppContainer();
        HomeViewModel viewModel = new ViewModelProvider(this, new ViewModelFactory(container))
                .get(HomeViewModel.class);

        // Setup adapter với callback điều hướng
        HomeSectionAdapter adapter = new HomeSectionAdapter(new HomeSectionAdapter.Listener() {
            @Override
            public void onCategoryTitleClick(Category category) {
                // Safe Args: type-safe navigation với tham số rõ ràng
                Navigation.findNavController(view).navigate(
                    HomeFragmentDirections.actionHomeFragmentToListingGridFragment(
                        category.getId(), category.getTitle()));
            }
            @Override
            public void onContentClick(ContentItem item) {
                Navigation.findNavController(view).navigate(
                    HomeFragmentDirections.actionHomeFragmentToPlayerFragment(
                        item.getHlsUrl(), item.getTitle()));
            }
        });

        // RecyclerView: LinearLayoutManager = danh sách dọc
        binding.recyclerHome.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerHome.setAdapter(adapter);

        // Observe LiveData — tự động re-render khi data thay đổi
        viewModel.getSections().observe(getViewLifecycleOwner(), adapter::submitList);
    }
}
```

### 5.5. ChannelFragment — lưới 4 cột

```java
// Thay LinearLayoutManager bằng GridLayoutManager với spanCount = 4
binding.recyclerChannels.setLayoutManager(
    new GridLayoutManager(requireContext(), SPAN_COUNT));  // SPAN_COUNT = 4
```

### 5.6. ListingGridFragment — lưới 2 cột, nhận tham số navigation

```java
// Đọc tham số từ navigation (Safe Args sinh ra ListingGridFragmentArgs)
ListingGridFragmentArgs args = ListingGridFragmentArgs.fromBundle(requireArguments());

// Cập nhật tiêu đề ActionBar theo tên danh mục
if (getActivity() instanceof AppCompatActivity) {
    ((AppCompatActivity) getActivity()).getSupportActionBar().setTitle(args.getCategoryTitle());
}

// ViewModel cần tham số categoryId → cần factory riêng
ViewModelProvider.Factory factory = new ViewModelProvider.Factory() {
    @Override
    public <T extends ViewModel> T create(Class<T> modelClass) {
        return (T) new ListingViewModel(
            container.getGetItemsByCategoryUseCase(),
            args.getCategoryId());  // truyền categoryId vào ViewModel
    }
};
```

---

## 6. RecyclerView — danh sách hiệu suất cao

### 6.1. Khái niệm

`RecyclerView` **tái sử dụng** View khi cuộn thay vì tạo mới — cực kỳ quan trọng với danh sách dài. Tương đương `react-window` hay `FlatList` trong React Native.

Ba thành phần:

| Thành phần | Vai trò | Tương đương JS |
|-----------|---------|---------------|
| `RecyclerView` | Container hiển thị | `<ul>` hay `<FlatList>` |
| `LayoutManager` | Xếp item theo hướng/grid | CSS `flex-direction`, `display: grid` |
| `Adapter` | Cầu nối data ↔ View | `items.map(item => <Item/>)` |

### 6.2. LayoutManager trong project

```java
// Danh sách dọc (Home sections)
new LinearLayoutManager(context)

// Cuộn ngang (content items trong mỗi section)
new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

// Lưới 4 cột (Channel)
new GridLayoutManager(context, 4)

// Lưới 2 cột (ListingGrid)
new GridLayoutManager(context, 2)
```

### 6.3. Cấu trúc Adapter — HomeSectionAdapter

```java
public final class HomeSectionAdapter extends RecyclerView.Adapter<HomeSectionAdapter.SectionVH> {

    // 1. Interface callback — adapter không biết Fragment tồn tại
    public interface Listener {
        void onCategoryTitleClick(Category category);
        void onContentClick(ContentItem item);
    }

    // 2. ViewHolder — giữ reference tới Views của MỘT item
    final class SectionVH extends RecyclerView.ViewHolder {
        private final ItemCategorySectionBinding binding;

        void bind(HomeSection section) {
            binding.textCategoryTitle.setText(section.getCategory().getTitle());
            binding.textCategoryTitle.setOnClickListener(
                v -> listener.onCategoryTitleClick(section.getCategory()));

            // RecyclerView ngang lồng bên trong item dọc
            ContentRowAdapter rowAdapter = new ContentRowAdapter(listener::onContentClick);
            rowAdapter.submitList(section.getItems());
            binding.recyclerHorizontal.setLayoutManager(
                new LinearLayoutManager(ctx, LinearLayoutManager.HORIZONTAL, false));
            binding.recyclerHorizontal.setAdapter(rowAdapter);
        }
    }

    // 3. Các method bắt buộc
    @Override public SectionVH onCreateViewHolder(ViewGroup parent, int viewType) { ... }
    @Override public void onBindViewHolder(SectionVH holder, int position) { holder.bind(sections.get(position)); }
    @Override public int getItemCount() { return sections.size(); }
}
```

**`setNestedScrollingEnabled(false)`** — tắt cuộn của RecyclerView ngang bên trong RecyclerView dọc để tránh xung đột touch event.

---

## 7. Navigation Component — điều hướng type-safe

### 7.1. Các thành phần

| Thành phần | File | Vai trò |
|-----------|------|---------|
| Navigation Graph | `res/navigation/nav_graph.xml` | Khai báo destinations + actions |
| `NavHostFragment` | `activity_main.xml` | Container thay đổi nội dung |
| `NavController` | Lấy từ `NavHostFragment` | Điều khiển điều hướng |
| Safe Args | Plugin Gradle | Sinh `*Directions` và `*Args` type-safe |

### 7.2. nav_graph.xml — đọc hiểu

```xml
<navigation app:startDestination="@id/homeFragment">

    <!-- Destination: HomeFragment -->
    <fragment android:id="@+id/homeFragment"
              android:name="com.example.videoviewer.presentation.home.HomeFragment">
        <!-- Action: chuyển sang ListingGrid -->
        <action android:id="@+id/action_homeFragment_to_listingGridFragment"
                app:destination="@id/listingGridFragment" />
        <!-- Action: chuyển sang Player -->
        <action android:id="@+id/action_homeFragment_to_playerFragment"
                app:destination="@id/playerFragment" />
    </fragment>

    <!-- Destination nhận tham số -->
    <fragment android:id="@+id/listingGridFragment" ...>
        <argument android:name="categoryId"    app:argType="string" />
        <argument android:name="categoryTitle" app:argType="string" />
        <!-- không có defaultValue → bắt buộc, Safe Args sinh method với 2 params -->
    </fragment>

    <fragment android:id="@+id/playerFragment" ...>
        <argument android:name="streamUrl" app:argType="string" />
        <argument android:name="title"     app:argType="string" />
    </fragment>
</navigation>
```

### 7.3. Safe Args — lý do cần và cách dùng

**Không có Safe Args (dễ lỗi):**
```java
Bundle bundle = new Bundle();
bundle.putString("strean_url", url);   // typo không bị phát hiện lúc compile
navController.navigate(R.id.playerFragment, bundle);
```

**Với Safe Args (type-safe):**
```java
// Plugin sinh HomeFragmentDirections.java tự động
// Lỗi typo hay thiếu tham số → báo lỗi compile
Navigation.findNavController(view).navigate(
    HomeFragmentDirections.actionHomeFragmentToPlayerFragment(url, title));
```

Nhận tham số:
```java
// Plugin sinh PlayerFragmentArgs.java tự động
PlayerFragmentArgs args = PlayerFragmentArgs.fromBundle(requireArguments());
String url   = args.getStreamUrl();
String title = args.getTitle();
```

**Quy tắc `defaultValue` và Safe Args:**
- Tham số **có** `android:defaultValue` → Safe Args coi là tuỳ chọn → method chỉ sinh với các tham số **bắt buộc**.
- Tham số **không có** `defaultValue` → bắt buộc → method sinh đủ tham số.
- Trong project này, tất cả tham số navigation đều **bắt buộc** (không có `defaultValue`).

### 7.4. Back stack

```
HomeFragment → ListingGridFragment → PlayerFragment
                                          ▲
                                    [nút Back]
                                          │
                              NavController.popBackStack()
                              (NavigationUI tự xử lý)
```

`AppBarConfiguration` với top-level destinations (`homeFragment`, `channelFragment`) → không hiển thị nút Back khi ở 2 màn hình này, thay bằng hamburger icon mở Drawer.

---

## 8. View Binding — tại sao dùng thay vì `findViewById`

### Không có View Binding

```java
TextView textTitle = (TextView) view.findViewById(R.id.textTitle); // cast thủ công
textTitle.setText("Hello"); // nếu ID sai → NullPointerException lúc runtime
```

### Với View Binding

```java
// Build tool sinh FragmentHomeBinding từ fragment_home.xml
FragmentHomeBinding binding = FragmentHomeBinding.inflate(inflater, container, false);
binding.recyclerHome.setLayoutManager(...); // type-safe, không cast, không NullPointer
```

Bật trong `build.gradle.kts`:
```kotlin
buildFeatures {
    viewBinding = true
}
```

Quy tắc đặt tên: `fragment_home.xml` → `FragmentHomeBinding`; `item_channel.xml` → `ItemChannelBinding`.

---

## 9. Tài nguyên Android (Resources)

### 9.1. Cấu trúc `res/`

```
res/
├── layout/              ← file XML mô tả giao diện
│   ├── activity_main.xml
│   ├── fragment_home.xml
│   ├── fragment_channel.xml
│   ├── fragment_listing_grid.xml
│   ├── fragment_player.xml
│   ├── item_category_section.xml   ← row ngoài (Home)
│   ├── item_content_card.xml       ← card ngang (Home inner)
│   ├── item_channel.xml            ← ô kênh TV
│   ├── item_listing_card.xml       ← card lưới Listing
│   └── nav_drawer_header.xml       ← header trong Drawer
├── navigation/
│   └── nav_graph.xml    ← Navigation graph
├── menu/
│   ├── menu_bottom_nav.xml  ← 2 tab: Home, Channel
│   └── menu_drawer.xml      ← menu Drawer
├── drawable/
│   ├── ic_app.xml           ← icon ứng dụng (Vector)
│   ├── ic_nav_home.xml
│   ├── ic_nav_channel.xml
│   └── ic_chevron_right.xml
└── values/
    ├── strings.xml    ← chuỗi văn bản (đa ngôn ngữ)
    ├── colors.xml     ← màu sắc
    └── themes.xml     ← theme Material 3
```

### 9.2. `R` class

Build tool sinh `R.java` tự động — map tên resource sang ID nguyên:

```java
R.layout.fragment_home      // = int ID của layout
R.id.recyclerHome           // = int ID của View trong layout
R.string.nav_home           // = int ID của chuỗi
R.menu.menu_bottom_nav      // = int ID của menu
R.navigation.nav_graph      // = int ID của navigation graph
```

Trong XML: `@string/nav_home`, `@layout/fragment_home`, `@id/recyclerHome`.

### 9.3. Themes (Material 3)

```xml
<!-- values/themes.xml -->
<style name="Theme.VideoViewer" parent="Theme.Material3.DayNight.NoActionBar">
    <item name="colorPrimary">@color/purple_500</item>
    <item name="colorOnPrimary">@color/white</item>
    <item name="colorSecondary">@color/purple_200</item>
</style>
```

Material 3 cung cấp sẵn `?attr/colorPrimaryContainer`, `?attr/colorSecondaryContainer` — dùng trong layout item card.

> **Từ JS:** theme ≈ CSS variables trong `:root { --color-primary: ... }`.

---

## 10. DrawerLayout — Navigation Drawer

### 10.1. Cấu trúc layout

```xml
<!-- activity_main.xml: DrawerLayout = root -->
<DrawerLayout android:id="@+id/drawerLayout">

    <!-- Nội dung chính (child đầu tiên) -->
    <CoordinatorLayout>
        <AppBarLayout>
            <MaterialToolbar android:id="@+id/toolbar" />
        </AppBarLayout>
        <ConstraintLayout>
            <FragmentContainerView android:id="@+id/nav_host_fragment" />
            <BottomNavigationView android:id="@+id/bottomNav" />
        </ConstraintLayout>
    </CoordinatorLayout>

    <!-- Drawer (child thứ hai, gravity=start) -->
    <NavigationView android:layout_gravity="start"
                    app:headerLayout="@layout/nav_drawer_header"
                    app:menu="@menu/menu_drawer" />
</DrawerLayout>
```

### 10.2. Kết nối Drawer với Navigation

```java
// AppBarConfiguration biết rằng drawerLayout cần mở khi nhấn hamburger
AppBarConfiguration appBarConfig = new AppBarConfiguration.Builder(
        R.id.homeFragment, R.id.channelFragment)
    .setOpenableLayout(binding.drawerLayout)
    .build();

// Toolbar tự hiện hamburger hoặc Back tùy destination
NavigationUI.setupWithNavController(binding.toolbar, navController, appBarConfig);

// NavigationView (drawer) tự highlight item đang active
NavigationUI.setupWithNavController(binding.navView, navController);
```

### 10.3. Khóa Drawer khi xem video

```java
// Khi ở PlayerFragment: khoá drawer, ẩn toolbar
binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

// Khi quay lại: mở khoá
binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
```

---

## 11. ExoPlayer (Media3) — phát HLS

### 11.1. Tại sao ExoPlayer thay vì `VideoView`?

| | `VideoView` | ExoPlayer (Media3) |
|--|------------|-------------------|
| HLS/DASH | ❌ không ổn định | ✅ native |
| Adaptive bitrate | ❌ | ✅ |
| Custom controls | ❌ khó | ✅ `PlayerView` linh hoạt |
| DRM (Widevine) | ❌ | ✅ |
| Background play | ❌ | ✅ (cần MediaSession) |
| Playlist | ❌ | ✅ |

### 11.2. PlayerFragment — phân tích từng dòng

```java
// Tạo player — Builder pattern giống Builder trong Clean Architecture
player = new ExoPlayer.Builder(requireContext()).build();

// Gắn player vào PlayerView (UI controls tích hợp sẵn)
binding.playerView.setPlayer(player);

// MediaItem.fromUri tự nhận diện loại stream (HLS nếu URL chứa .m3u8)
MediaItem mediaItem = MediaItem.fromUri(Uri.parse(args.getStreamUrl()));
player.setMediaItem(mediaItem);

// prepare() = fetch metadata (async, không block UI)
player.prepare();

// play() = bắt đầu phát (ngay sau prepare, player tự đợi sẵn sàng)
player.play();
```

**Vòng đời ExoPlayer phải đồng bộ với Fragment:**

```java
@Override
public void onStop() {
    super.onStop();
    player.pause();          // Fragment không visible → dừng phát
}

@Override
public void onDestroyView() {
    binding.playerView.setPlayer(null); // tách player khỏi View TRƯỚC khi release
    player.release();                   // giải phóng media decoder, buffer
    player = null;
    binding = null;
    super.onDestroyView();
}
```

**Thứ tự `onDestroyView` rất quan trọng:**
1. Set player về `null` trong `PlayerView` trước.
2. Gọi `player.release()` — giải phóng tài nguyên native.
3. Set `player = null` và `binding = null` — cho GC.

### 11.3. `fragment_player.xml` — PlayerView

```xml
<androidx.media3.ui.PlayerView
    android:id="@+id/playerView"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    app:use_controller="true"      ← hiện thanh điều khiển tích hợp
    app:show_timeout="5000"        ← ẩn controls sau 5 giây không tương tác
    app:show_buffering="when_playing" />  ← hiện spinner khi đang buffer
```

---

## 12. LiveData và quan sát trạng thái

```java
// Trong HomeViewModel
private final MutableLiveData<List<HomeSection>> sections = new MutableLiveData<>();
// MutableLiveData = có thể set value (private trong ViewModel)

public LiveData<List<HomeSection>> getSections() {
    return sections; // chỉ expose LiveData (read-only) ra ngoài
}

private void load() {
    sections.setValue(getHomeSectionsUseCase.execute()); // setValue trên main thread
    // sections.postValue(...) // nếu gọi từ background thread
}
```

```java
// Trong HomeFragment
viewModel.getSections().observe(getViewLifecycleOwner(), sections -> {
    // lambda này chạy mỗi khi sections thay đổi giá trị
    adapter.submitList(sections);
});

// Viết gọn bằng method reference
viewModel.getSections().observe(getViewLifecycleOwner(), adapter::submitList);
```

**LiveData tự động:**
- Chỉ gọi observer khi Fragment ở trạng thái STARTED/RESUMED.
- Tự unsubscribe khi lifecycle kết thúc → không rò rỉ.
- Giữ giá trị cuối — Fragment mới observe ngay nhận được dữ liệu hiện tại.

> **Từ JS:** `LiveData` ≈ RxJS `BehaviorSubject` hay React state — emit khi thay đổi, subscriber tự nhận.

---

## 13. Luồng đầy đủ: từ click đến phát video

```
User bấm "Phim 1" trong HomeFragment
    │
    ▼
HomeSectionAdapter.Listener.onContentClick(contentItem)
    │
    ▼
HomeFragment (callback)
    → Navigation.findNavController(view).navigate(
        HomeFragmentDirections.actionHomeFragmentToPlayerFragment(
            item.getHlsUrl(), item.getTitle()))
    │
    ▼
NavController xử lý action
    → replace NavHostFragment với PlayerFragment
    → đẩy HomeFragment vào back stack
    → truyền bundle { streamUrl, title }
    │
    ▼
PlayerFragment.onViewCreated()
    → PlayerFragmentArgs.fromBundle(args) → lấy streamUrl, title
    → ExoPlayer.Builder.build()
    → player.setMediaItem(MediaItem.fromUri(streamUrl))
    → player.prepare() → player.play()
    │
    ▼
MainActivity.addOnDestinationChangedListener()
    → dest = playerFragment
    → ẩn toolbar, ẩn bottomNav, khoá drawer
    │
    ▼
User nhấn Back
    → NavController.popBackStack()
    → PlayerFragment.onStop() → player.pause()
    → PlayerFragment.onDestroyView() → player.release()
    → HomeFragment restored từ back stack
    → MainActivity listener: hiện toolbar + bottomNav, mở khoá drawer
```

---

## 14. Bẫy Android thường gặp (từ góc nhìn JS developer)

| Bẫy | Giải thích | Cách tránh |
|-----|-----------|-----------|
| Gọi `findNavController` trong `onCreate` với `FragmentContainerView` | NavController chưa gắn lúc `onCreate` | Dùng `post()` hoặc lấy từ `NavHostFragment` |
| Dùng `this` thay `getViewLifecycleOwner()` trong `observe()` | Observer zombie khi fragment quay lại | Luôn dùng `getViewLifecycleOwner()` |
| Không set `binding = null` trong `onDestroyView()` | Memory leak: Fragment giữ View | Luôn set `null` trong `onDestroyView()` |
| Gọi `player.release()` trước `playerView.setPlayer(null)` | Crash hoặc rendering artifact | setPlayer(null) → release → null |
| `android:defaultValue` trong Safe Args argument | Method navigation sinh thiếu tham số | Bỏ `defaultValue` nếu argument là bắt buộc |
| HTTP URL khi `usesCleartextTraffic="false"` | Bị block trên Android 9+ | Dùng HTTPS, hoặc thêm `network_security_config.xml` |
| `colorPrimaryContainer` với Theme.MaterialComponents (M2) | Attribute chỉ có trong Material 3 | Dùng `Theme.Material3.*` |
| Logic nặng trên main thread | ANR (App Not Responding) | Dùng `Executor`/coroutine cho I/O |

---

## 15. Lộ trình học tiếp

Sau khi nắm vững app này, bước tiếp theo theo thứ tự:

1. **Coroutines (Kotlin)** — xử lý async đơn giản hơn Java thread
2. **Retrofit** — HTTP client type-safe, thay `FakeContentLocalDataSource`
3. **Room** — SQLite database với DAO pattern, thêm offline cache
4. **Hilt** — Dependency Injection tự động, thay `AppContainer` thủ công
5. **Paging 3** — load dữ liệu theo trang cho RecyclerView
6. **ExoPlayer nâng cao** — playlist, MediaSession, background play, Picture-in-Picture
7. **Jetpack Compose** — UI bằng Kotlin code thay XML (hướng đi mới của Google)

---

## 16. Tài liệu tham khảo chính thức

- [Android App Fundamentals](https://developer.android.com/guide/components/fundamentals)
- [Fragment lifecycle](https://developer.android.com/guide/fragments/lifecycle)
- [Navigation Component](https://developer.android.com/guide/navigation)
- [Navigation Safe Args](https://developer.android.com/guide/navigation/use-graph/safe-args)
- [RecyclerView](https://developer.android.com/develop/ui/views/layout/recyclerview)
- [LiveData](https://developer.android.com/topic/libraries/architecture/livedata)
- [Media3 ExoPlayer](https://developer.android.com/media/media3/exoplayer/hello-world)
- [Material 3 Android](https://m3.material.io/develop/android/mdc-android)
