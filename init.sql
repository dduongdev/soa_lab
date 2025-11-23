-- Tạo database cho user-service
CREATE DATABASE IF NOT EXISTS users_db;

-- Tạo database cho product-service
CREATE DATABASE IF NOT EXISTS products_db;

CREATE DATABASE IF NOT EXISTS orders_db;

CREATE DATABASE IF NOT EXISTS reports_db;

-- (Optional but Recommended) Tạo người dùng riêng cho mỗi service
-- Tạo user cho user-service và cấp quyền trên users_db
CREATE USER 'user_service_user'@'%' IDENTIFIED BY 'root'; -- Đổi 'password' thành một mật khẩu an toàn
GRANT ALL PRIVILEGES ON users_db.* TO 'user_service_user'@'%';

-- Tạo user cho product-service và cấp quyền trên products_db
CREATE USER 'product_service_user'@'%' IDENTIFIED BY 'root'; -- Đổi 'password' thành một mật khẩu an toàn
GRANT ALL PRIVILEGES ON products_db.* TO 'product_service_user'@'%';

-- Tạo user cho product-service và cấp quyền trên orders_db
CREATE USER 'order_service_user'@'%' IDENTIFIED BY 'root'; -- Đổi 'password' thành một mật khẩu an toàn
GRANT ALL PRIVILEGES ON products_db.* TO 'order_service_user'@'%';

-- Áp dụng các thay đổi về quyền
FLUSH PRIVILEGES;