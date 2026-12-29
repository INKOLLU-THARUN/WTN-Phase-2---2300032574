-- Isolated MySQL databases for each independent Spring Boot microservice
CREATE DATABASE IF NOT EXISTS agri_auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS agri_user_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS agri_product_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS agri_inventory_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS agri_pricing_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS agri_order_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS agri_logistics_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS agri_payment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS agri_notification_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS agri_ai_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON agri_auth_db.* TO 'agri_user'@'%';
GRANT ALL PRIVILEGES ON agri_user_db.* TO 'agri_user'@'%';
GRANT ALL PRIVILEGES ON agri_product_db.* TO 'agri_user'@'%';
GRANT ALL PRIVILEGES ON agri_inventory_db.* TO 'agri_user'@'%';
GRANT ALL PRIVILEGES ON agri_pricing_db.* TO 'agri_user'@'%';
GRANT ALL PRIVILEGES ON agri_order_db.* TO 'agri_user'@'%';
GRANT ALL PRIVILEGES ON agri_logistics_db.* TO 'agri_user'@'%';
GRANT ALL PRIVILEGES ON agri_payment_db.* TO 'agri_user'@'%';
GRANT ALL PRIVILEGES ON agri_notification_db.* TO 'agri_user'@'%';
GRANT ALL PRIVILEGES ON agri_ai_db.* TO 'agri_user'@'%';
FLUSH PRIVILEGES;
