-- ==========================================
-- DUMMY DATA SEED SCRIPT (VIETNAMESE)
-- RUN THIS IN YOUR SQLITE CLIENT 
-- ==========================================

-- ==========================================
-- 1. CATEGORIES (10 records)
-- ==========================================
INSERT OR IGNORE INTO Categories (name, image) VALUES 
('Điện tử', 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRqpTNU5lexm5dImuFXFLphXFnAp3xUnjX-Jg&s'),
('Quần áo', 'https://img.magnific.com/free-photo/shop-clothing-clothes-shop-hanger-modern-shop-boutique_1150-8886.jpg?semt=ais_hybrid&w=740&q=80'),
('Sách', 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTsmi93MSf9YdgjakEqUxp4pUWe6zzAH-TDzw&s'),
('Nhà cửa & Đời sống', 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR-3hwx9v2bXE7WuVF5i107g0-xXymkzV4Geg&s'),
('Thể thao', 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQol07B6wF1VrdQWU5Ao1LlXmYNB36sP1NxnA&s'),
('Đồ chơi', 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQiSaeOquqHz-tZXe51ZNWoMcvQ__FTRD-TBQ&s'),
('Ô tô & Xe máy', 'https://cdn.dealerspike.com/imglib/v1/800x600/imglib/Assets/Blog/7f/c1/7fc1e617-c6e5-4a48-9655-d324a65072d0.jpeg'),
('Sức khỏe & Sắc đẹp', 'https://rhiannonbosse.com/wp-content/uploads/2020/03/RhisBeautyFaves3.jpg'),
('Bách hóa', 'https://mms.img.susercontent.com/vn-11134513-7r98o-lsv59biyphvo07@resize_ss1242x600!@crop_w1242_h600_cT'),
('Thú cưng', 'https://d3genk2jhzijgn.cloudfront.net/uploads/images/general/shutterstock_1364257328.jpg');

-- ==========================================
-- 2. PRODUCTS (20 records)
-- ==========================================
INSERT OR IGNORE INTO Products (name, price, image, description, categoryId) VALUES 
('iPhone 14 Pro Max 256GB', 25000000, 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR1XCs0qzs3qfdo7P_90wbsXjkwjbVFGS6SPA&s', 'Điện thoại thông minh cao cấp của Apple với camera xuất sắc.', 1),
('MacBook Pro 14 inch M2', 45000000, 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT7Zaueh02U5-lW1c0segRMYlrOS2v6vHYXKw&s', 'Laptop siêu mạnh mẽ dành cho dân đồ họa và lập trình.', 1),
('Áo thun nam Uniqlo AIRism', 250000, 'https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/474244/item/vngoods_07_474244_3x4.jpg?width=600', 'Áo thun công nghệ AIRism siêu nhẹ và làm mát cơ thể nhanh chóng.', 2),
('Áo khoác nỉ nữ Zara', 850000, 'https://static.zara.net/assets/public/3fd0/0a60/fb6a42c58a1c/f474bf625bb5/05879701712-e1/05879701712-e1.jpg?ts=1781091764651&w=352', 'Áo khoác thu đông ấm áp với phong cách thời trang hiện đại.', 2),
('Sách: Đắc Nhân Tâm (Dale Carnegie)', 105000, 'https://nxbhcm.com.vn/Image/Biasach/dacnhantam86.jpg', 'Cuốn sách hay nhất mọi thời đại về nghệ thuật thu phục lòng người.', 3),
('Sách: Nhà Giả Kim (Paulo Coelho)', 85000, 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQdfHb1uiNoV-jEjkXYn7L9g3HNUbk4YwqdQA&s', 'Tiểu thuyết kinh điển truyền cảm hứng về việc theo đuổi ước mơ.', 3),
('Nồi chiên không dầu Philips HD9252/90', 2100000, 'https://cdn.tgdd.vn/Products/Images/9418/234342/Philips-HD9252-90-0-600x600.jpg', 'Nồi chiên 4.1L công nghệ Rapid Air giảm 90% lượng mỡ.', 4),
('Chảo chống dính Sunhouse 28cm', 350000, 'https://sunhouse.com.vn/pic/product/images/chao-chong-dinh-sunhouse-cs28-002.jpg', 'Chảo sâu lòng chống dính siêu bền, chịu nhiệt tốt.', 4),
('Vợt cầu lông Yonex Astrox 99', 3200000, 'https://cdn.hstatic.net/products/200000174405/7dc835c2-d75e-4335-bbee-7b1e40f36a52_35b48ce66a59473681c53c72802e5417.png', 'Vợt cầu lông dành cho dân chuyên nghiệp, thiên công mạnh mẽ.', 5),
('Quả bóng đá Động Lực UHV 2.07', 850000, 'https://product.hstatic.net/1000288768/product/5_fd939c062d524778a45c9d5844f97ee2.png', 'Quả bóng thi đấu chính thức đạt tiêu chuẩn chất lượng FIFA.', 5),
('Mô hình LEGO Technic 42115', 8900000, 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQsJ3TiQ852PjukgGxIfxLO4hBBIe-oFqiSwg&s', 'Bộ siêu xe Lamborghini Sián FKP 37 cực đẹp cho người sưu tầm.', 6),
('Khối Rubik 3x3x3 GAN 11 M Pro', 1200000, 'https://rubikstore.vn/cdn/images/202107/goods_img/rubik-gan-11-m-pro-frosted-primary-stickerless-co-nam-cham-cao-cap-nhat-P1068-1627587613182.jpg', 'Khối Rubik có từ tính, mượt mà dành cho các speedcuber.', 6),
('Nhớt Motul 300V 10W40 1L', 420000, 'https://product.hstatic.net/200000692635/product/nhot_motul_300v_10w40_1l_phap_tem_3_lop__chinh_hang__36e59a3e481b493686d39d16390e952e_master.jpg', 'Nhớt tổng hợp toàn phần giúp tăng tốc và bảo vệ động cơ xe máy.', 7),
('Mũ bảo hiểm Fullface Royal M136', 650000, 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR6YVoj6q3_I1xpu3peUYkfaM5d0WPVMrX8Vw&s', 'Mũ bảo hiểm tem trơn, thiết kế góc cạnh phong cách thể thao.', 7),
('Sữa rửa mặt CeraVe Hydrating Cleanser', 380000, 'https://cdn.upharma.vn/unsafe/3840x0/filters:quality(90)/san-pham/21906.png', 'Sữa rửa mặt không tạo bọt, dưỡng ẩm tuyệt đối cho da khô và thường.', 8),
('Nước hoa nam Dior Sauvage EDP 100ml', 3500000, 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS2vvsnyeKRBynTr_1_i0O_-jXjSMUI0QI42g&s', 'Nước hoa mang mùi hương tươi mát, nam tính và vô cùng cuốn hút.', 8),
('Thùng 24 lon bia Heineken 330ml', 450000, 'https://salt.tikicdn.com/cache/w300/ts/product/e0/31/20/b949c14089eae43fe5676d0cb6f5789d.png', 'Thùng 24 lon bia Lager thượng hạng, hương vị tuyệt hảo.', 9),
('Nước giặt OMO Matic cửa trước 3.1kg', 210000, 'https://cdn.tgdd.vn/Products/Images/2464/222102/bhx/nuoc-giat-omo-matic-cua-tren-giup-quan-ao-sach-ban-khu-mui-toan-dien-tui-31kg-202407041429128597.jpg', 'Nước giặt diệt khuẩn chuyên dụng bảo vệ lồng giặt cửa trước.', 9),
('Hạt cho mèo con Royal Canin Kitten 2kg', 480000, 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRMCq1xgaBiZ1bShdZL--14rH5VTYYlJQgmeg&s', 'Hạt dinh dưỡng cân bằng và cao cấp nhất dành cho mèo con.', 10),
('Cát vệ sinh cho mèo Catsan 5L', 120000, 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTAT5I4l1PrKojFV6IMKoOezQSGNlHFrwAnZg&s', 'Cát vệ sinh siêu thấm hút, khóa chặt mùi hôi, không bụi.', 10);

-- ==========================================
-- 3. USERS (10 records)
-- IMPORTANT: The password for ALL these users is: password
-- ==========================================
INSERT OR IGNORE INTO Users (name, email, phone, password, avatar) VALUES 
('Nguyễn Văn A', 'nguyenvana@example.com', '0901112222', '$2a$10$vI8aWBnW3fID.ZQ4/zo1G.q1lRps.9cGLcZEiGDMVr5yUP1KUOYTa', 'https://via.placeholder.com/100/FF5733/FFFFFF?Text=A'),
('Trần Thị B', 'tranthib@example.com', '0902223333', '$2a$10$vI8aWBnW3fID.ZQ4/zo1G.q1lRps.9cGLcZEiGDMVr5yUP1KUOYTa', 'https://via.placeholder.com/100/33FF57/FFFFFF?Text=B'),
('Lê Văn C', 'levanc@example.com', '0903334444', '$2a$10$vI8aWBnW3fID.ZQ4/zo1G.q1lRps.9cGLcZEiGDMVr5yUP1KUOYTa', 'https://via.placeholder.com/100/3357FF/FFFFFF?Text=C'),
('Phạm Thị D', 'phamthid@example.com', '0904445555', '$2a$10$vI8aWBnW3fID.ZQ4/zo1G.q1lRps.9cGLcZEiGDMVr5yUP1KUOYTa', 'https://via.placeholder.com/100/FF33A1/FFFFFF?Text=D'),
('Hoàng Văn E', 'hoangvane@example.com', '0905556666', '$2a$10$vI8aWBnW3fID.ZQ4/zo1G.q1lRps.9cGLcZEiGDMVr5yUP1KUOYTa', 'https://via.placeholder.com/100/A133FF/FFFFFF?Text=E'),
('Ngô Thị F', 'ngothif@example.com', '0906667777', '$2a$10$vI8aWBnW3fID.ZQ4/zo1G.q1lRps.9cGLcZEiGDMVr5yUP1KUOYTa', 'https://via.placeholder.com/100/33FFF2/FFFFFF?Text=F'),
('Đặng Văn G', 'dangvang@example.com', '0907778888', '$2a$10$vI8aWBnW3fID.ZQ4/zo1G.q1lRps.9cGLcZEiGDMVr5yUP1KUOYTa', 'https://via.placeholder.com/100/FFB833/FFFFFF?Text=G'),
('Bùi Thị H', 'buithih@example.com', '0908889999', '$2a$10$vI8aWBnW3fID.ZQ4/zo1G.q1lRps.9cGLcZEiGDMVr5yUP1KUOYTa', 'https://via.placeholder.com/100/33FFB8/FFFFFF?Text=H'),
('Đỗ Văn I', 'dovani@example.com', '0909990000', '$2a$10$vI8aWBnW3fID.ZQ4/zo1G.q1lRps.9cGLcZEiGDMVr5yUP1KUOYTa', 'https://via.placeholder.com/100/000000/FFFFFF?Text=I'),
('Hồ Thị K', 'hothik@example.com', '0910001111', '$2a$10$vI8aWBnW3fID.ZQ4/zo1G.q1lRps.9cGLcZEiGDMVr5yUP1KUOYTa', 'https://via.placeholder.com/100/888888/FFFFFF?Text=K');

-- ==========================================
-- 4. CART (10 records)
-- ==========================================
INSERT OR IGNORE INTO Cart (userId, productId, quantity, price) VALUES 
(1, 1, 1, 25000000),
(1, 2, 2, 1500000),
(2, 3, 3, 200000),
(3, 4, 1, 850000),
(4, 5, 1, 150000),
(5, 6, 2, 250000),
(6, 7, 1, 450000),
(7, 8, 1, 120000),
(8, 9, 1, 1200000),
(9, 10, 4, 350000);

-- ==========================================
-- 5. ORDERS (10 records)
-- ==========================================
INSERT OR IGNORE INTO Orders (userId, date, totalAmount, status, address, paymentMethod) VALUES 
(1, '2023-10-01T10:00:00Z', 28000000, 'DELIVERED', '123 Trần Hưng Đạo, Quận 1, TP.HCM', 'CREDIT_CARD'),
(2, '2023-10-02T11:30:00Z', 600000, 'PENDING', '456 Lê Lợi, Quận 1, TP.HCM', 'COD'),
(3, '2023-10-03T14:15:00Z', 850000, 'SHIPPED', '789 Nguyễn Huệ, Quận 1, TP.HCM', 'CREDIT_CARD'),
(4, '2023-10-04T09:45:00Z', 150000, 'DELIVERED', '321 Hai Bà Trưng, Quận 3, TP.HCM', 'COD'),
(5, '2023-10-05T16:20:00Z', 500000, 'PENDING', '654 Điện Biên Phủ, Bình Thạnh, TP.HCM', 'CREDIT_CARD'),
(6, '2023-10-06T12:10:00Z', 450000, 'SHIPPED', '987 CMT8, Quận 10, TP.HCM', 'COD'),
(7, '2023-10-07T08:05:00Z', 120000, 'DELIVERED', '159 Phan Đăng Lưu, Phú Nhuận, TP.HCM', 'CREDIT_CARD'),
(8, '2023-10-08T18:50:00Z', 1200000, 'PENDING', '753 Võ Văn Ngân, Thủ Đức, TP.HCM', 'COD'),
(9, '2023-10-09T13:40:00Z', 1400000, 'SHIPPED', '951 Kha Vạn Cân, Thủ Đức, TP.HCM', 'CREDIT_CARD'),
(10, '2023-10-10T17:25:00Z', 25000000, 'DELIVERED', '357 Lê Văn Việt, Quận 9, TP.HCM', 'COD');

-- ==========================================
-- 6. ORDER DETAILS (10 records)
-- ==========================================
INSERT OR IGNORE INTO OrderDetails (orderId, productId, quantity, price) VALUES 
(1, 1, 1, 25000000),
(1, 2, 2, 1500000),
(2, 3, 3, 200000),
(3, 4, 1, 850000),
(4, 5, 1, 150000),
(5, 6, 2, 250000),
(6, 7, 1, 450000),
(7, 8, 1, 120000),
(8, 9, 1, 1200000),
(9, 10, 4, 350000);
