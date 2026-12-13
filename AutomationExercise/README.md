# Kiểm thử tự động Automation Exercise

Bài thực hành độc lập cho [Automation Exercise](https://automationexercise.com/), tách riêng khỏi 10 bài trong `../src/Bai1_...` đến `../src/Bai10_...`. Không cần sửa `pom.xml`, suite hay lớp `common` của các bài cũ.

## 1. Phạm vi và công nghệ

- Java 17+, Maven, Selenium WebDriver, TestNG, Apache POI HSSF và Gson.
- Page Object Model: locator và thao tác ở `pages`, assertion ở `tests`.
- Data-driven: đọc trực tiếp CSV UTF-8 hoặc Excel 97–2003 **`.xls` nhị phân thật**, hoặc chạy cả hai.
- Mỗi lần gọi test mở trình duyệt mới; không có `dependsOnMethods`, không dùng `Thread.sleep`, không retry để che lỗi.
- Test đăng ký thực hiện qua UI. Các test cần tài khoản có sẵn dùng API để tạo fixture riêng và xóa sau mỗi test, kể cả khi test thất bại. Không cần chuẩn bị tài khoản bằng tay.
- Báo cáo HTML/XML của TestNG/Surefire và screenshot khi test hoặc setup thất bại.

Kịch bản dựa trên [test case chính thức](https://automationexercise.com/test_cases), đặc biệt TC 1–5, 8–9. API fixture và danh mục dùng các endpoint trong [tài liệu API chính thức](https://automationexercise.com/api_list).

## 2. Cấu trúc

```text
AutomationExercise/
├── pom.xml                       # Maven project riêng
├── testng.xml                    # Toàn bộ UI test: 3 nhóm chức năng
├── testng-data.xml               # 5 kiểm tra dữ liệu, không mở browser
├── TEST_PLAN.md                  # Phạm vi, bước chạy, expected result
├── scripts/
│   ├── run-tests.ps1
│   └── regenerate-xls.ps1
├── src/test/java/vn/automation/exercise/
│   ├── api/                      # Tạo/xóa fixture, catalog oracle
│   ├── core/                     # Cấu hình, lifecycle, screenshot listener
│   ├── data/                     # Reader CSV/XLS, DataProvider
│   ├── model/                    # User, Product
│   ├── pages/                    # Home, Login, Register, Products, Details
│   ├── tests/                    # Register, LoginLogout, Product, Search, DataFile
│   └── tools/                    # Tái tạo workbook XLS từ CSV
└── src/test/resources/
    ├── config.properties
    └── data/
        ├── accounts.xls          # Sheet users, login, validation
        ├── users.csv
        ├── login.csv
        ├── validation.csv
        └── search.csv
```

## 3. Cách chạy

Cần JDK 17 trở lên, Maven trong `PATH`, Chrome hoặc Edge và kết nối Internet. Selenium Manager tự tìm/tải driver phù hợp; không hard-code đường dẫn driver. Lần chạy đầu cần truy cập Maven Central và dịch vụ tải driver.

Từ thư mục hiện tại `D:\AutomationTesting`:

```powershell
cd D:\AutomationTesting\AutomationExercise
mvn test
```

Mặc định chạy headless Chrome, dữ liệu tài khoản từ **cả CSV và XLS**.

```powershell
# Chỉ đọc XLS / chỉ đọc CSV
mvn test "-Ddata.format=xls"
mvn test "-Ddata.format=csv"

# Hiện trình duyệt Edge
mvn test "-Dbrowser=edge" "-Dheadless=false"

# Chạy từng chức năng
mvn test "-Dgroups=register"
mvn test "-Dgroups=login,logout"
mvn test "-Dgroups=products"
mvn test "-Dgroups=search"

# Smoke: đăng ký, logout, catalog và tìm kiếm cơ bản
mvn test "-Dgroups=smoke"

# Kiểm tra reader và sự nhất quán của dữ liệu, không cần mạng/browser
mvn test "-Dsuite=testng-data.xml" "-Dreport.folder=data-reports"
```

Hoặc dùng script, từ thư mục `AutomationExercise`:

```powershell
.\scripts\run-tests.ps1 -DataFormat both -Browser chrome
.\scripts\run-tests.ps1 -Groups 'login,logout' -Browser edge -ShowBrowser
.\scripts\run-tests.ps1 -DataOnly
```

Các group: `auth`, `register`, `login`, `logout`, `products`, `details`, `search`, `smoke`. Ví dụ `-Dgroups=details` kiểm tra **từng sản phẩm trong toàn bộ catalog**, không chỉ sản phẩm đầu tiên.

Thêm `-Dreport.folder=data-reports` khi chạy suite dữ liệu để giữ báo cáo UI trước đó. Trong Eclipse/IntelliJ, import chính thư mục `AutomationExercise` như một Maven project riêng.

## 4. Quy ước dữ liệu

| File/sheet | Mục đích |
|---|---|
| `users.csv` / sheet `users` | Toàn bộ thông tin tạo tài khoản, bao gồm địa chỉ, ngày sinh, mật khẩu |
| `login.csv` / sheet `login` | Credentials, kết quả mong đợi và cờ `seedAccount` |
| `validation.csv` / sheet `validation` | Form, dữ liệu không hợp lệ và trường cần báo lỗi |
| `search.csv` | Từ khóa và danh sách ID sản phẩm mong đợi, phân cách bởi `\|` |

- `${unique}` được thay bằng UUID mỗi lần tạo fixture; email có dạng `ae.<uuid>@example.com` nên chạy lại không bị trùng.
- `${email}`, `${password}` trong dữ liệu login được lấy từ tài khoản vừa seed bằng API. Password sai và kết quả mong đợi vẫn đọc từ file.
- Giữ mẫu email `ae.${unique}@example.com` trong sheet/file `users` để cơ chế dọn dẹp chỉ xóa tài khoản test do bộ này tạo.
- `data.format=both` chạy mỗi ca tài khoản một lần cho CSV và một lần cho XLS. Test sản phẩm chạy một lần; tìm kiếm luôn đọc `search.csv`.
- Dữ liệu XLS được lưu dưới dạng text để giữ số điện thoại và mã bưu chính bắt đầu bằng `0`. CSV hỗ trợ dấu phẩy trong ngoặc kép, escaped quote, BOM và multiline.
- Không điền mật khẩu cá nhân vào fixture. Đây là tài khoản demo tự sinh.

Để cập nhật dữ liệu: sửa CSV, rồi chạy `scripts/regenerate-xls.ps1`. Script tạo lại `accounts.xls` và kiểm tra các sheet có cùng dữ liệu với CSV. Cũng có thể sửa XLS trực tiếp nếu chỉ chạy định dạng XLS.

## 5. Báo cáo và tiêu chí đánh giá

- `target/surefire-reports/index.html`: báo cáo TestNG tương tác.
- `target/surefire-reports/emailable-report.html`: báo cáo HTML gọn.
- `target/surefire-reports/TEST-TestSuite.xml`: kết quả dùng cho CI.
- `target/artifacts/*.png` và `*.txt`: ảnh màn hình, URL và lỗi khi fail.

Mỗi test parametrized hiển thị tên nguồn dữ liệu và `caseId`; đối tượng dữ liệu không in mật khẩu qua `toString()`. Chi tiết sản phẩm xuất hiện thành từng lần gọi test với ID và tên sản phẩm. Lỗi cleanup làm build fail để không báo thành công khi tài khoản chưa được dọn dẹp.

Danh sách sản phẩm UI được so với `/api/productsList` theo tập ID, số lượng, tên và giá. Mỗi trang chi tiết kiểm tra tên, giá, danh mục, thương hiệu, tồn kho, tình trạng, ảnh, quantity và nút Add to cart. Với catalog 34 sản phẩm và `data.format=both`, suite UI có **65 lần gọi test**: 22 tài khoản, 35 sản phẩm và 8 tìm kiếm; số test chi tiết tự tăng/giảm theo catalog.

API là oracle cho danh mục, tên, giá, brand và category; availability `In Stock`, condition `New` và các ID mong đợi trong tìm kiếm là baseline hiện tại. Nếu dữ liệu demo thay đổi hợp lệ, cần xem xét cập nhật baseline. Một lỗi dữ liệu đồng thời ở UI và API có thể không được phát hiện bởi phép đối chiếu này.

Trình duyệt dùng `PageLoadStrategy.NONE`, sau đó chờ rõ ràng form/heading, trang cũ bị thay thế, phiên đăng nhập và ảnh tải thành công. Trang Products chờ HTML được phân tích xong (`readyState=interactive/complete`) để handler tìm kiếm ở cuối trang đã được gắn, không cần đợi sự kiện load hoặc các module ngoài trang. Request tới các nhà cung cấp quảng cáo và Cloudflare analytics đã liệt kê trong `BaseUiTest` được chặn. Nội dung chính, script ứng dụng và ảnh sản phẩm vẫn được tải bình thường. Suite không kiểm tra quảng cáo/thống kê truy cập. Cảnh báo CDP khi browser mới hơn Selenium không đồng nghĩa test fail; xem kết quả assertion và exit code của Maven.

Kết quả chạy thực tế của lần bàn giao nằm trong `VERIFICATION.md`.
