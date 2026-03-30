# Java cho lập trình viên JavaScript

Tài liệu này giúp bạn **chuyển từ tư duy JavaScript/TypeScript sang Java** một cách có hệ thống. Java là ngôn ngữ **tĩnh (statically typed)**, chạy trên **JVM**, và **bắt buộc OOP** ở mức ứng dụng (mọi thứ nằm trong class).

---

## 1. Bức tranh tổng quan: JS vs Java

| Khía cạnh | JavaScript | Java |
|-----------|------------|------|
| Chạy ở đâu | Trình duyệt (V8, SpiderMonkey), Node | JVM (máy ảo) |
| Kiểu | Động, có thể thêm field runtime | Tĩnh — kiểm tra lúc biên dịch |
| File thực thi | `.js` nguồn hoặc bundle | `.class` (bytecode), đóng gói `.jar` |
| Hàm độc lập | `function foo() {}` | Chỉ có **method** trong class/interface (trước Java 21; Java 21+ có file chương trình đơn giản) |
| Module | `import`/`export` ES modules | `package`, `import` class |
| `null` / `undefined` | `undefined` + `null` | Chỉ `null`; kiểu nguyên thủy không có `null` (dùng wrapper nếu cần) |
| So sánh object | Thường là **tham chiếu** | Mặc định `==` trên object cũng là **tham chiếu**; dùng `.equals()` cho giá trị |

---

## 2. Cú phép cơ bản

### 2.1. Class và `main`

Mọi file `.java` thường khai báo **một public class** trùng tên file:

```java
package com.example.app;

public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello");
    }
}
```

- `public static void main(String[] args)` — điểm vào chương trình (giống `node index.js` nhưng phải có method cố định).
- `System.out.println` — tương đương `console.log` (xuống dòng).

### 2.2. Kiểu dữ liệu

**Kiểu nguyên thủy (primitive)** — lưu trực tiếp giá trị:

- `byte`, `short`, `int`, `long`
- `float`, `double`
- `boolean`
- `char` (ký tự Unicode, dùng dấu nháy đơn `'A'`)

**Kiểu tham chiếu** — mọi class, interface, mảng, `String`:

- `String` là **immutable**; nối chuỗi nhiều lần trong vòng lặp nên dùng `StringBuilder`.
- So sánh nội dung chuỗi: **`"a".equals(x)`** chứ không phải `==` (trừ khi bạn cố ý so tham chiếu).

### 2.3. Biến và hằng

```java
final int MAX = 100;  // không gán lại được — gần với const
int x = 1;
var y = "hello";      // Java 10+ — kiểu suy luận cục bộ
```

`final` với biến tham chiếu: không đổi **tham chiếu**, nhưng object vẫn có thể thay đổi bên trong (nếu mutable).

### 2.4. Toán tử

- `/` với `int` là **chia nguyên** (`5 / 2 == 2`). Muốn thập phân: ép kiểu `(double) 5 / 2`.
- `++i`, `i++` giống C/JS.

---

## 3. Hướng đối tượng (OOP)

### 3.1. Class, constructor, `this`

```java
public class User {
    private final String name;
    private int age;

    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }
}
```

- **Encapsulation**: `private` field + getter/setter (hoặc record — xem dưới).
- Không có “object literal” kiểu JS `{ name: "a" }` — phải `new User(...)`.

### 3.2. Kế thừa — `extends`, `super`

Java **không** có đa kế thừa class (chỉ một `extends`). Đa “hành vi” dùng **interface**.

```java
public class Admin extends User {
    public Admin(String name, int age) {
        super(name, age);
    }
}
```

### 3.3. Interface và `implements`

```java
public interface Playable {
    void play();
}

public class Video implements Playable {
    @Override
    public void play() { /* ... */ }
}
```

Từ Java 8+: interface có **default method** và **static method**.

### 3.4. `abstract`

Class/interface có thể khai báo method `abstract` — lớp con phải implement.

### 3.5. Record (Java 16+)

Gần với “immutable data object” — tự sinh constructor, getter, `equals`, `hashCode`, `toString`:

```java
public record Point(int x, int y) {}
```

---

## 4. Collections — không phải mảng JS

