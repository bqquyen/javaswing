INSERT INTO Truong (TenTruong) VALUES (N'Trường Trung học Vinschool');
INSERT INTO Khoi (TenKhoi) VALUES (N'Khối 6'), (N'Khối 7'), (N'Khối 8'), (N'Khối 9');
INSERT INTO Lop (TenLop, MaKhoi, MaTruong) VALUES (N'6A9', 1, 1);
INSERT INTO HocKy (TenHK) VALUES (N'Học kỳ 1'), (N'Học kỳ 2');
INSERT INTO NamHoc VALUES ('2024-2025'), ('2025-2026');

INSERT INTO MonHoc (TenMon, SoTietNam, SoDiemTX)
VALUES
(N'Toán', 105, 4),
(N'Giáo dục kỹ năng phẩm chất (CLISE)', 35, 2),
(N'Ngữ văn', 140, 4),
(N'ESL', 140, 4),
(N'Khoa học', 140, 4),
(N'Tin học', 70, 2),
(N'Âm nhạc', 35, 2),
(N'Mỹ thuật', 35, 2),
(N'Giáo dục thể chất', 70, 3),
(N'Công dân toàn cầu (GCED)', 35, 2),
(N'Lịch sử', 70, 3),
(N'Địa lý', 70, 3),
(N'Việt Nam học', 35, 2);

INSERT INTO GiaoVien(HoTen, NgaySinh, GioiTinh, SoDienThoai, MaMon) VALUES
(N'Trần Thị Thùy Linh', '1982-05-15', N'Nữ', '0978051464', 1),
(N'Hoàng Như My', '1980-03-20', N'Nữ', '0964497649', 3),
(N'Hoàng Thị Thúy', '1985-07-10', N'Nữ', '0355329605', 4),
(N'Lê Thị Lợi', '1984-09-12', N'Nữ', '0369634520', 4),
(N'Ngô Thị Mai Định', '1983-11-25', N'Nữ', '0366570800', 4),
(N'Lương Thị Hữu', '1986-02-18', N'Nữ', '0984855584', 4),
(N'Chu Minh Anh', '1987-08-05', N'Nữ', '0357819872', 4),
(N'Trần Thị Ngà', '1979-04-22', N'Nữ', '0973347584', 5),
(N'Lê Quang Hiệp', '1981-06-30', N'Nam', '0965053878', 6),
(N'Đinh Thị Nhung', '1982-12-14', N'Nữ', '0988774160', 7),
(N'Dương Thị Hoa Cúc', '1985-01-09', N'Nữ', '0963617091', 8),
(N'Nguyễn Xuân Lộc', '1978-03-03', N'Nam', '0976209193', 9),
(N'Nguyễn Phương Anh', '1986-10-21', N'Nữ', '0964279930', 10),
(N'Trần Thị Lan', '1984-07-07', N'Nữ', '0326629937', 11),
(N'Nguyễn Thị Hồng Châu', '1983-09-15', N'Nữ', '0354737928', 12),
(N'Hoàng Lan Phương', '1982-11-11', N'Nữ', '0978780287', 13);

