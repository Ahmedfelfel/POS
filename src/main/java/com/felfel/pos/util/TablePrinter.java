package com.felfel.pos.util;

import java.util.Arrays;

public class TablePrinter {

    // أحرف اتجاه خفية
    private static final String LRM = "\u200E"; // Left-to-Right Mark
    private static final String RLM = "\u200F"; // Right-to-Left Mark

    // تقدير عرض العرض: أرقام/حروف = 1، إيموجي وبعض الرموز = 2 (تبسيط عملي)
    private static int displayWidth(String s) {
        if (s == null) return 0;
        int width = 0;
        int i = 0;
        final int len = s.length();
        while (i < len) {
            int cp = s.codePointAt(i);
            // نطاقات تقريبية لاعتبار العرض مزدوج لبعض الإيموجيز/الرموز
            boolean wide =
                    (cp >= 0x1F300 && cp <= 0x1FAFF) || // Emoji
                            (cp >= 0x1100 && cp <= 0x11FF)  || // Hangul Jamo
                            (cp >= 0x2E80 && cp <= 0x9FFF)  || // CJK/رموز واسعة
                            (cp >= 0x1F600 && cp <= 0x1F64F);
            width += wide ? 2 : 1;
            i += Character.charCount(cp);
        }
        return width;
    }

    // اقتطاع آمن حسب العرض المرئي
    private static String truncateToWidth(String s, int maxWidth) {
        if (s == null) return "";
        int width = 0;
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            int cp = s.codePointAt(i);
            boolean wide =
                    (cp >= 0x1F300 && cp <= 0x1FAFF) ||
                            (cp >= 0x1100 && cp <= 0x11FF)  ||
                            (cp >= 0x2E80 && cp <= 0x9FFF)  ||
                            (cp >= 0x1F600 && cp <= 0x1F64F);
            int w = wide ? 2 : 1;
            if (width + w > maxWidth) break;
            out.appendCodePoint(cp);
            width += w;
            i += Character.charCount(cp);
        }
        return out.toString();
    }

    // Pad يمين إلى عرض ثابت (آمن)
    public static String padRightSafe(String s, int width) {
        if (s == null) s = "";
        s = truncateToWidth(s, width);
        int pad = width - displayWidth(s);
        if (pad <= 0) return s;
        char[] spaces = new char[pad];
        Arrays.fill(spaces, ' ');
        return s + new String(spaces);
    }

    // لفرض اتجاه LTR على قيم رقمية/تواريخ
    public static String ltr(String s) { return LRM + s + LRM; }

    // لفرض اتجاه RTL على نص عربي (اختياري)
    public static String rtl(String s) { return RLM + s + RLM; }

    // بناء سطر جدول موحد
    public static String row(String[] cols, int[] widths) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) b.append(" │ ");
            b.append(padRightSafe(cols[i], widths[i]));
        }
        return " " + b.toString() + " ";
    }

    // فاصل بطول محسوب
    public static String divider(int[] widths) {
        int total = 2; // مسافات جانبية
        for (int i = 0; i < widths.length; i++) {
            total += widths[i];
            total += (i == widths.length - 1) ? 0 : 3; // │ مع مسافات
        }
        char[] bar = new char[total];
        Arrays.fill(bar, '═');
        return new String(bar);
    }
}