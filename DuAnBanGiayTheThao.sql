use master
go 


drop database DuAnBanGiayTheThao


create database DuAnBanGiayTheThao;
go
use DuAnBanGiayTheThao 
go

sp_help 'KhachHang'

create table KhachHang(
ID_KhachHang int identity(1,1) primary key,
MaKhachHang AS ('KH' + 
				CASE 
		WHEN ID_KhachHang <10 THEN '00' + CAST (ID_KhachHang AS VARCHAR)
		WHEN ID_KhachHang <100 THEN '0' + CAST (ID_KhachHang AS VARCHAR)
		ELSE CAST (ID_KhachHang AS VARCHAR)
		END
		) PERSISTED,
TenKhachHang nvarchar(100),
SoDienThoai varchar(10),
DiaChi nvarchar(50),
TrangThai bit,
GioiTinh bit,--thêm
NgaySinh date--thêm
)
go


create table Voucher(
ID_Voucher int identity(1,1) primary key,
MaVoucher varchar(10),
TenVoucher nvarchar(100),
PhanTramGiamGia nvarchar(50),
SoTienGiamGia varchar(50),
GiamGiaToiDa nvarchar(50),
NgayBatDau date,
NgayKetThuc date,
TrangThai bit, 
SoLuong int
)
go

create table NhanVien(
ID_NhanVien int identity(1,1) primary key,
MaNhanVien AS ('NV' + 
				CASE 
		WHEN ID_NhanVien <10 THEN '00' + CAST (ID_NhanVien AS VARCHAR)
		WHEN ID_NhanVien <100 THEN '0' + CAST (ID_NhanVien AS VARCHAR)
		ELSE CAST (ID_NhanVien AS VARCHAR)
		END
		) PERSISTED,
TenNhanVien nvarchar(100),
TenDangNhap nvarchar(50),
MatKhau nvarchar(50) default 'password123',
Email varchar(50),
SoDienThoai varchar(10),
ChucVu nvarchar(50),
TrangThai bit,
GioiTinh bit, --thêm
NgaySinh date --thêm
)
go


create table HoaDon(
ID_HoaDon int identity(1,1) primary key,
ID_KhachHang int foreign key references KhachHang(ID_KhachHang),
ID_Voucher int foreign key references Voucher(ID_Voucher),
ID_NhanVien int foreign key references NhanVien(ID_NhanVien),
TongTienThanhToan float,
NgayTao date,
TrangThai bit,
TenKhachHang nvarchar(50),--Thêm
TenNhanVien nvarchar(50),--Thêm
MaHoaDon UNIQUEIDENTIFIER DEFAULT NEWID(),
MaHoaDon1 AS (
        'HD' + 
        CASE 
            WHEN ID_HoaDon < 10 THEN '00' + CAST(ID_HoaDon AS VARCHAR)
            WHEN ID_HoaDon < 100 THEN '0' + CAST(ID_HoaDon AS VARCHAR)
            ELSE CAST(ID_HoaDon AS VARCHAR)
        END
    ) PERSISTED
)
go


create table Mau(
ID_Mau int identity(1,1) primary key,
MaMau AS ('M' + 
		CASE 
		WHEN ID_Mau <10 THEN '00' + CAST (ID_Mau AS VARCHAR)
		WHEN ID_Mau <100 THEN '0' + CAST (ID_Mau AS VARCHAR)
		ELSE CAST (ID_Mau AS VARCHAR)
		END
		) PERSISTED,
TenMau nvarchar(100),
TrangThai bit
)
go
create table Size(
ID_Size int identity(1,1) primary key,
MaSize AS ('SZ' + 
			CASE 
		WHEN ID_Size <10 THEN '00' + CAST (ID_Size AS VARCHAR)
		WHEN ID_Size <100 THEN '0' + CAST (ID_Size AS VARCHAR)
		ELSE CAST (ID_Size AS VARCHAR)
		END
		) PERSISTED,
TenSize nvarchar(100),
TrangThai bit
)
go

create table GiamGia(
ID_GiamGia int identity(1,1) primary key,
MaGiamGia varchar(10),
PhanTramGiamGia float,
NgayBatDau date,
NgayKetThuc date,
TrangThai bit
)
go


create table ChatLieu(
ID_ChatLieu int identity(1,1) primary key,
MaChatLieu AS ('CL' + 
				CASE 
		WHEN ID_ChatLieu <10 THEN '00' + CAST (ID_ChatLieu AS VARCHAR)
		WHEN ID_ChatLieu <100 THEN '0' + CAST (ID_ChatLieu AS VARCHAR)
		ELSE CAST (ID_ChatLieu AS VARCHAR)
		END
		) PERSISTED,
TenChatLieu nvarchar(100),
TrangThai bit
)
go