| Nhu cầu | Java |
|---------|------|
| Danh động, thứ tự | `ArrayList<E>`, `LinkedList<E>` |
| Không trùng | `HashSet<E>`, `TreeSet<E>` |
| Key → value | `HashMap<K,V>`, `TreeMap<K,V>` |
| Hàng đợi | `ArrayDeque<E>`, `PriorityQueue<E>` |

```java
List<String> names = new ArrayList<>();
names.add("a");
for (String n : names) {
    System.out.println(n);
}
```

- Dùng **interface** làm kiểu biến (`List`, `Map`), implementation cụ thể khi `new`.
- **Generics** `<String>` — kiểm tra lúc biên dịch, không “mất” kiểu trong bytecode (type erasure với generic type parameter).

### Mảng

```java
int[] nums = {1, 2, 3};
int[] a = new int[10];
```

Cố định kích thước — thường dùng `ArrayList` thay cho mảng động kiểu JS.

---

## 5. Xử lý lỗi: checked vs unchecked

```java
try {
    risky();
} catch (IOException e) {
    e.printStackTrace();
} finally {
    // luôn chạy (trừ System.exit)
}
```

- **`RuntimeException`** và subclass: không bắt buộc khai báo.
- **`Exception` checked**: method phải `throws` hoặc `try/catch` — khác JS (thường chỉ `try/catch` tùy ý).

`try-with-resources` tự đóng `Closeable`:

```java
try (var in = Files.newInputStream(path)) {
    // ...
}
```

---

## 6. Gói (`package`) và visibility

- `public` — mọi nơi (trong module/JAR cho phép).
- `protected` — package + subclass.
- không modifier — **package-private** (chỉ cùng package).
- `private` — trong class.

---

## 7. Lambda và Stream (gần `map`/`filter` của JS)

```java
List<Integer> doubled = numbers.stream()
    .map(n -> n * 2)
    .filter(n -> n > 10)
    .toList(); // Java 16+
```

Functional interface: interface một abstract method — có thể gán lambda.

```java
Runnable r = () -> System.out.println("run");
```

---

## 8. `equals` và `hashCode`

Nếu dùng object làm key trong `HashMap` hoặc so sánh “nội dung”, phải override **`equals`** và **`hashCode`** cùng nhau (hoặc dùng `record`).

---

## 9. Threading (ý niệm ngắn)

- `Thread`, `ExecutorService` — tương tự worker / pool trong JS nhưng model bộ nhớ chia sẻ khác (memory model của Java).
- UI Android: **không** chặn main thread — dùng background (`Executor`, coroutines Kotlin, v.v.).

---

## 10. Công cụ và vòng đời code

1. **Biên dịch**: `javac` → file `.class`.
2. **Chạy**: `java com.example.app.Hello` (có `package` thì từ classpath đúng package).
3. **Build**: Maven/Gradle quản lý dependency và đóng góp (Android dùng Gradle).

---

## 11. Bẫy thường gặp khi từ JS sang Java

1. **`==` với `String`** — dùng `.equals()`.
2. **NullPointerException** — gọi method trên `null` (không có optional chaining `?.` trước Java, giờ có `Optional`, pattern matching).
3. **Quên `break` trong `switch`** — fall-through giống C (hoặc dùng `switch` expression Java 14+).
4. **Mutable shared state** trong đa luồng — cần đồng bộ/cấu trúc thread-safe.
5. **Import** — phải import class hoặc dùng FQCN; không có `import` mặc định kiểu global script.

---

## 12. Liên hệ với project Video Viewer trong repo này

Trong `MainActivity.java` bạn sẽ thấy:

- **Class**, **method**, **`@Override`**, **`package`**
- **`final`** cho field/parameter khi không đổi tham chiếu
- **Lambda** (`v -> ...`, `MediaPlayer::start`)
- **Android SDK** (`Bundle`, `AppCompatActivity`) — phần chi tiết Android nằm trong `TAI_LIEU_ANDROID.md`

Học Java thuần song song với Android: nắm **OOP, collections, exception, generics** trước; sau đó mọi API Android (Activity, View, v.v.) sẽ dễ đọc hơn.

---

## 13. Tài liệu tham khảo chính thức

- [Oracle Java Tutorials](https://docs.oracle.com/javase/tutorial/)
- [Java Language Specification](https://docs.oracle.com/javase/specs/jls/se21/html/) (nâng cao)

Chúc bạn chuyển đổi mượt từ JS sang Java.
