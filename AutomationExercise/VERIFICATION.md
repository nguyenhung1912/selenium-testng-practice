# Kết quả kiểm chứng ngày 03/12/2026

Môi trường: Windows 11, Chrome 158.0.8127.38, ChromeDriver 158.0.8127.107, JDK 25 biên dịch với `release=17`, Selenium 4.26.0. Thời gian bên dưới theo UTC+7 (Asia/Bangkok). Edge được cấu hình hỗ trợ nhưng chưa chạy kiểm chứng.

## 1. Register, Login, Logout — CSV và XLS

**22/22 pass** trong lượt UI đầy đủ. Đã chạy cùng các kịch bản bằng từng định dạng CSV và XLS: đăng ký mới, email trùng, validation, login đúng/sai/không tồn tại, logout và refresh sau logout. Không có lỗi lifecycle cleanup trong lượt này.

## 2. Danh sách và chi tiết tất cả sản phẩm

**26 pass, 9 fail, 0 skip / 35 ca**. Đã gọi test cho danh sách và toàn bộ **34 sản phẩm** của API catalog.

| Ca lỗi trong lượt đầy đủ | Quan sát |
|---|---|
| Catalog `PROD01` | Ảnh Winter Top (ID 5) không tải được; kiểm tra `naturalWidth > 0` hết 20 giây. |
| Chi tiết ID 6 | Không xuất hiện heading Products; screenshot xác nhận website trả trang **“This website is under heavy load (queue full)”**. |
| Chi tiết ID 28, 33 | Không xuất hiện heading chi tiết sản phẩm trong 20 giây. |
| Chi tiết ID 35, 43 | Không xuất hiện heading Products trong 20 giây. |
| Chi tiết ID 30 | Ảnh chi tiết không tải được trong 20 giây. |
| Chi tiết ID 29, 42 | `ElementClickInterceptedException` khi bố cục menu dịch chuyển trong lúc tải. Đã sửa hàm click sau lượt đầy đủ, xem mục 5. |

Các timeout không được đổi thành pass/skip. Ngoài trang quá tải đã xác nhận bằng screenshot, không suy diễn rằng mọi timeout đều có cùng nguyên nhân.

Bằng chứng tiêu biểu:

- [Ảnh trang báo queue full](target/artifacts/ProductTest-everyProductHasCorrectDetails-933d9436.png)
- [Ảnh sản phẩm Winter Top bị lỗi ảnh](target/artifacts/ProductTest-allProductsAppearOnProductsPage-49cedd5c.png)

## 3. Tìm kiếm sản phẩm

**5 pass, 3 fail, 0 skip / 8 ca**.

- Pass: thay từ khóa cũ bằng từ khóa mới; `BLUE TOP`; `Jeans`; `Blue`; từ khóa không có kết quả.
- Fail: ca xóa từ khóa và `Blue Top` không mở được heading Products; `blue top` không mở được phần Home trong thời gian chờ. Các ca này bị chặn ở bước mở trang, chưa chứng minh lỗi logic tìm kiếm.

## 4. Kiểm tra dữ liệu và biên dịch

**5/5 pass**, không mở trình duyệt. Kiểm tra CSV/XLS cùng dữ liệu; giữ số 0 đầu của phone/zipcode; CSV có BOM, dấu phẩy, escaped quote, multiline, ô trống cuối dòng; CSV sai cấu trúc báo lỗi; `toString()` của dữ liệu không in password.

`accounts.xls` có chữ ký nhị phân `D0-CF-11-E0-A1-B1-1A-E1`, không phải CSV đổi đuôi. Hai script PowerShell đã được kiểm tra cú pháp. Maven biên dịch thành công toàn bộ 20 lớp Java, gồm bản sửa click cuối.

Lệnh kiểm chứng dữ liệu:

```powershell
mvn -o test "-Dsuite=testng-data.xml" "-Dreport.folder=data-reports"
```

[Báo cáo dữ liệu](target/data-reports/index.html)

## 5. Tổng lượt UI và kiểm tra bản sửa click

Lượt đầy đủ chạy từ khoảng **07:40 đến 08:04**, bằng:

```powershell
mvn -o test "-Dreport.folder=final-ui-reports"
```

| Nhóm | Tổng | Pass | Fail | Skip |
|---|---:|---:|---:|---:|
| Register / Login / Logout | 22 | 22 | 0 | 0 |
| Products / Details | 35 | 26 | 9 | 0 |
| Search | 8 | 5 | 3 | 0 |
| **UI đầy đủ** | **65** | **53** | **12** | **0** |

**Lượt đầy đủ trả exit code 1, chưa đạt toàn bộ.** Số liệu trên được đọc trực tiếp từ `testng-results.xml`, giữ nguyên kết quả tại thời điểm chạy, trước bản sửa click cuối.

Sau đó đã sửa `BasePage.click`: thao tác click native nằm trong explicit wait; khi phần tử stale hoặc click bị phần tử khác chặn, tìm lại phần tử và chờ trong giới hạn cấu hình. Không dùng JavaScript click để bỏ qua lớp chặn và không tự chạy lại cả test khi fail.

Đã biên dịch và kiểm tra riêng ID 29 lúc khoảng **08:05**. Lượt này đi qua click Products và View Product, nhưng **vẫn fail** vì trang chi tiết chưa hiển thị heading trong 20 giây. URL đã chuyển tới `/product_details/29`, screenshot vẫn còn nội dung Products trong khi chờ điều hướng. Không còn lỗi click intercepted ở lượt kiểm tra này, nhưng **chưa xác nhận ca này pass end-to-end**, cũng chưa chạy lại toàn bộ suite sau bản sửa click. ID 42 chưa được kiểm tra riêng sau bản sửa.

- [Báo cáo UI đầy đủ](target/final-ui-reports/index.html)
- [Bản sao ở vị trí báo cáo mặc định](target/surefire-reports/index.html)
- [Báo cáo kiểm tra riêng ID 29](target/click-check-reports/index.html)
- [Ảnh của lượt kiểm tra ID 29](target/artifacts/ProductTest-everyProductHasCorrectDetails-3b8505bc.png)

Các lượt thử cấu hình chờ trang trước đó nằm trong `target/verification/`; không dùng các lượt này để cộng vào số liệu chính. Không tiếp tục chạy lặp toàn bộ suite để tìm một lượt xanh khi website đang phản hồi thiếu ổn định.

Để xác nhận toàn bộ bản hiện tại khi website hoạt động ổn định hơn, chạy lại `mvn test`. Các assertion về ảnh, dữ liệu và trạng thái đăng nhập vẫn được giữ nguyên.