create table DeGiay(
ID_DeGiay int identity(1,1) primary key,
MaDeGiay AS ('DG' + 
				CASE 
		WHEN ID_DeGiay <10 THEN '00' + CAST (ID_DeGiay AS VARCHAR)
		WHEN ID_DeGiay <100 THEN '0' + CAST (ID_DeGiay AS VARCHAR)
		ELSE CAST (ID_DeGiay AS VARCHAR)
		END
		) PERSISTED,
TenDeGiay nvarchar(100),
TrangThai bit
)
go

create table NhaCungCap(
ID_NhaCungCap int identity(1,1) primary key,
MaNhaCungCap AS ('NCC' + 
					CASE 
		WHEN ID_NhaCungCap <10 THEN '00' + CAST (ID_NhaCungCap AS VARCHAR)
		WHEN ID_NhaCungCap <100 THEN '0' + CAST (ID_NhaCungCap AS VARCHAR)
		ELSE CAST (ID_NhaCungCap AS VARCHAR)
		END
		) PERSISTED,
TenNhaCungCap nvarchar(100),
Email varchar(50),
SoDienThoai varchar(10),
DiaChi nvarchar(100),
TrangThai bit
)
go

create table DanhMucSanPham(
ID_DanhMuc int identity(1,1) primary key,
MaDanhMuc AS ('DM' + 
				CASE 
		WHEN ID_DanhMuc <10 THEN '00' + CAST (ID_DanhMuc AS VARCHAR)
		WHEN ID_DanhMuc <100 THEN '0' + CAST (ID_DanhMuc AS VARCHAR)
		ELSE CAST (ID_DanhMuc AS VARCHAR)
		END
		) PERSISTED,
TenDanhMuc nvarchar(100),
TrangThai bit
)
go


create table SanPham(
ID_SanPham int identity(1,1) primary key,
MaSanPham AS ('SP' + 
				CASE 
		WHEN ID_SanPham <10 THEN '00' + CAST (ID_SanPham AS VARCHAR)
		WHEN ID_SanPham <100 THEN '0' + CAST (ID_SanPham AS VARCHAR)
		ELSE CAST (ID_SanPham AS VARCHAR)
		END
		) PERSISTED,
TenSanPham nvarchar(100),
TrangThai bit,
ID_NhaCungCap int foreign key references NhaCungCap(ID_NhaCungCap),
ID_DanhMucSanPham int foreign key references DanhMucSanPham(ID_DanhMuc)
)
go

create table SanPhamChiTiet(
ID_SanPhamChiTiet int identity(1,1) primary key,
ID_SanPham int foreign key references SanPham(ID_SanPham),
ID_Mau int foreign key references Mau(ID_Mau),
ID_Size int foreign key references Size(ID_Size),
ID_GiamGia int foreign key references GiamGia(ID_GiamGia),
ID_ChatLieu int foreign key references ChatLieu(ID_ChatLieu),
ID_DeGiay int foreign key references DeGiay(ID_DeGiay),
MaSanPhamChiTiet AS ('SPCT' + 
						CASE 
		WHEN ID_SanPhamChiTiet <10 THEN '00' + CAST (ID_SanPhamChiTiet AS VARCHAR)
		WHEN ID_SanPhamChiTiet <100 THEN '0' + CAST (ID_SanPhamChiTiet AS VARCHAR)
		ELSE CAST (ID_SanPhamChiTiet AS VARCHAR)
		END
		) PERSISTED,
TenSanPham nvarchar(100),
Gia float,
SoLuong int,
TrangThai bit
)
go

create table ChiTietHoaDon(
ID_ChiTietHoaDon int identity(1,1) primary key,
ID_HoaDon int foreign key references HoaDon(ID_HoaDon),
ID_SanPhamChiTiet int foreign key references SanPhamChiTiet(ID_SanPhamChiTiet),
SoLuong int,
Gia float, -- giữ lại giá gốc
--GiaThucTe float, -- thêm cột này để lưu giá sản phẩm tại thời điểm thanh toán
TrangThai bit
)
go

------------------
/* Thủ tục xóa hóa đơn và chi tiết hóa đơn */
CREATE PROCEDURE DeleteHoaDonBanHang @id int
AS
BEGIN
    DELETE FROM ChiTietHoaDon WHERE ID_HoaDon = @id;
    DELETE FROM HoaDon WHERE ID_HoaDon = @id;
END;
GO

/* Thủ tục lấy MaVoucher từ HoaDon dựa vào ID_HoaDon */
CREATE PROCEDURE GetMaVoucherByHoaDonID @HoaDonID int
AS
BEGIN
    SELECT vc.MaVoucher 
    FROM HoaDon hd
    INNER JOIN Voucher vc ON vc.ID_Voucher = hd.ID_Voucher 
    WHERE hd.ID_HoaDon = @HoaDonID;
END;
GO