INSERT INTO HocSinh(MaHS, HoTen, NgaySinh, GioiTinh) VALUES
('VS052011', N'Bùi Hoàng Minh', '2014-01-15', N'Nam'),
('VS060703', N'Bùi Nhật Linh', '2014-02-20', N'Nữ'),
('VS036530', N'Bùi Phương Bảo Ngọc', '2014-03-10', N'Nữ'),
('VS060794', N'Dương Thanh Phong', '2014-04-05', N'Nam'),
('VS099080', N'Dương Thế Vinh', '2014-05-12', N'Nam'),
('VS061383', N'Khổng Tuấn Hưng', '2014-06-18', N'Nam'),
('VS127407', N'Lê Danh Hiển', '2014-07-25', N'Nam'),
('VS098933', N'Lê Minh Phong', '2014-08-30', N'Nam'),
('VS097734', N'Lưu Nguyễn Chi An', '2014-09-14', N'Nữ'),
('VS053506', N'Mai Đỗ Tiến Thành', '2014-10-22', N'Nam'),
('VS063775', N'Nghiêm Bảo Linh Nhi', '2014-11-05', N'Nữ'),
('VS051023', N'Nguyễn Duy Nghĩa', '2014-12-11', N'Nam'),
('VS105021', N'Nguyễn Gia Huy', '2014-01-19', N'Nam'),
('VS051170', N'Nguyễn Hoàng Thảo Nguyên', '2014-02-27', N'Nữ'),
('VS085762', N'Nguyễn Hương Trà', '2014-03-16', N'Nữ'),
('VS117078', N'Nguyễn Khánh An', '2014-04-23', N'Nữ'),
('VS051745', N'Nguyễn Khánh Linh', '2014-05-07', N'Nữ'),
('VS030171', N'Nguyễn Khôi Nguyên', '2014-06-15', N'Nam'),
('VS081913', N'Nguyễn Linh Đan', '2014-07-28', N'Nữ'),
('VS050714', N'Nguyễn Lê Thùy Anh', '2014-08-09', N'Nữ'),
('VS123999', N'Nguyễn Minh Thiên', '2014-09-21', N'Nam'),
('VS075693', N'Nguyễn Ngọc Như', '2014-10-13', N'Nữ'),
('VS065483', N'Nguyễn Nhật Minh', '2014-11-29', N'Nam'),
('VS060978', N'Nguyễn Quốc Thành', '2014-12-06', N'Nam'),
('VS066382', N'Nguyễn Thùy An', '2014-01-25', N'Nữ'),
('VS057359', N'Nguyễn Xuân Hoàng Tùng', '2014-02-14', N'Nam'),
('VS125113', N'Trần Tùng Anh', '2014-03-30', N'Nam'),
('VS053769', N'Võ Lê Nhật Minh', '2014-04-19', N'Nam'),
('VS052978', N'Đào Phương Uyên', '2014-05-27', N'Nữ');

-- LopNamHoc: gắn lớp 6A9 vào năm học 2025-2026
INSERT INTO LopNamHoc (MaLop, MaNamHoc) VALUES (1, '2025-2026');

-- Phân công giáo viên cho lớp 6A9 năm học 2024-2025
DECLARE @GV1 INT = 1;
DECLARE @GV2 INT = 2;
DECLARE @GV3 INT = 3;
DECLARE @GV4 INT = 4;
DECLARE @GV5 INT = 5;
DECLARE @GV6 INT = 6;
DECLARE @GV7 INT = 7;
DECLARE @GV8 INT = 8;
DECLARE @GV9 INT = 9;
DECLARE @GV10 INT = 10;
DECLARE @GV11 INT = 11;
DECLARE @GV12 INT = 12;
DECLARE @GV13 INT = 13;
DECLARE @GV14 INT = 14;
DECLARE @GV15 INT = 15;
DECLARE @GV16 INT = 16;

-- Insert phân công
INSERT INTO PhanCong (MaGV, MaLop, MaMon, MaNamHoc, VaiTro) VALUES
(@GV1, 1, NULL, '2025-2026', 'ChuNhiem'),   -- GV1 chủ nhiệm
(@GV1, 1, 1, '2025-2026', 'BoMon'),       -- GV1 dạy Toán
(@GV1, 1, 2, '2025-2026', 'BoMon'),     -- GV1 dạy CLISE
(@GV2, 1, 3, '2025-2026', 'BoMon'),       -- GV2 dạy Ngữ văn
(@GV3, 1, 4, '2025-2026', 'BoMon'),       -- GV3 dạy ESL
(@GV9, 1, 6, '2025-2026', 'BoMon'),       -- GV9 dạy Tin học
(@GV10, 1, 7, '2025-2026', 'BoMon'),      -- GV10 dạy Âm nhạc
(@GV11, 1, 8, '2025-2026', 'BoMon'),      -- GV11 dạy Mỹ thuật
(@GV12, 1, 9, '2025-2026', 'BoMon'),      -- GV12 dạy Thể chất
(@GV13, 1, 10, '2025-2026', 'BoMon'),      -- GV13 dạy Công dân toàn cầu
(@GV14, 1, 11, '2025-2026', 'BoMon'),      -- GV14 dạy Lịch sử
(@GV15, 1, 12, '2025-2026', 'BoMon'),      -- GV15 dạy Địa lý
(@GV16, 1, 13, '2025-2026', 'BoMon');      -- GV16 dạy Việt Nam học

