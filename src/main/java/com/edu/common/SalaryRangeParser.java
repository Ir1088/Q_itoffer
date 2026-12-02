package com.edu.common;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SalaryRangeParser {
    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d+(?:\\.\\d+)?)");

    private SalaryRangeParser() {
    }

    public static Range parseMonthlySalary(String value) {
        if (value == null || value.isBlank()) {
            return Range.empty();
        }
        String normalized = value.trim().toLowerCase();
        Matcher matcher = NUMBER_PATTERN.matcher(normalized);
        if (!matcher.find()) {
            return Range.empty();
        }
        int min = toMonthlyYuan(matcher.group(1), normalized);
        int max = min;
        if (matcher.find()) {
            max = toMonthlyYuan(matcher.group(1), normalized);
        }
        if (normalized.contains("年")) {
            min = Math.max(1, Math.round(min / 12.0f));
            max = Math.max(1, Math.round(max / 12.0f));
        }
        if (max < min) {
            int tmp = min;
            min = max;
            max = tmp;
        }
        return new Range(min, max);
    }

    public static boolean overlaps(String salary, Integer expectedMin, Integer expectedMax) {
        if (expectedMin == null && expectedMax == null) {
            return true;
        }
        Range parsed = parseMonthlySalary(salary);
        if (!parsed.available()) {
            return false;
        }
        int min = expectedMin == null ? Integer.MIN_VALUE : expectedMin;
        int max = expectedMax == null ? Integer.MAX_VALUE : expectedMax;
        return parsed.max() >= min && parsed.min() <= max;
    }

    private static int toMonthlyYuan(String number, String source) {
        double value = Double.parseDouble(number);
        if (source.contains("w") || source.contains("万")) {
            return (int) Math.round(value * 10000);
        }
        if (source.contains("k")) {
            return (int) Math.round(value * 1000);
        }
        return (int) Math.round(value);
    }

    public record Range(int min, int max) {
        static Range empty() {
            return new Range(-1, -1);
        }

        public boolean available() {
            return min >= 0 && max >= 0;
        }
    }
}