--trigger tự động insert tên khách hàng và tên nhân viên cứng
CREATE TRIGGER trg_InsertHoaDon
ON HoaDon
AFTER INSERT
AS
BEGIN
    UPDATE H
     SET 
        -- Thiết lập giá trị TenKhachHang trong bảng HoaDon bằng giá trị từ bảng KhachHang
        TenKhachHang = K.TenKhachHang,
        -- Thiết lập giá trị TenNhanVien trong bảng HoaDon bằng giá trị từ bảng NhanVien
        TenNhanVien = N.TenNhanVien
    FROM 
        HoaDon H -- Bảng HoaDon sẽ được cập nhật
    INNER JOIN 
        inserted I ON H.ID_HoaDon = I.ID_HoaDon -- Kết nối với bảng tạm thời 'inserted' để lấy các bản ghi vừa được chèn
    INNER JOIN 
        KhachHang K ON I.ID_KhachHang = K.ID_KhachHang -- Kết nối với bảng KhachHang để lấy tên khách hàng
    INNER JOIN 
        NhanVien N ON I.ID_NhanVien = N.ID_NhanVien; -- Kết nối với bảng NhanVien để lấy tên nhân viên
END
--trigger tự động insert tên khách hàng và tên nhân viên cứng


/*chạy cuối*/
create view V_SanPham as
select MaSanPham,TenSanPham,dmsp.TenDanhMuc as DanhMucSanPham ,ncc.TenNhaCungCap as NhaCungCap,sp.TrangThai as TrangThai from SanPham sp
join NhaCungCap ncc on ncc.ID_NhaCungCap = sp.ID_NhaCungCap
join DanhMucSanPham dmsp on dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham
/* chạy cuối*/



--không cần chạy(nháp để code trong netbeans)
create procedure DeleteHoaDonBanHang @id int
as
begin
     delete from ChiTietHoaDon where ID_HoaDon = @id
	 delete from HoaDon where ID_HoaDon = @id
end

select 
      vc.MaVoucher from HoaDon hd
	  inner join Voucher vc on vc.ID_Voucher = hd.ID_Voucher 
	  where hd.ID_HoaDon = ?
--không cần chạy


--Bắt đầu insert từ đây

	   -- Insert vào bảng NhanVien
	   INSERT INTO NhanVien (TenNhanVien, TenDangNhap, MatKhau, Email, SoDienThoai, ChucVu, TrangThai, GioiTinh, NgaySinh)
VALUES 
    (N'Nguyễn Bá Đoàn', N'doanNguyen', N'doan123', 'nguyenbadoan.qc2005@gmail.com', '0912345678', N'Quản lý', 1, 1, '1990-01-01'),
    (N'Lê Thị B', N'lethi_b', N'password456', 'lethib@example.com', '0912345679', N'Nhân viên', 1, 0, '1992-02-02'),
    (N'Nguyễn Đức Cường', N'ducCuong', N'duccuong123', 'duccuongkun@gmail.com', '0912345680', N'Quản lý', 1, 1, '1993-03-03'),
    (N'Nguyễn Quang Huy', N'quangHuy', N'password101', 'qhuy20042005@gmail.com', '0912345681', N'Quản lý', 1, 0, '1994-04-04'),
    (N'Đinh Trí Nhật Hùng', N'nhatHung_e', N'password202', 'hungdtnph52072@gmail.com', '0912345682', N'Nhân viên', 1, 1, '1995-05-05'),
    (N'Hoàng Trung Kiên', N'kientrung', N'password303', 'kienhtph39336@fpt.edu.vn', '0912345683', N'Nhân viên', 1, 1, '1996-06-06'),
    (N'Trần Văn G', N'tranvg', N'password404', 'tranvg@example.com', '0912345684', N'Nhân viên', 1, 1, '1997-07-07'),
    (N'Phạm Văn H', N'phamvh', N'password505', 'phamvh@example.com', '0912345685', N'Nhân viên', 1, 1, '1989-08-08');


--	UPDATE NhanVien
--SET ChucVu = N'Nhân viên'
--WHERE ChucVu <> N'Quản lý';


	INSERT INTO KhachHang (TenKhachHang, SoDienThoai, DiaChi, TrangThai, GioiTinh, NgaySinh)
VALUES 
    (N'Trần Văn C', '0987654321', N'Hà Nội', 1, 1, '1995-03-03'),
    (N'Phạm Thị D', '0987654322', N'Hồ Chí Minh', 1, 0, '1996-04-04'),
    (N'Nguyễn Văn I', '0987654323', N'Đà Nẵng', 1, 1, '1994-05-05'),
    (N'Lê Thị J', '0987654324', N'Huế', 1, 0, '1992-06-06'),
    (N'Trần Văn K', '0987654325', N'Cần Thơ', 1, 1, '1990-07-07'),
    (N'Phạm Thị L', '0987654326', N'Nha Trang', 1, 0, '1993-08-08'),
    (N'Nguyễn Văn M', '0987654327', N'Vinh', 1, 1, '1988-09-09'),
    (N'Lê Thị N', '0987654328', N'Thuận An', 1, 0, '1991-10-10');



	   -- Insert vào bảng Voucher
	   INSERT INTO Voucher (MaVoucher, TenVoucher, PhanTramGiamGia, GiamGiaToiDa, NgayBatDau, NgayKetThuc, TrangThai, SoLuong)
