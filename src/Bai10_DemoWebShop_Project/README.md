# Bài 10 — Dự án Kiểm thử Tự động Demo Web Shop

## Phạm vi (1 Website duy nhất — 7 Module nghiệp vụ lớn)

- **AUT**: [Demo Web Shop](https://demowebshop.tricentis.com) (website thương mại điện tử demo đầy đủ tính năng, không bị chặn CAPTCHA/OTP).
- **Kiến trúc**: Page Object Model (10 Page Objects) + Data-Driven Testing (Excel 5 sheet + Properties) + ExtentReports 5 HTML + Screenshot Base64 khi fail + tái sử dụng tầng `common/`.

| # | Module | Phạm vi kiểm thử | Số TC |
|---|---|---|---:|
| 1 | `Dws_01_RegisterTest` | Đăng ký mới + xác minh đăng nhập lại, trùng email, validation 4 lỗi (Excel) | 6 |
| 2 | `Dws_02_LoginTest` | Đăng nhập & Logout, sai mật khẩu, email không tồn tại, sai định dạng (Excel + minh họa `Run=N`) | 4 |
| 3 | `Dws_03_SearchAndCatalogTest` | Tìm kiếm cơ bản (Excel), Advanced Search (danh mục + khoảng giá), Sort 4 chiều (Giá/Tên), ViewMode Grid/List & Page Size | 8 |
| 4 | `Dws_04_ProductWishlistCompareTest` | Chi tiết sản phẩm, Wishlist (thêm/cập nhật/chuyển sang Cart/xóa), Compare Products (so sánh 2 SP/xóa/Clear list) | 5 |
| 5 | `Dws_05_ShoppingCartTest` | Thêm 1–3 sản phẩm (Excel), cập nhật SL & SubTotal, xóa 1/toàn bộ, giữ giỏ sau F5, Coupon/Gift Card lỗi, Terms of Service popup | 9 |
| 6 | `Dws_06_CheckoutE2ETest` | Checkout E2E 6 bước (COD & Check/Money Order), đối chiếu SubTotal + Shipping + Payment Fee = Order Total, kiểm tra Order History, validation địa chỉ (Excel) | 3 |
| 7 | `Dws_07_MyAccountTest` | Cập nhật Customer Info (persist sau F5), Thêm/Chỉnh sửa Addresses (persist sau F5), Đổi mật khẩu & kiểm chứng mật khẩu cũ/mới | 3 |
| **Tổng** | | **7 Module toàn diện** | **38** |

## Chạy bằng Maven

```powershell
mvn test "-DsuiteXmlFile=testng_bai10.xml" "-Dheadless=true"
```

- Báo cáo HTML: `test-output/Bai10_Report/Bai10_ExtentReport.html`
- Kết quả Excel: `test-output/Bai10_Report/Bai10_TestData_Result.xlsx`
