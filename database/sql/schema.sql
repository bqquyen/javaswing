CREATE TABLE Truong (
    MaTruong INT IDENTITY(1,1) PRIMARY KEY,
    TenTruong NVARCHAR(200)
);

CREATE TABLE Khoi (
    MaKhoi INT IDENTITY(1,1) PRIMARY KEY,
    TenKhoi NVARCHAR(50)
);

CREATE TABLE Lop (
    MaLop INT IDENTITY(1,1) PRIMARY KEY,
    TenLop NVARCHAR(50),
    MaKhoi INT,
    MaTruong INT,
    FOREIGN KEY (MaKhoi) REFERENCES Khoi(MaKhoi),
    FOREIGN KEY (MaTruong) REFERENCES Truong(MaTruong)
);

CREATE TABLE HocSinh (
    MaHS NVARCHAR(20) PRIMARY KEY,
    HoTen NVARCHAR(100),
    NgaySinh DATE,
    GioiTinh NVARCHAR(10),
    Email NVARCHAR(100) NULL
);

CREATE TABLE MonHoc (
    MaMon INT IDENTITY(1,1) PRIMARY KEY,
    TenMon NVARCHAR(100),
    SoTietNam INT,
    SoDiemTX INT
);

CREATE TABLE HocKy (
    MaHK INT IDENTITY(1,1) PRIMARY KEY,
    TenHK NVARCHAR(50)
);

CREATE TABLE GiaoVien (
    GV_ID INT IDENTITY(1,1) PRIMARY KEY,
    MaGV NVARCHAR(20) NULL,
    HoTen NVARCHAR(100),
    NgaySinh DATE,
    GioiTinh NVARCHAR(10),
    Email NVARCHAR(100) NULL,
    SoDienThoai NVARCHAR(20),
    MaMon INT,
    FOREIGN KEY (MaMon) REFERENCES MonHoc(MaMon)
);

CREATE TABLE NamHoc (
    MaNamHoc NVARCHAR(10) PRIMARY KEY 
);

-- LopNamHoc phải được tạo SAU NamHoc (vì có FK tới NamHoc)
CREATE TABLE LopNamHoc (
    ID INT IDENTITY PRIMARY KEY,
    MaLop INT,
    MaNamHoc NVARCHAR(10),
    FOREIGN KEY (MaLop) REFERENCES Lop(MaLop),
    FOREIGN KEY (MaNamHoc) REFERENCES NamHoc(MaNamHoc),
    UNIQUE(MaLop, MaNamHoc)
);

CREATE TABLE HocSinh_Lop (
    MaHS NVARCHAR(20),
    MaLop INT,
    MaNamHoc NVARCHAR(10),

    PRIMARY KEY (MaHS, MaLop, MaNamHoc),

    FOREIGN KEY (MaHS) REFERENCES HocSinh(MaHS),

    FOREIGN KEY (MaLop, MaNamHoc)
    REFERENCES LopNamHoc(MaLop, MaNamHoc)
);

CREATE UNIQUE INDEX UQ_HS_NamHoc ON HocSinh_Lop(MaHS, MaNamHoc);

CREATE TABLE Diem (
    ID INT IDENTITY(1,1) PRIMARY KEY,

    MaHS NVARCHAR(20),
    MaLop INT,
    MaMon INT,
    MaHK INT,
    MaNamHoc NVARCHAR(10) NOT NULL,

    Loai NVARCHAR(20) NOT NULL,
    Diem DECIMAL(4,1),

    FOREIGN KEY (MaHS, MaLop, MaNamHoc)
    REFERENCES HocSinh_Lop(MaHS, MaLop, MaNamHoc),

    FOREIGN KEY (MaMon) REFERENCES MonHoc(MaMon),
    FOREIGN KEY (MaHK) REFERENCES HocKy(MaHK),

    CHECK (Loai IN ('TX', 'GK', 'CK')),
    CHECK (Diem >= 0 AND Diem <= 10)
);

CREATE UNIQUE INDEX UQ_Diem_GKCK
ON Diem(MaHS, MaMon, MaHK, MaNamHoc, Loai)
WHERE Loai IN ('GK', 'CK');

CREATE INDEX IX_Diem_Lop_NamHoc ON Diem(MaLop, MaNamHoc);
CREATE INDEX IX_Diem_HS ON Diem(MaHS);
CREATE INDEX IX_Diem_Mon ON Diem(MaMon);

CREATE TABLE PhanCong (
    ID INT IDENTITY PRIMARY KEY,
    MaGV INT NOT NULL,
    MaLop INT,
    MaMon INT,
    MaNamHoc NVARCHAR(10),
    VaiTro NVARCHAR(20) NOT NULL,
    FOREIGN KEY (MaGV) REFERENCES GiaoVien(GV_ID),
    FOREIGN KEY (MaLop, MaNamHoc) REFERENCES LopNamHoc(MaLop, MaNamHoc),  
    FOREIGN KEY (MaMon) REFERENCES MonHoc(MaMon),
    CHECK (VaiTro IN ('ChuNhiem', 'BoMon'))
);

CREATE UNIQUE INDEX UQ_Lop_Mon_NamHoc
ON PhanCong(MaLop, MaMon, MaNamHoc)
WHERE VaiTro = 'BoMon';

CREATE UNIQUE INDEX UQ_ChuNhiem
ON PhanCong(MaLop, MaNamHoc)
WHERE VaiTro = 'ChuNhiem';

CREATE UNIQUE INDEX UQ_PhanCong_BoMon
ON PhanCong(MaGV, MaLop, MaMon, MaNamHoc)
WHERE VaiTro = 'BoMon';

ALTER TABLE PhanCong
ADD CONSTRAINT CK_PhanCong_VaiTro
CHECK (
    (VaiTro = 'ChuNhiem' AND MaMon IS NULL) OR
    (VaiTro = 'BoMon' AND MaMon IS NOT NULL)
);

CREATE TABLE TaiKhoan (
    ID INT IDENTITY PRIMARY KEY,
    Email NVARCHAR(100) UNIQUE NULL,
    PasswordHash VARBINARY(64) NOT NULL,
    Salt VARBINARY(32),
    Role NVARCHAR(20) NOT NULL,
    MaGV INT NULL,   
    MaHS NVARCHAR(20) NULL,
    FOREIGN KEY (MaGV) REFERENCES GiaoVien(GV_ID),
    FOREIGN KEY (MaHS) REFERENCES HocSinh(MaHS)
);

CREATE UNIQUE INDEX UQ_GiaoVien_MaGV
ON GiaoVien(MaGV)
WHERE MaGV IS NOT NULL;