VALUES 
    ('VC01', N'Giảm giá 10%', '10', '100000',  '2024-11-25', '2024-12-30', 1, 100),
    ('VC02', N'Giảm giá 15%', '15', '150000',  '2024-11-25', '2024-12-30', 1, 50),
    ('VC03', N'Giảm giá 20%', '20', '200000',  '2024-11-25', '2024-12-30', 1, 30),
    ('VC04', N'Giảm giá 100k', '0', '100000',  '2024-11-25', '2024-12-30', 1, 20),
    ('VC05', N'Giảm giá 30%', '30', '300000',  '2024-11-25', '2024-12-30', 1, 10),
    ('VC06', N'Giảm giá 35%', '35', '350000',  '2024-11-25', '2024-12-30', 1, 5),
    ('VC07', N'Giảm giá 40%', '40', '400000',  '2024-11-25', '2024-12-30', 1, 3),
    ('VC08', N'Giảm giá 50%', '50', '500000',  '2024-11-25', '2024-12-30', 1, 2);



	   	   -- Insert vào bảng HoaDon
	INSERT INTO HoaDon (ID_KhachHang, ID_Voucher, ID_NhanVien, TongTienThanhToan, NgayTao, TrangThai)
VALUES 
    (1, 1, 1, 450000, '2024-10-01', 1),
    (2, 2, 1, 2000000, '2024-10-02', 1),
    (3, 3, 1, 1500000, '2024-10-03', 1),
    (4, 4, 1, 2500000, '2024-10-04', 1),
    (5, 5, 1, 1200000, '2024-10-05', 1),
    (6, 6, 6, 3000000, '2024-10-06', 1),
    (7, 7, 7, 1800000, '2024-10-07', 1),
    (8, 8, 8, 2200000, '2024-10-08', 1);


	   	   -- Insert vào bảng Mau
INSERT INTO Mau (TenMau, TrangThai)
VALUES (N'Đỏ', 1),
       (N'Xanh', 1),
       (N'Vàng', 1),
       (N'Đen', 1),
       (N'Tráng', 1),
       (N'Tím', 1),
       (N'Hồng', 1),
       (N'Nâu', 1);


	   -- Insert vào bảng Size
INSERT INTO Size (TenSize, TrangThai)
VALUES (N'36', 1),
       (N'37', 1),
       (N'38', 1),
       (N'39', 1),
       (N'40', 1),
       (N'41', 1),
       (N'42', 1),
       (N'43', 1);

	   -- Insert vào bảng GiamGia
--INSERT INTO GiamGia (MaGiamGia, PhanTramGiamGia, NgayBatDau, NgayKetThuc, TrangThai)
--VALUES ('GG01', 10, '2024-09-01', '2024-09-30', 1),
--       ('GG02', 15, '2024-09-01', '2024-09-30', 1),
--       ('GG03', 20, '2024-09-01', '2024-09-30', 1),
--       ('GG04', 25, '2024-09-01', '2024-09-30', 1),
--       ('GG05', 30, '2024-09-01', '2024-09-30', 1),
--       ('GG06', 35, '2024-09-01', '2024-09-30', 1),
--       ('GG07', 40, '2024-09-01', '2024-09-30', 1),
--       ('GG08', 50, '2024-09-01', '2024-09-30', 1);

	   	   -- Insert vào bảng GiamGia
INSERT INTO GiamGia (MaGiamGia, PhanTramGiamGia, NgayBatDau, NgayKetThuc, TrangThai)
VALUES ('GG01', 0, '2024-09-01', '2024-09-30', 1),
       ('GG02', 0, '2024-09-01', '2024-09-30', 1),
       ('GG03', 0, '2024-09-01', '2024-09-30', 1),
       ('GG04', 0, '2024-09-01', '2024-09-30', 1),
       ('GG05', 0, '2024-09-01', '2024-09-30', 1),
       ('GG06', 0, '2024-09-01', '2024-09-30', 1),
       ('GG07', 0, '2024-09-01', '2024-09-30', 1),
       ('GG08', 0, '2024-09-01', '2024-09-30', 1);


	   -- Insert vào bảng DeGiay
INSERT INTO DeGiay (TenDeGiay, TrangThai)
VALUES (N'Cao su', 1),
       (N'Nhựa PVC', 1),
       (N'Polyurethane', 1),
       (N'EVA', 1),
       (N'TPR', 1),
       (N'Phylon', 1),
       (N'Nhựa tổng hợp', 1),
       (N'Foam', 1);

	   	   	   -- Insert vào bảng NhaCungCap
