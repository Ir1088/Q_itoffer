package com.edu.common;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CompanySizeParser {
    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d+)");

    private CompanySizeParser() {
    }

    public static Range parse(String value) {
        if (value == null || value.isBlank()) {
            return Range.empty();
        }
        String normalized = value.trim();
        Matcher matcher = NUMBER_PATTERN.matcher(normalized);
        if (!matcher.find()) {
            return Range.empty();
        }
        int min = Integer.parseInt(matcher.group(1));
        int max = min;
        if (matcher.find()) {
            max = Integer.parseInt(matcher.group(1));
        } else if (normalized.contains("以上") || normalized.contains("+")) {
            max = Integer.MAX_VALUE;
        }
        if (max < min) {
            int tmp = min;
            min = max;
            max = tmp;
        }
        return new Range(min, max);
    }

    public static boolean overlaps(String companySize, Integer expectedMin, Integer expectedMax) {
        if (expectedMin == null && expectedMax == null) {
            return true;
        }
        Range parsed = parse(companySize);
        if (!parsed.available()) {
            return false;
        }
        int min = expectedMin == null ? Integer.MIN_VALUE : expectedMin;
        int max = expectedMax == null ? Integer.MAX_VALUE : expectedMax;
        return parsed.max() >= min && parsed.min() <= max;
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
