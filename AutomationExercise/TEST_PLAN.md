# Kế hoạch kiểm thử

## 1. Register, Login, Logout — CSV và XLS

Mỗi test độc lập, browser mới. Những ca cần tài khoản có sẵn dùng API tạo một tài khoản ngẫu nhiên trước khi kiểm tra UI. Cuối mỗi test xóa đúng fixture đã tạo. Không dùng tài khoản thật hoặc dùng chung tài khoản giữa test.

| ID | Ca kiểm thử | Bước chính | Kết quả mong đợi | Dữ liệu |
|---|---|---|---|---|
| REG01 | Đăng ký mới | Home → Signup/Login → nhập name/email → điền toàn bộ form → Create Account → Continue | Name/email truyền đúng; `ACCOUNT CREATED!`; `Logged in as` đúng tên | users, CSV + XLS |
| REG02 | Email đã tồn tại | Seed account → Signup bằng cùng email | `Email Address already exist!`; chưa đăng nhập | users, CSV + XLS |
| VALID01 | Tên đăng ký rỗng | Để trống name → Signup | Native validation tại name; vẫn ở `/login` | validation, CSV + XLS |
| VALID02 | Email đăng ký sai định dạng | Name hợp lệ, email `invalid-email` → Signup | Native validation tại email; vẫn ở `/login` | validation, CSV + XLS |
| LOGIN01 | Đăng nhập đúng | Seed account → Login bằng email/password trong dữ liệu | `Logged in as` đúng tên | login + users, CSV + XLS |
| LOGIN02 | Sai mật khẩu | Seed account → Login bằng password sai | `Your email or password is incorrect!`; chưa đăng nhập | login + users, CSV + XLS |
| LOGIN03 | Email không tồn tại | Login bằng email UUID chưa đăng ký | Thông báo sai credentials; vẫn ở `/login` | login, CSV + XLS |
| VALID03 | Password rỗng | Email hợp lệ, password rỗng → Login | Native validation tại password; chưa đăng nhập | validation, CSV + XLS |
| VALID04 | Email rỗng | Email rỗng, password có giá trị → Login | Native validation tại email; chưa đăng nhập | validation, CSV + XLS |
| VALID05 | Email login sai định dạng | Email không hợp lệ → Login | Native validation tại email; chưa đăng nhập | validation, CSV + XLS |
| LOGOUT01 | Đăng xuất | Seed account → Login → Logout → refresh | Đến `/login`, tên người dùng biến mất và refresh không khôi phục phiên | users, CSV + XLS |

Không assert chính xác chuỗi validation của browser vì chuỗi này phụ thuộc ngôn ngữ hệ điều hành. Kiểm tra `validity.valid=false`, có `validationMessage` và không rời trang login.

## 2. Tất cả sản phẩm và từng trang chi tiết

| ID | Ca kiểm thử | Bước chính | Kết quả mong đợi |
|---|---|---|---|
| PROD01 | Toàn bộ catalog | Home → Products; lấy tất cả card; đối chiếu API catalog | `All Products`; không thiếu/thừa/trùng ID; tên và giá chính xác; ảnh tải thành công; card và link chi tiết tồn tại |
| PROD02 | Chi tiết mọi sản phẩm | Với **mỗi ID** từ API: Home → Products → View Product | Đúng URL/ID; tên, giá, category, brand khớp API; `In Stock`, `New`; ảnh tải được; quantity mặc định 1; nút Add to cart enabled |

`PROD02` dùng DataProvider để báo cáo riêng từng sản phẩm. Không hard-code số lượng 34; API catalog không được rỗng hoặc chứa ID trùng. Không tính card overlay thành sản phẩm thứ hai.

## 3. Tìm kiếm sản phẩm

| ID | Từ khóa/thao tác | Kết quả mong đợi |
|---|---|---|
| SEARCH01 | `Blue Top` | ID 1 |
| SEARCH02 | `blue top` | ID 1, không phân biệt chữ hoa/thường |
| SEARCH03 | `BLUE TOP` | ID 1, không phân biệt chữ hoa/thường |
| SEARCH04 | `Jeans` | ID 33, 35, 37 — match một phần, nhiều kết quả |
| SEARCH05 | `Blue` | ID 1, 16, 21, 24, 37, 41, 43 |
| SEARCH06 | `zz_no_such_product_826491` | 0 card, không lẫn sản phẩm của catalog |
| SEARCH07 | Search `Blue Top`, xóa từ khóa, Search | Khôi phục toàn bộ catalog |
| SEARCH08 | Search `Blue Top`, sau đó `Jeans` | Kết quả mới thay thế kết quả cũ, đúng 3 ID Jeans |

Mỗi lần search chờ trang cũ được thay thế và heading `Searched Products` (từ khóa rỗng hiển thị `All Products`). Đối chiếu **toàn bộ tập ID và số lượng**, kiểm tra tên, giá, ảnh của từng kết quả. Ca không có kết quả không giả định website có thông báo `No results`.

## 4. Điều kiện chạy và đánh giá

- Entry: website/API khả dụng; Chrome/Edge có driver phù hợp; fixtures đọc được.
- Exit: mọi test được chọn và lifecycle cleanup đều pass; không có test skip do setup lỗi.
- Fail: assertion sai, API không khả dụng, browser không khởi tạo được, timeout hoặc cleanup lỗi. Không tự đổi fail thành skip và không tự retry.
- Không chạy song song: giảm xung đột tài nguyên và tải lên website demo công khai.
- Bằng chứng: TestNG HTML/XML, console PASS/FAIL, screenshot và URL khi fail.
- Ngoài phạm vi bài: giỏ hàng, checkout, thanh toán, tải, bảo mật và kiểm thử quảng cáo.