INSERT INTO NhaCungCap (TenNhaCungCap, Email, SoDienThoai, DiaChi, TrangThai)
VALUES (N'Công ty A', 'ncc01@example.com', '0123456789', N'Hà Nội', 1),
       (N'Công ty B', 'ncc02@example.com', '0987654321', N'TP. Hồ Chí Minh', 1),
       (N'Công ty C', 'ncc03@example.com', '0123456781', N'Đà Nẵng', 1),
       (N'Công ty D', 'ncc04@example.com', '0987654322', N'Hải Phòng', 1),
       (N'Công ty E', 'ncc05@example.com', '0123456782', N'Bình Dương', 1),
       (N'Công ty F', 'ncc06@example.com', '0987654323', N'Khánh Hòa', 1),
       (N'Công ty G', 'ncc07@example.com', '0123456783', N'Cần Thơ', 1),
       (N'Công ty H', 'ncc08@example.com', '0987654324', N'Quảng Ninh', 1);


	   -- Insert vào bảng DanhMucSanPham
INSERT INTO DanhMucSanPham (TenDanhMuc, TrangThai)
VALUES 
(N'Giày thể thao Adidas', 1),
(N'Giày thể thao Nike', 1),
(N'Giày thể thao Puma', 1),
(N'Giày thể thao New Balance', 1),
(N'Giày thể thao Saucony', 1),
(N'Giày thể thao Asics', 1),
(N'Giày thể thao Under Armour', 1),
(N'Giày thể thao Reebok', 1);

	   -- Insert vào bảng ChatLieu
INSERT INTO ChatLieu (TenChatLieu, TrangThai)
VALUES (N'Vải', 1),
       (N'Da thường', 1),
       (N'Da cao cấp', 1),
       (N'Nhựa', 1),
       (N'Giả da', 1),
       (N'Thun', 1),
       (N'Sợi tổng hợp', 1),
       (N'Vải cao cấp', 1);


	   	 -- Insert vào bảng SanPham
INSERT INTO SanPham (TenSanPham, TrangThai, ID_NhaCungCap, ID_DanhMucSanPham)
VALUES 
(N'Giày Thể Thao Adidas Ultraboost', 1, 1, 1),
(N'Giày Thể Thao Nike Air Max', 1, 2, 2),
(N'Giày Thể Thao Puma RS-X', 1, 3, 3),
(N'Giày Thể Thao New Balance 574', 1, 4, 4),
(N'Giày Thể Thao Saucony Shadow', 1, 5, 5),
(N'Giày Thể Thao Asics Gel-Lyte', 1, 6, 6),
(N'Giày Thể Thao Under Armour HOVR', 1, 7, 7),
(N'Giày Thể Thao Reebok Nano', 1, 8, 8);


	   -- Insert vào bảng SanPhamChiTiet
INSERT INTO SanPhamChiTiet (ID_SanPham, ID_Mau, ID_Size, ID_GiamGia, ID_ChatLieu, ID_DeGiay, TenSanPham, Gia, SoLuong, TrangThai)
VALUES 
(1, 1, 1, 1, 1, 1, N'Giày Thể Thao Adidas Ultraboost - Đen - Size 36', 250000, 50, 1),
(2, 2, 2, 2, 2, 2, N'Giày Thể Thao Nike Air Max - Trắng - Size 37', 300000, 40, 1),
(3, 3, 3, 3, 3, 3, N'Giày Thể Thao Puma RS-X - Xanh - Size 38', 220000, 30, 1),
(4, 4, 4, 4, 4, 4, N'Giày Thể Thao New Balance 574 - Đỏ - Size 39', 270000, 20, 1),
(5, 5, 5, 5, 5, 5, N'Giày Thể Thao Saucony Shadow - Trắng - Size 40', 240000, 60, 1),
(6, 6, 6, 6, 6, 6, N'Giày Thể Thao Asics Gel-Lyte - Đen - Size 41', 260000, 30, 1),
(7, 7, 7, 7, 7, 7, N'Giày Thể Thao Under Armour HOVR - Xám - Size 42', 290000, 70, 1),
(8, 8, 8, 8, 8, 8, N'Giày Thể Thao Reebok Nano - Nâu - Size 43', 310000, 10, 1);


	   -- Insert vào bảng ChiTietHoaDon
INSERT INTO ChiTietHoaDon (ID_HoaDon, ID_SanPhamChiTiet, SoLuong,Gia, TrangThai)
VALUES (1, 1, 2, 250000, 1),
       (2, 2, 1, 300000, 1),
       (3, 3, 3, 220000, 1),
       (4, 4, 1, 270000, 1),
       (5, 5, 4, 240000, 1),
       (6, 6, 1, 260000, 1),
       (7, 7, 2, 290000, 1),
       (8, 8, 1, 310000, 1);


