# BẢNG DANH SÁCH TEST CASE (CUSTOMER REGISTRATION)

Dưới đây là tài liệu đặc tả các kịch bản kiểm thử (Test Cases) cho luồng Đăng ký tài khoản khách hàng, áp dụng các kỹ thuật thiết kế phân tích phân vùng tương đương (Equivalence Partitioning) và phân tích giá trị biên (Boundary Value Analysis).

## Phân loại ký hiệu kịch bản
* **Positive (Hợp lệ):** Kiểm tra luồng xử lý thành công khi mọi dữ liệu đầu vào đều đạt chuẩn.
* **Negative (Không hợp lệ):** Kiểm tra khả năng bắt lỗi của hệ thống đối với định dạng dữ liệu sai, dữ liệu trống hoặc lỗi nghiệp vụ.
* **Boundary (Cận biên):** Kiểm tra các điểm ngưỡng nhạy cảm (Độ dài chuỗi tối đa/tối thiểu, độ dài số điện thoại/CCCD).

---

| ID | Trường kiểm thử | Phân loại | Mô tả kịch bản (Scenario) | Dữ liệu đầu vào (Input) | Kết quả mong đợi (Expected Result) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | Toàn bộ | Positive | Đăng ký thành công với tất cả thông tin hợp lệ | fullName: "Lê Trung Đông"<br>email: "dong.lt@gmail.com"<br>phone: "0912345678"<br>citizenId: "001204001234" | Hệ thống trả về `200 OK` hoặc `201 Created`, lưu database thành công và trả về thông tin khách hàng. |
| **TC-02** | fullName | Negative | Để trống tên hoặc chỉ chứa khoảng trắng | fullName: "" hoặc "   " | Báo lỗi: "Họ và tên không được để trống". |
| **TC-03** | fullName | Boundary | Tên quá ngắn (Chỉ có 1 ký tự) | fullName: "N" | Báo lỗi: "Họ và tên phải từ 2 đến 50 ký tự". |
| **TC-04** | fullName | Boundary | Tên quá dài (Vượt quá 50 ký tự) | fullName: "Nguyễn Hoàng Phan Anh Thư Vương Trần Lê Ngô Huỳnh Bùi Phước" (51 ký tự) | Báo lỗi: "Họ và tên phải từ 2 đến 50 ký tự". |
| **TC-05** | fullName | Negative | Tên chứa ký tự số hoặc các ký tự đặc biệt | fullName: "Nguyễn Văn A123" hoặc "Trần @ Hùng" | Báo lỗi: "Họ và tên không được chứa số hoặc ký tự đặc biệt". |
| **TC-06** | email | Negative | Để trống trường thông tin email | email: "" | Báo lỗi: "Email không được để trống". |
| **TC-07** | email | Negative | Sai định dạng email quy chuẩn (Thiếu ký tự @ hoặc thiếu phần domain) | email: "dong.lt.gmail.com" hoặc "dong@gmail" | Báo lỗi: "Email không đúng định dạng". |
| **TC-08** | email | Negative | Email đã được đăng ký trước đó (Trùng lặp dữ liệu) | email: "existed@gmail.com" | Báo lỗi: "Email đã được đăng ký". |
| **TC-09** | phone | Negative | Để trống số điện thoại di động | phone: "" | Báo lỗi: "Số điện thoại không được để trống". |
| **TC-10** | phone | Boundary | Số điện thoại thiếu số (9 chữ số) hoặc thừa số (11 chữ số) | phone: "091234567" hoặc "09123456789" | Báo lỗi: "Số điện thoại phải bao gồm đúng 10 chữ số". |
| **TC-11** | phone | Negative | Số điện thoại sai đầu số quy định của các nhà mạng Việt Nam | phone: "0123456789" hoặc "0243123456" | Báo lỗi: "Số điện thoại không đúng đầu số nhà mạng VN". |
| **TC-12** | phone | Negative | Số điện thoại đã được đăng ký trước đó (Trùng lặp dữ liệu) | phone: "0987654321" | Báo lỗi: "Số điện thoại đã được đăng ký". |
| **TC-13** | citizenId | Negative | Để trống số CCCD | citizenId: "" | Báo lỗi: "Số CCCD không được để trống". |
| **TC-14** | citizenId | Boundary | Số CCCD không đúng 12 chữ số (Thiếu hoặc thừa ký số) | citizenId: "00120400123" (11 số) hoặc "0012040012345" (13 số) | Báo lỗi: "Số CCCD phải bao gồm đúng 12 chữ số". |
| **TC-15** | citizenId | Negative | Số CCCD chứa các ký tự chữ hoặc ký tự đặc biệt | citizenId: "00120400123A" | Báo lỗi: "Số CCCD chỉ được phép chứa các chữ số". |
| **TC-16** | citizenId | Negative | Số CCCD đã tồn tại trên một tài khoản khác (Trùng lặp dữ liệu) | citizenId: "001204009999" | Báo lỗi: "Số CCCD đã tồn tại". |