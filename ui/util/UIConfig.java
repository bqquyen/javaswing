package ui.util;

import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

public final class UIConfig {
    private static final Preferences PREFS = Preferences.userRoot().node("btl_ui");
    private static final String KEY_FONT_SIZE = "font_size";
    private static final String KEY_FULL_SCREEN = "full_screen";

    private UIConfig() {}

    public static int getFontSize() {
        return PREFS.getInt(KEY_FONT_SIZE, 16);
    }

    public static void setFontSize(int size) {
        PREFS.putInt(KEY_FONT_SIZE, Math.max(12, Math.min(size, 30)));
    }

    public static boolean isFullScreen() {
        return PREFS.getBoolean(KEY_FULL_SCREEN, true);
    }

    public static void setFullScreen(boolean fullScreen) {
        PREFS.putBoolean(KEY_FULL_SCREEN, fullScreen);
    }

    public static void applyFontRecursively(Component c) {
        if (c == null) return;
        int size = getFontSize();
        Font old = c.getFont();
        if (old != null) {
            int style = old.getStyle();
            int adjusted = size;
            if (old.getSize() >= 20) adjusted = size + 5;
            else if (old.getSize() >= 17) adjusted = size + 2;
            c.setFont(new Font(old.getName(), style, adjusted));
        }
        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) {
                applyFontRecursively(child);
            }
        }
        if (c instanceof JTable) {
            JTable table = (JTable) c;
            table.setRowHeight(Math.max(24, size + 10));
            if (table.getTableHeader() != null && table.getTableHeader().getFont() != null) {
                Font hf = table.getTableHeader().getFont();
                table.getTableHeader().setFont(new Font(hf.getName(), Font.BOLD, size));
            }
        }
    }

    public static void prepareFrame(JFrame frame) {
        applyFontRecursively(frame.getContentPane());
        if (isFullScreen()) {
            frame.setExtendedState(frame.getExtendedState() | JFrame.MAXIMIZED_BOTH);
        }
    }
}