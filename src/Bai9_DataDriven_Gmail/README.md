# Bài 9 - Data-driven testing trên Gmail Demo

AUT là `aut/gmail_demo.html`, được dùng thay Gmail thật để tránh chặn đăng nhập tự động/2FA.

## Phạm vi (Đúng 3 tính năng yêu cầu)

1. **`Bai9_ComposeEmailTest`** *(Tester 1 — sheet `ComposeEmail`)*: Mở Gmail → Login → Soạn email, viết nội dung, thêm tệp đính kèm → Send email → Kiểm tra Sent → Logout (nhiều user & tham số).
2. **`Bai9_CreateContactTest`** *(Tester 2 — sheet `CreateContact`)*: Mở Gmail → Login → Chọn Contacts → Tạo contact → Save → Kiểm tra dữ liệu/validation → Logout (nhiều user & tham số).
3. **`Bai9_ReceiveEmailTest`** *(Tester 3 — sheet `ReceiveEmail` + `config.properties`)*:
   - Data-driven Excel: nhiều user Login → Kiểm tra email → Đọc email & tệp đính kèm → Kiểm tra trạng thái đã đọc → Logout.
   - Data-driven Properties: tài khoản A gửi thư cho B (cấu hình trong `config.properties`) → B đăng nhập kiểm tra & đọc thư → Logout.

## Chạy

```powershell
mvn test "-DsuiteXmlFile=testng_bai9.xml" "-Dheadless=true"
```

- Input Excel: `testdata/GmailTestData.xlsx` (3 sheet: `ComposeEmail`, `CreateContact`, `ReceiveEmail`).
- Cấu hình: `testdata/config.properties` (ghi đè được bằng `-Dbrowser=... -Dheadless=true`).
- Output Excel: `test-output/Bai9_Result/GmailTestData_Result.xlsx`.
