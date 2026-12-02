package com.edu.common;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** 求职者注册时允许使用的常见公共邮箱。 */
public final class EmailDomainPolicy {
    public static final Set<String> SUPPORTED_DOMAINS = Set.of(
            "qq.com", "gmail.com", "163.com", "126.com", "outlook.com",
            "hotmail.com", "foxmail.com", "sina.com", "yeah.net"
    );

    private static final Pattern EMAIL_FORMAT = Pattern.compile(
            "^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$"
    );

    private EmailDomainPolicy() {
    }

    public static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isSupported(String email) {
        String normalized = normalize(email);
        if (!EMAIL_FORMAT.matcher(normalized).matches()) return false;
        int separator = normalized.lastIndexOf('@');
        return separator > 0 && SUPPORTED_DOMAINS.contains(normalized.substring(separator + 1));
    }
}
