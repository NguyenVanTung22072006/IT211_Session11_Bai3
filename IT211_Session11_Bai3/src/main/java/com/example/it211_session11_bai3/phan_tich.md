# Phần 1 - Phân tích logic

## Kịch bản

* Người dùng A thêm sản phẩm X với số lượng `5`.
* Tồn kho ban đầu của sản phẩm X là `8`.
* Người dùng B mua `3` sản phẩm X.
* Tồn kho còn lại chỉ còn `5`.
* Người dùng A tiếp tục cập nhật giỏ hàng thành `7` sản phẩm.

---

# Các lỗi tiềm ẩn có thể xảy ra

## 1. Vượt quá tồn kho

Nếu `ShoppingCartService` không kiểm tra tồn kho mới nhất:

* Hệ thống vẫn cho phép cập nhật thành `7`.
* Dẫn đến bán vượt số lượng thực tế (overselling).

---

## 2. Dữ liệu không đồng bộ

Giỏ hàng của người dùng A đang lưu số lượng cũ:

* Trong khi tồn kho sản phẩm đã thay đổi do người dùng B mua.

Nếu không reload dữ liệu mới từ database:

* Giỏ hàng sẽ chứa dữ liệu sai.

---

## 3. Giá sản phẩm không cập nhật

Nếu giỏ hàng dùng giá cũ:

* Tổng tiền có thể sai khi giá sản phẩm đã thay đổi.

Theo nghiệp vụ:

* Phải luôn lấy giá hiện hành của sản phẩm.

---

## 4. Sản phẩm bị xóa khỏi hệ thống

Nếu sản phẩm X đã bị xóa nhưng vẫn tồn tại trong giỏ:

* Có thể gây lỗi `NullPointerException`.
* Hoặc không thể cập nhật/xóa khỏi giỏ hàng.

Cần xử lý rõ ràng:

* Báo lỗi phù hợp.
* Hoặc tự động xóa sản phẩm khỏi giỏ.

---

## 5. Số lượng không hợp lệ

Nếu người dùng cập nhật:

* `0`
* hoặc số âm

mà hệ thống không kiểm tra:

* Giỏ hàng sẽ chứa dữ liệu không hợp lệ.

---

# Ngoại lệ có thể xảy ra

* `IllegalArgumentException`
* `IllegalStateException`
* `NullPointerException`

nếu service không được kiểm thử và xử lý logic đầy đủ.