SELECT * FROM NhanVien
SELECT * FROM KhachHang
SELECT * FROM DanhMucSanPham;
SELECT * FROM NhaCungCap;
SELECT * FROM ChatLieu;	
SELECT * FROM Voucher;
SELECT * FROM DeGiay;
SELECT * FROM Size;
SELECT * FROM Mau;
SELECT * FROM GiamGia;-- khuyến mại
SELECT * FROM SanPham;
SELECT * FROM SanPhamChiTiet;
SELECT * FROM HoaDon; -- tích hợp voucher
SELECT * FROM ChiTietHoaDon
 

 select MaSanPham,sp.TenSanPham,dmsp.TenDanhMuc as DanhMucSanPham, spct.SoLuong ,ncc.TenNhaCungCap as NhaCungCap,sp.TrangThai as TrangThai 
 from SanPham sp
                join NhaCungCap ncc on ncc.ID_NhaCungCap = sp.ID_NhaCungCap
                join DanhMucSanPham dmsp on dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham
                join SanPhamChiTiet as spct on spct.ID_SanPhamChiTiet = sp.ID_SanPham 
                where sp.TenSanPham like '%Giày Poly%'

	
	SELECT MaSanPham,TenSanPham,DanhMucSanPham.TenDanhMuc, NhaCungCap.TenNhaCungCap, ID_SanPham
                FROM SanPham 
                join DanhMucSanPham on DanhMucSanPham.ID_DanhMuc = SanPham.ID_DanhMucSanPham
                join NhaCungCap on NhaCungCap.ID_NhaCungCap = SanPham.ID_NhaCungCap

			


-- Xóa dữ liệu từ các bảng phụ thuộc
DELETE FROM ChiTietHoaDon;
DELETE FROM SanPhamChiTiet;

-- Xóa dữ liệu từ các bảng không phụ thuộc
DELETE FROM SanPham;
DELETE FROM DanhMucSanPham;
DELETE FROM NhaCungCap;
DELETE FROM ChatLieu;
DELETE FROM DeGiay;
DELETE FROM Size;
DELETE FROM Mau;
DELETE FROM GiamGia;
DELETE FROM HoaDon;
DELETE FROM NhanVien



--xóa các bảng
Drop table ChiTietHoaDon;
Drop table SanPhamChiTiet;
Drop table SanPham;
Drop table DanhMucSanPham;
Drop table NhaCungCap;
Drop table ChatLieu;
Drop table DeGiay;
Drop table Size;
Drop table Mau;
Drop table GiamGia;
Drop table HoaDon;
Drop table NhanVien


--nếu k insert được
-- Step 1: Set IDENTITY_INSERT ON
SET IDENTITY_INSERT NhanVien ON;
GO

-- Step 2: Execute the INSERT statement
INSERT INTO NhanVien (MaNhanVien, TenNhanVien, TenDangNhap, MatKhau, Email, SoDienThoai, ChucVu, TrangThai) 
VALUES ('NV01', N'Lê Văn C', 'levanc', '123456', 'levanc@example.com', '0988111222', N'Quản lý', 1),
       ('NV02', N'Phạm Văn D', 'phamvand', 'abcdef', 'phamvand@example.com', '0977333444', N'Nhân viên', 1);

GO

-- Step 3: Set IDENTITY_INSERT OFF
SET IDENTITY_INSERT NhanVien OFF;
GO
--nếu k insert được




SELECT name, is_disabled FROM sys.sql_logins WHERE name = 'sa';
ALTER LOGIN sa WITH PASSWORD = '257257';

-- Kết nối với SQL Server bằng một tài khoản quản trị khác
ALTER LOGIN sa WITH PASSWORD = '257257';
GO

-- Bật tài khoản sa nếu nó bị vô hiệu hóa
ALTER LOGIN sa ENABLE;
GO

-- Mở khóa tài khoản sa nếu nó bị khóa
ALTER LOGIN sa WITH CHECK_POLICY = OFF;
GO
-------------------


EXEC sp_help 'NhanVien'

