DROP TRIGGER IF EXISTS trg_GiaoVien_Insert;
CREATE TRIGGER trg_GiaoVien_Insert
ON GiaoVien
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;

    UPDATE gv
    SET
        MaGV = 'VSGV' + RIGHT('0000' + CAST(i.GV_ID AS NVARCHAR(4)), 4),

        Email =
            'v.' +

            ISNULL(LOWER(
                dbo.fn_RemoveVietnameseAccent(
                    PARSENAME(REPLACE(i.HoTen, ' ', '.'), 1)
                )
            ), '') +

            ISNULL(LOWER(LEFT(
                dbo.fn_RemoveVietnameseAccent(
                    PARSENAME(REPLACE(i.HoTen, ' ', '.'), 4)
                ), 1)
            ), '') +

            ISNULL(LOWER(LEFT(
                dbo.fn_RemoveVietnameseAccent(
                    PARSENAME(REPLACE(i.HoTen, ' ', '.'), 3)
                ), 1)
            ), '') +

            ISNULL(LOWER(LEFT(
                dbo.fn_RemoveVietnameseAccent(
                    PARSENAME(REPLACE(i.HoTen, ' ', '.'), 2)
                ), 1)
            ), '') +

            RIGHT('0000' + CAST(i.GV_ID AS NVARCHAR(4)), 4) +
            '@vinschool.edu.vn'

    FROM GiaoVien gv
    INNER JOIN inserted i
        ON gv.GV_ID = i.GV_ID;
END;

DROP TRIGGER IF EXISTS trg_HocSinh_Insert;
CREATE TRIGGER trg_HocSinh_Insert
ON HocSinh
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;

    UPDATE hs
    SET
        Email =
            LOWER(
                dbo.fn_RemoveVietnameseAccent(
                    RIGHT(i.HoTen,
                        CHARINDEX(' ', REVERSE(i.HoTen) + ' ') - 1
                    )
                )
            ) +

            RIGHT(i.MaHS, 6) +
            '@stu.vinschool.edu.vn'

    FROM HocSinh hs
    INNER JOIN inserted i
        ON hs.MaHS = i.MaHS;
END;