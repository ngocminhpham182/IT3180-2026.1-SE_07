package com.example.bluemoon.service.export;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Đọc số tiền VND bằng chữ tiếng Việt, dùng trên biên bản giao nhận (US-36). */
public final class VndNumberToWords {

    private static final String[] DIGITS =
            {"không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"};
    private static final String[] UNITS = {"", "nghìn", "triệu", "tỷ"};

    private VndNumberToWords() {
    }

    /** Ví dụ: 12500000 → "Mười hai triệu năm trăm nghìn đồng". */
    public static String convert(BigDecimal amount) {
        long value = amount == null ? 0 : amount.setScale(0, RoundingMode.HALF_UP).longValueExact();
        if (value == 0) {
            return "Không đồng";
        }
        String words = (value < 0 ? "âm " : "") + read(Math.abs(value)) + " đồng";
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }

    private static String read(long value) {
        // Phần từ hàng tỷ trở lên được đọc đệ quy: "một nghìn hai trăm tỷ ...".
        if (value >= 1_000_000_000L) {
            long billions = value / 1_000_000_000L;
            long rest = value % 1_000_000_000L;
            String text = read(billions) + " tỷ";
            return rest == 0 ? text : text + " " + readBelowBillion(rest, true);
        }
        return readBelowBillion(value, false);
    }

    private static String readBelowBillion(long value, boolean hasHigherGroup) {
        int[] groups = {(int) (value % 1000), (int) (value / 1000 % 1000), (int) (value / 1_000_000)};
        StringBuilder text = new StringBuilder();
        boolean higher = hasHigherGroup;
        for (int i = 2; i >= 0; i--) {
            if (groups[i] == 0) {
                continue;
            }
            if (!text.isEmpty()) {
                text.append(' ');
            }
            text.append(readGroup(groups[i], higher));
            if (i > 0) {
                text.append(' ').append(UNITS[i]);
            }
            higher = true;
        }
        return text.toString();
    }

    /** Đọc một nhóm ba chữ số; {@code full} = có nhóm lớn hơn đứng trước nên phải đọc đủ hàng trăm. */
    private static String readGroup(int group, boolean full) {
        int hundreds = group / 100;
        int tens = group / 10 % 10;
        int ones = group % 10;
        StringBuilder text = new StringBuilder();

        if (hundreds > 0 || full) {
            text.append(DIGITS[hundreds]).append(" trăm");
        }
        if (tens == 0) {
            if (ones > 0) {
                if (!text.isEmpty()) {
                    text.append(" lẻ ");
                }
                text.append(DIGITS[ones]);
            }
            return text.toString();
        }
        if (!text.isEmpty()) {
            text.append(' ');
        }
        text.append(tens == 1 ? "mười" : DIGITS[tens] + " mươi");
        if (ones == 1) {
            text.append(tens == 1 ? " một" : " mốt");
        } else if (ones == 5) {
            text.append(" lăm");
        } else if (ones > 0) {
            text.append(' ').append(DIGITS[ones]);
        }
        return text.toString();
    }
}