SELECT 
                    hd.MaHoaDon1, 
                    CASE
                        WHEN v.PhanTramGiamGia IS NOT NULL AND v.PhanTramGiamGia > 0
                        THEN hd.TongTienThanhToan / (1 - v.PhanTramGiamGia / 100.0)
                        ELSE hd.TongTienThanhToan
                    END AS TongTienTruocVoucher,
                    hd.TongTienThanhToan AS TongTienSauVoucher,
                    COALESCE(v.TenVoucher, N'Không áp dụng') AS TenVoucher,
                    hd.NgayTao,
                    hd.TrangThai,
                    nv.TenNhanVien,
                    kh.TenKhachHang,
                    kh.SoDienThoai
                FROM HoaDon hd
                LEFT JOIN NhanVien nv ON hd.ID_NhanVien = nv.ID_NhanVien
                LEFT JOIN KhachHang kh ON hd.ID_KhachHang = kh.ID_KhachHang
                LEFT JOIN Voucher v ON hd.ID_Voucher = v.ID_Voucher
                WHERE hd.TrangThai = 1 AND kh.SoDienThoai LIKE '0862792250'




				SELECT 
                hd.MaHoaDon1, 
                CASE
                    WHEN v.PhanTramGiamGia IS NOT NULL AND v.PhanTramGiamGia > 0
                    THEN hd.TongTienThanhToan / (1 - v.PhanTramGiamGia / 100.0)
                    ELSE hd.TongTienThanhToan
                END AS TongTienTruocVoucher,
                hd.TongTienThanhToan AS TongTienSauVoucher,
                COALESCE(v.TenVoucher, N'Không áp dụng') AS TenVoucher,
                hd.NgayTao,
                hd.TrangThai as TrangThai,
                nv.TenNhanVien as TenNhanVien,
                kh.TenKhachHang as TenKhachHang,
                kh.SoDienThoai as SoDienThoai
            FROM HoaDon hd
            LEFT JOIN NhanVien nv ON hd.ID_NhanVien = nv.ID_NhanVien
            LEFT JOIN KhachHang kh ON hd.ID_KhachHang = kh.ID_KhachHang
            LEFT JOIN Voucher v ON hd.ID_Voucher = v.ID_Voucher
            WHERE hd.TrangThai = 1 AND hd.NgayTao = '2024-11-13'


			SELECT 
    sp.MaSanPham, 
    sp.TenSanPham, 
    dmsp.TenDanhMuc AS DanhMucSanPham, 
    COALESCE(SanPhamChiTiet.SoLuong, 0) AS SoLuong, 
    ncc.TenNhaCungCap AS NhaCungCap, 
    sp.TrangThai AS TrangThai 
FROM 
    SanPham sp
INNER JOIN 
    NhaCungCap ncc ON ncc.ID_NhaCungCap = sp.ID_NhaCungCap
INNER JOIN 
    DanhMucSanPham dmsp ON dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham
INNER JOIN 
    SanPhamChiTiet ON SanPhamChiTiet.ID_SanPhamChiTiet = sp.ID_SanPham
WHERE 
    1 = 1;


	--select bảng hóa đơn trong mục hóa đơn(mới)
	SELECT 
    hd.MaHoaDon1,
    -- Tổng tiền gốc đã bao gồm giảm giá trực tiếp từ sản phẩm
    SUM(cthd.Gia * cthd.SoLuong) AS TongTienGocDaGiamTrucTiep,
    -- Tổng tiền sau khi áp dụng voucher
    hd.TongTienThanhToan AS TongTienSauVoucher,
    COALESCE(v.TenVoucher, N'Không áp dụng') AS TenVoucher,
    hd.NgayTao,
    hd.TrangThai,
    nv.TenNhanVien,
    kh.TenKhachHang,
    kh.SoDienThoai
FROM HoaDon hd
LEFT JOIN ChiTietHoaDon cthd ON hd.ID_HoaDon = cthd.ID_HoaDon
LEFT JOIN NhanVien nv ON hd.ID_NhanVien = nv.ID_NhanVien
LEFT JOIN KhachHang kh ON hd.ID_KhachHang = kh.ID_KhachHang
LEFT JOIN Voucher v ON hd.ID_Voucher = v.ID_Voucher
GROUP BY 
    hd.MaHoaDon1, 
    hd.TongTienThanhToan, 
    v.TenVoucher, 
    hd.NgayTao, 
    hd.TrangThai, 
    nv.TenNhanVien, 
    kh.TenKhachHang, 
    kh.SoDienThoai;



	--select bảng hóa đơn trong mục hóa đơn(cũ)
	SELECT 
                  hd.MaHoaDon1, 
                  CASE
                      WHEN v.PhanTramGiamGia IS NOT NULL AND v.PhanTramGiamGia > 0
                      THEN hd.TongTienThanhToan / (1 - v.PhanTramGiamGia / 100.0)
                      ELSE hd.TongTienThanhToan
                  END AS TongTienTruocVoucher,
                  hd.TongTienThanhToan AS TongTienSauVoucher,
                  COALESCE(v.TenVoucher, N'Không áp dụng') AS TenVoucher,
                  hd.NgayTao,
                  hd.TrangThai,
                  nv.TenNhanVien,
                  kh.TenKhachHang,
                  kh.SoDienThoai
              FROM HoaDon hd
              LEFT JOIN NhanVien nv ON hd.ID_NhanVien = nv.ID_NhanVien
              LEFT JOIN KhachHang kh ON hd.ID_KhachHang = kh.ID_KhachHang
              LEFT JOIN Voucher v ON hd.ID_Voucher = v.ID_Voucher




	SELECT 
                    cthd.ID_ChiTietHoaDon, 
                    spct.MaSanPhamChiTiet, 
                    spct.TenSanPham, 
                    cthd.SoLuong, 
                    spct.Gia, 
                    COALESCE(spct.Gia - (spct.Gia * gg.PhanTramGiamGia / 100), spct.Gia) AS DonGiaSauKhuyenMai, 
                    cthd.SoLuong * COALESCE(spct.Gia - (spct.Gia * gg.PhanTramGiamGia / 100), spct.Gia) AS TongTienSauKhuyenMai
                    FROM ChiTietHoaDon cthd
                    LEFT JOIN SanPhamChiTiet spct ON cthd.ID_SanPhamChiTiet = spct.ID_SanPhamChiTiet
                    LEFT JOIN HoaDon hd ON cthd.ID_HoaDon = hd.ID_HoaDon
                    LEFT JOIN GiamGia gg ON spct.ID_GiamGia = gg.ID_GiamGia
                    WHERE hd.MaHoaDon1 = 'HD025'

				

				select * from SanPham
				select * from SanPhamChiTiet


				SELECT 
    sp.MaSanPham,
    sp.TenSanPham,
    dmsp.TenDanhMuc AS DanhMucSanPham,
    SUM(SanPhamChiTiet.SoLuong) AS SoLuong, -- Tổng hợp số lượng nếu có nhiều dòng
    ncc.TenNhaCungCap AS NhaCungCap,
    sp.TrangThai AS TrangThai