INSERT INTO HocSinh_Lop (MaHS, MaLop, MaNamHoc)
VALUES
('VS052011', 1, '2025-2026'),
('VS060703', 1, '2025-2026'),
('VS036530', 1, '2025-2026'),
('VS060794', 1, '2025-2026'),
('VS099080', 1, '2025-2026'),
('VS061383', 1, '2025-2026'),
('VS127407', 1, '2025-2026'),
('VS098933', 1, '2025-2026'),
('VS097734', 1, '2025-2026'),
('VS053506', 1, '2025-2026'),
('VS063775', 1, '2025-2026'),
('VS051023', 1, '2025-2026'),
('VS105021', 1, '2025-2026'),
('VS051170', 1, '2025-2026'),
('VS085762', 1, '2025-2026'),
('VS117078', 1, '2025-2026'),
('VS051745', 1, '2025-2026'),
('VS030171', 1, '2025-2026'),
('VS081913', 1, '2025-2026'),
('VS050714', 1, '2025-2026'),
('VS123999', 1, '2025-2026'),
('VS075693', 1, '2025-2026'),
('VS065483', 1, '2025-2026'),
('VS060978', 1, '2025-2026'),
('VS066382', 1, '2025-2026'),
('VS057359', 1, '2025-2026'),
('VS125113', 1, '2025-2026'),
('VS053769', 1, '2025-2026'),
('VS052978', 1, '2025-2026');

-- tk admin
DECLARE @saltAdmin VARBINARY(32) = CRYPT_GEN_RANDOM(32);
DECLARE @passwordAdmin NVARCHAR(50) = 'admin123';

INSERT INTO TaiKhoan (Email, PasswordHash, Salt, Role, MaGV, MaHS)
VALUES (
    'admin',
    HASHBYTES('SHA2_256', CONCAT(@saltAdmin, CAST(@passwordAdmin AS VARBINARY(50)))),
    @saltAdmin,
    'ADMIN',
    NULL,
    NULL
);

-- tk giao vien (auto - mỗi GV salt riêng)
DECLARE @passwordGV NVARCHAR(50) = 'gv123';
DECLARE @saltGV VARBINARY(32);
DECLARE GVCursor CURSOR FOR SELECT GV_ID, Email FROM GiaoVien;
DECLARE @gvId INT;
DECLARE @gvEmail NVARCHAR(100);
OPEN GVCursor;
FETCH NEXT FROM GVCursor INTO @gvId, @gvEmail;
WHILE @@FETCH_STATUS = 0
BEGIN
    SET @saltGV = CRYPT_GEN_RANDOM(32);
    INSERT INTO TaiKhoan (Email, PasswordHash, Salt, Role, MaGV)
    VALUES (
        @gvEmail,
        HASHBYTES('SHA2_256', CONCAT(@saltGV, CAST(@passwordGV AS VARBINARY(50)))),
        @saltGV,
        'GiaoVien',
        @gvId
    );
    FETCH NEXT FROM GVCursor INTO @gvId, @gvEmail;
END
CLOSE GVCursor;
DEALLOCATE GVCursor;

