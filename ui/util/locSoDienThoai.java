package ui.util;
import javax.swing.text.*;

// Bộ lọc chỉ cho nhập số điện thoại
public class locSoDienThoai extends DocumentFilter {
    private int doDaiToiDa;
    public locSoDienThoai(int doDaiToiDa) { this.doDaiToiDa = doDaiToiDa; }

    @Override
    public void insertString(FilterBypass boLoc, int viTri, String chuoiNhap, AttributeSet thuocTinh) throws BadLocationException {
        if (chuoiNhap == null) return;
        if (chuoiNhap.matches("\\d+") && boLoc.getDocument().getLength() + chuoiNhap.length() <= doDaiToiDa) {
            super.insertString(boLoc, viTri, chuoiNhap, thuocTinh);
        }
    }

    @Override
    public void replace(FilterBypass boLoc, int viTri, int doDaiXoa, String vanBanNhap, AttributeSet thuocTinh) throws BadLocationException {
        if (vanBanNhap == null) return;
        if (vanBanNhap.matches("\\d+") && boLoc.getDocument().getLength() - doDaiXoa + vanBanNhap.length() <= doDaiToiDa) {
            super.replace(boLoc, viTri, doDaiXoa, vanBanNhap, thuocTinh);
        }
    }
}
