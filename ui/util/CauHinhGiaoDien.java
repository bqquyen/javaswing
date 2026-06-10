package ui.util;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.util.prefs.Preferences;

public final class CauHinhGiaoDien {
    private static final Preferences PREFS = Preferences.userRoot().node("btl_ui");
    private static final String KEY_FONT_SIZE = "font_size";
    private static final String KEY_FULL_SCREEN = "full_screen";
    private static final int DEFAULT_FONT_SIZE = 16;
    private static final int MAX_FONT_SIZE = 28;
    private static final int MIN_FONT_SIZE = 12;

    private CauHinhGiaoDien() {}

    public static int getDefaultFontSize() { return DEFAULT_FONT_SIZE; }

    public static int getFontSize() {
        return PREFS.getInt(KEY_FONT_SIZE, DEFAULT_FONT_SIZE);
    }

    public static void setFontSize(int size) {
        PREFS.putInt(KEY_FONT_SIZE, Math.max(MIN_FONT_SIZE, Math.min(size, MAX_FONT_SIZE)));
    }

    public static boolean isFullScreen() {
        return PREFS.getBoolean(KEY_FULL_SCREEN, true);
    }

    public static void setFullScreen(boolean fullScreen) {
        PREFS.putBoolean(KEY_FULL_SCREEN, fullScreen);
    }

    public static void resetToDefaults() {
        PREFS.remove(KEY_FONT_SIZE);
        PREFS.remove(KEY_FULL_SCREEN);
    }

    /**
     * Auto-fit table columns to content + header widths considering current font.
     */
    public static void autoFitTableColumns(JTable table) {
        if (table == null) return;
        TableColumnModel colModel = table.getColumnModel();
        Font headerFont = table.getTableHeader() != null ? table.getTableHeader().getFont() : table.getFont();
        Font cellFont = table.getFont();

        for (int col = 0; col < colModel.getColumnCount(); col++) {
            int maxWidth = 0;

            // Measure header width
            String headerText = colModel.getColumn(col).getHeaderValue() != null
                    ? colModel.getColumn(col).getHeaderValue().toString() : "";
            int headerWidth = getFontMetricsWidth(headerText, headerFont);
            maxWidth = Math.max(maxWidth, headerWidth);

            // Measure data cells (sample up to 100 rows for performance)
            int rowCount = Math.min(table.getRowCount(), 100);
            for (int row = 0; row < rowCount; row++) {
                Object val = table.getValueAt(row, col);
                String text = val != null ? val.toString() : "";
                int cellWidth = getFontMetricsWidth(text, cellFont);
                maxWidth = Math.max(maxWidth, cellWidth);
            }

            // Add padding (more for safety with larger fonts)
            int padding = Math.max(14, cellFont.getSize() / 2 + 8);
            maxWidth += padding;

            // Set column preferred width
            TableColumn column = colModel.getColumn(col);
            column.setPreferredWidth(maxWidth);
            column.setMinWidth(Math.min(30, maxWidth));
        }

        // Also adjust row height for current font
        table.setRowHeight(Math.max(24, cellFont.getSize() + 12));

        if (table.getTableHeader() != null) {
            table.getTableHeader().setPreferredSize(new Dimension(
                    table.getTableHeader().getPreferredSize().width,
                    Math.max(24, headerFont.getSize() + 12)
            ));
        }
    }

    private static int getFontMetricsWidth(String text, Font font) {
        if (text == null || text.isEmpty()) return 0;
        // Use a simple approximation: average char width ~ font size * 0.6
        // This avoids needing Graphics which may not be available
        return (int) Math.ceil(text.length() * font.getSize() * 0.65);
    }

    public static void applyFontRecursively(Component c) {
        if (c == null) return;
        int size = getFontSize();
        Font old = c.getFont();
        if (old != null) {
            int style = old.getStyle();
            int adjusted = size;
            if (old.getSize() >= 24) adjusted = size + 6;
            else if (old.getSize() >= 20) adjusted = size + 4;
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
            table.setRowHeight(Math.max(26, size + 14));
            if (table.getTableHeader() != null && table.getTableHeader().getFont() != null) {
                Font hf = table.getTableHeader().getFont();
                table.getTableHeader().setFont(new Font(hf.getName(), Font.BOLD, size + 1));
                table.getTableHeader().setPreferredSize(new Dimension(
                        table.getTableHeader().getPreferredSize().width,
                        Math.max(26, size + 14)
                ));
            }
            // Auto-fit columns after font change
            SwingUtilities.invokeLater(() -> autoFitTableColumns(table));
        }
    }

    public static void prepareFrame(JFrame frame) {
        applyFontRecursively(frame.getContentPane());
        if (isFullScreen()) {
            frame.setExtendedState(frame.getExtendedState() | JFrame.MAXIMIZED_BOTH);
        }
    }
}