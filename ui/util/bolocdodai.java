package ui.util;
import javax.swing.text.DocumentFilter;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;

// Bộ lọc giới hạn độ dài chuỗi nhập
public class bolocdodai extends DocumentFilter {
    private int doDaiToiDa;
    public bolocdodai(int doDaiToiDa) { this.doDaiToiDa = doDaiToiDa; }

    public void insertString(FilterBypass boLoc, int viTri, String chuoiNhap, AttributeSet thuocTinh) throws BadLocationException {
        if (chuoiNhap == null) return;
        int doDaiHienTai = boLoc.getDocument().getLength();
        if (doDaiHienTai + chuoiNhap.length() <= doDaiToiDa) {
            super.insertString(boLoc, viTri, chuoiNhap, thuocTinh);
        }
    }

    public void replace(FilterBypass boLoc, int viTri, int doDaiXoa, String vanBanNhap, AttributeSet thuocTinh) throws BadLocationException {
        if (vanBanNhap == null) return;
        int doDaiHienTai = boLoc.getDocument().getLength();
        int doDaiMoi = doDaiHienTai - doDaiXoa + vanBanNhap.length();
        if (doDaiMoi <= doDaiToiDa) {
            super.replace(boLoc, viTri, doDaiXoa, vanBanNhap, thuocTinh);
        }
    }
}