FROM 
    SanPham sp
JOIN 
    NhaCungCap ncc ON ncc.ID_NhaCungCap = sp.ID_NhaCungCap
JOIN 
    DanhMucSanPham dmsp ON dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham
JOIN 
    SanPhamChiTiet ON SanPhamChiTiet.ID_SanPham = sp.ID_SanPham
GROUP BY 
    sp.MaSanPham, sp.TenSanPham, dmsp.TenDanhMuc, ncc.TenNhaCungCap, sp.TrangThai;


	SELECT 
    sp.MaSanPham,
    sp.TenSanPham,
    dmsp.TenDanhMuc AS DanhMucSanPham,
    ISNULL(SUM(SanPhamChiTiet.SoLuong), 0) AS SoLuong, -- Nếu không có số lượng, mặc định là 0
    ncc.TenNhaCungCap AS NhaCungCap,
    sp.TrangThai AS TrangThai
FROM 
    SanPham sp
LEFT JOIN 
    NhaCungCap ncc ON ncc.ID_NhaCungCap = sp.ID_NhaCungCap
LEFT JOIN 
    DanhMucSanPham dmsp ON dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham
LEFT JOIN 
    SanPhamChiTiet ON SanPhamChiTiet.ID_SanPham = sp.ID_SanPham
GROUP BY 
    sp.MaSanPham, sp.TenSanPham, dmsp.TenDanhMuc, ncc.TenNhaCungCap, sp.TrangThai;


	SELECT 
                    cthd.ID_ChiTietHoaDon, 
                    spct.MaSanPhamChiTiet, 
                    spct.TenSanPham, 
                    cthd.SoLuong, 
                    spct.Gia, 
                    COALESCE(spct.Gia - (spct.Gia * gg.PhanTramGiamGia / 100), spct.Gia) AS DonGiaSauKhuyenMai, 
                    cthd.SoLuong * COALESCE(spct.Gia - (spct.Gia * gg.PhanTramGiamGia / 100), spct.Gia) AS TongTienSauKhuyenMai
                    FROM ChiTietHoaDon cthd
                    LEFT JOIN SanPhamChiTiet spct ON cthd.ID_SanPhamChiTiet = spct.ID_SanPhamChiTiet
                    LEFT JOIN HoaDon hd ON cthd.ID_HoaDon = hd.ID_HoaDon
                    LEFT JOIN GiamGia gg ON spct.ID_GiamGia = gg.ID_GiamGia
                    WHERE hd.MaHoaDon1 = 'HD001'


					SELECT 
                    sp.MaSanPham,
                    sp.TenSanPham,
                   dmsp.TenDanhMuc AS DanhMucSanPham,
                    ISNULL(SUM(SanPhamChiTiet.SoLuong), 0) AS SoLuong,
                   ncc.TenNhaCungCap AS NhaCungCap,
                  sp.TrangThai AS TrangThai
                FROM 
                    SanPham sp
                LEFT JOIN 
                   NhaCungCap ncc ON ncc.ID_NhaCungCap = sp.ID_NhaCungCap
                LEFT JOIN 
                   DanhMucSanPham dmsp ON dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham
                LEFT JOIN 
                  SanPhamChiTiet ON SanPhamChiTiet.ID_SanPham = sp.ID_SanPham
				  where sp.TenSanPham = N'Giày Thể Thao Adidas Ultraboost'
                GROUP BY
                   sp.MaSanPham, sp.TenSanPham, dmsp.TenDanhMuc, ncc.TenNhaCungCap, sp.TrangThai

					exec sp_help 'NhanVien'














