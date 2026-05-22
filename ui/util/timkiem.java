package ui.util;

import java.util.ArrayList;
import java.util.List;

public final class timkiem {
    private timkiem() {}

    public static String boDau(String s) {
        if (s == null) return "";
        String t = s.toLowerCase().trim();
        t = t.replace("à", "a").replace("á", "a").replace("ả", "a").replace("ã", "a").replace("ạ", "a");
        t = t.replace("ă", "a").replace("ằ", "a").replace("ắ", "a").replace("ẳ", "a").replace("ẵ", "a").replace("ặ", "a");
        t = t.replace("â", "a").replace("ầ", "a").replace("ấ", "a").replace("ẩ", "a").replace("ẫ", "a").replace("ậ", "a");
        t = t.replace("è", "e").replace("é", "e").replace("ẻ", "e").replace("ẽ", "e").replace("ẹ", "e");
        t = t.replace("ê", "e").replace("ề", "e").replace("ế", "e").replace("ể", "e").replace("ễ", "e").replace("ệ", "e");
        t = t.replace("ì", "i").replace("í", "i").replace("ỉ", "i").replace("ĩ", "i").replace("ị", "i");
        t = t.replace("ò", "o").replace("ó", "o").replace("ỏ", "o").replace("õ", "o").replace("ọ", "o");
        t = t.replace("ô", "o").replace("ồ", "o").replace("ố", "o").replace("ổ", "o").replace("ỗ", "o").replace("ộ", "o");
        t = t.replace("ơ", "o").replace("ờ", "o").replace("ớ", "o").replace("ở", "o").replace("ỡ", "o").replace("ợ", "o");
        t = t.replace("ù", "u").replace("ú", "u").replace("ủ", "u").replace("ũ", "u").replace("ụ", "u");
        t = t.replace("ư", "u").replace("ừ", "u").replace("ứ", "u").replace("ử", "u").replace("ữ", "u").replace("ự", "u");
        t = t.replace("ỳ", "y").replace("ý", "y").replace("ỷ", "y").replace("ỹ", "y").replace("ỵ", "y");
        t = t.replace("đ", "d");
        return t;
    }

    private static boolean laDayCon(String s, String q) {
        int j = 0;
        for (int i = 0; i < s.length() && j < q.length(); i++) {
            if (s.charAt(i) == q.charAt(j)) j++;
        }
        return j == q.length();
    }

    private static boolean khopMotToken(String text, String token) {
        if (token.isEmpty()) return true;
        String t = boDau(text);
        String q = boDau(token);
        if (t.contains(q)) return true;
        String khongKhoang = t.replace(" ", "");
        if (khongKhoang.contains(q) || laDayCon(khongKhoang, q)) return true;
        if (laDayCon(t, q)) return true;
        for (String w : t.split("\\s+")) {
            if (w.isEmpty()) continue;
            if (w.contains(q) || laDayCon(w, q)) return true;
        }
        return false;
    }

    private static boolean khopKhongThuTu(String text, String query) {
        String[] tokens = boDau(query).split("\\s+");
        List<String> can = new ArrayList<>();
        for (String t : tokens) {
            if (!t.isEmpty()) can.add(t);
        }
        if (can.isEmpty()) return true;
        String full = boDau(text);
        String noSpace = full.replace(" ", "");
        for (String token : can) {
            if (khopMotToken(text, token)) continue;
            if (full.contains(token) || noSpace.contains(token) || laDayCon(noSpace, token)) continue;
            boolean ok = false;
            for (String w : full.split("\\s+")) {
                if (w.contains(token) || laDayCon(w, token)) { ok = true; break; }
            }
            if (!ok) return false;
        }
        return true;
    }

    /** Khớp không có điều kiện (dùng cho lọc combo, giới tính...) */
    public static boolean khop(String text, String query) {
        if (query == null || query.trim().isEmpty()) return true;
        if (text == null) return false;
        String q = query.trim();
        if (q.contains(" ")) return khopKhongThuTu(text, q);
        return khopMotToken(text, q);
    }

    /** Chỉ khớp khi query có 2 ký tự trở lên (dùng cho search field) */
    public static boolean khopSearch(String text, String query) {
        if (query == null || query.trim().isEmpty()) return false;
        if (text == null) return false;
        String q = query.trim();
        String raw = boDau(q);
        if (raw.length() < 2) return false;
        if (q.contains(" ")) return khopKhongThuTu(text, q);
        return khopMotToken(text, q);
    }
}