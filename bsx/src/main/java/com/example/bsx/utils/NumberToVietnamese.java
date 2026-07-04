package com.example.bsx.utils;

import java.math.BigDecimal;

public class NumberToVietnamese {

    private static final String[] NUMBERS = {
            "không", "một", "hai", "ba", "bốn",
            "năm", "sáu", "bảy", "tám", "chín"
    };

    private static final String[] UNITS = {
            "", " nghìn", " triệu", " tỷ"
    };

    public static String convert(BigDecimal number) {
        if (number == null) {
            return "";
        }
        return convert(number.longValue());
    }

    public static String convert(long number) {
        if (number == 0) {
            return "Không đồng";
        }

        StringBuilder result = new StringBuilder();
        int unitIndex = 0;

        while (number > 0) {
            int group = (int) (number % 1000);

            if (group != 0) {
                String groupText = readThreeDigits(group);

                if (result.length() > 0) {
                    result.insert(0, " ");
                }

                result.insert(0, groupText + UNITS[unitIndex]);
            }

            number /= 1000;
            unitIndex++;

            if (unitIndex == UNITS.length) {
                unitIndex = 1; // lặp lại: nghìn tỷ, triệu tỷ...
            }
        }

        String text = result.toString().trim().replaceAll("\\s+", " ");

        text = Character.toUpperCase(text.charAt(0)) + text.substring(1);

        return text + " đồng";
    }

    private static String readThreeDigits(int number) {
        int hundred = number / 100;
        int ten = (number % 100) / 10;
        int unit = number % 10;

        StringBuilder sb = new StringBuilder();

        if (hundred > 0) {
            sb.append(NUMBERS[hundred]).append(" trăm");
        }

        if (ten > 1) {
            if (sb.length() > 0) sb.append(" ");

            sb.append(NUMBERS[ten]).append(" mươi");

            if (unit == 1) {
                sb.append(" mốt");
            } else if (unit == 4) {
                sb.append(" tư");
            } else if (unit == 5) {
                sb.append(" lăm");
            } else if (unit > 0) {
                sb.append(" ").append(NUMBERS[unit]);
            }

        } else if (ten == 1) {

            if (sb.length() > 0) sb.append(" ");

            sb.append("mười");

            if (unit == 5) {
                sb.append(" lăm");
            } else if (unit > 0) {
                sb.append(" ").append(NUMBERS[unit]);
            }

        } else { // ten == 0

            if (unit > 0) {
                if (hundred > 0) {
                    sb.append(" lẻ");
                }

                if (sb.length() > 0) sb.append(" ");

                sb.append(NUMBERS[unit]);
            }
        }

        return sb.toString();
    }
}