-- tk hoc sinh (auto - mỗi HS salt riêng)
DECLARE @passwordHS NVARCHAR(50) = 'hs123';
DECLARE @saltHS VARBINARY(32);
DECLARE HSCursor CURSOR FOR SELECT MaHS, Email FROM HocSinh;
DECLARE @hsMa NVARCHAR(20);
DECLARE @hsEmail NVARCHAR(100);
OPEN HSCursor;
FETCH NEXT FROM HSCursor INTO @hsMa, @hsEmail;
WHILE @@FETCH_STATUS = 0
BEGIN
    SET @saltHS = CRYPT_GEN_RANDOM(32);
    INSERT INTO TaiKhoan (Email, PasswordHash, Salt, Role, MaHS)
    VALUES (
        @hsEmail,
        HASHBYTES('SHA2_256', CONCAT(@saltHS, CAST(@passwordHS AS VARBINARY(50)))),
        @saltHS,
        'HocSinh',
        @hsMa
    );
    FETCH NEXT FROM HSCursor INTO @hsMa, @hsEmail;
END
CLOSE HSCursor;
DEALLOCATE HSCursor;

-- unique index
IF NOT EXISTS (
    SELECT * FROM sys.indexes
    WHERE name = 'UQ_MaGV'
    AND object_id = OBJECT_ID('TaiKhoan')
)
CREATE UNIQUE INDEX UQ_MaGV
ON TaiKhoan(MaGV)
WHERE MaGV IS NOT NULL;

IF NOT EXISTS (
    SELECT * FROM sys.indexes
    WHERE name = 'UQ_MaHS'
    AND object_id = OBJECT_ID('TaiKhoan')
)
CREATE UNIQUE INDEX UQ_MaHS
ON TaiKhoan(MaHS)
WHERE MaHS IS NOT NULL;

DECLARE @hs NVARCHAR(20);
DECLARE @lop INT;
DECLARE @namHocDiem NVARCHAR(10);
DECLARE hs_cursor CURSOR FOR SELECT hsl.MaHS, hsl.MaLop, hsl.MaNamHoc FROM HocSinh_Lop hsl;
OPEN hs_cursor;
FETCH NEXT FROM hs_cursor INTO @hs, @lop, @namHocDiem;
WHILE @@FETCH_STATUS = 0
BEGIN
    DECLARE @mon INT = 1;
    DECLARE @maxMon INT;

    SELECT @maxMon = MAX(MaMon) FROM MonHoc;

    WHILE @mon <= @maxMon
    BEGIN
        DECLARE @soTX INT;
        SELECT @soTX = SoDiemTX FROM MonHoc WHERE MaMon = @mon;
        DECLARE @hk INT = 1;

        WHILE @hk <= 2
        BEGIN
            DECLARE @i INT = 1;
            WHILE @i <= @soTX
            BEGIN
            INSERT INTO Diem (MaHS, MaLop, MaMon, MaHK, MaNamHoc, Loai, Diem)
            VALUES (@hs, @lop, @mon, @hk, @namHocDiem, 'TX', ROUND(5 + RAND(CHECKSUM(NEWID())) * 5, 1));
                SET @i = @i + 1;
            END

            INSERT INTO Diem (MaHS, MaLop, MaMon, MaHK, MaNamHoc, Loai, Diem)
            VALUES (@hs, @lop, @mon, @hk, @namHocDiem, 'GK', ROUND(5 + RAND(CHECKSUM(NEWID())) * 5, 1));

            INSERT INTO Diem (MaHS, MaLop, MaMon, MaHK, MaNamHoc, Loai, Diem)
            VALUES (@hs, @lop, @mon, @hk, @namHocDiem, 'CK', ROUND(5 + RAND(CHECKSUM(NEWID())) * 5, 1));

            SET @hk = @hk + 1;
        END

        SET @mon = @mon + 1;
    END

    FETCH NEXT FROM hs_cursor INTO @hs, @lop, @namHocDiem;
END

CLOSE hs_cursor;
DEALLOCATE hs_cursor;
