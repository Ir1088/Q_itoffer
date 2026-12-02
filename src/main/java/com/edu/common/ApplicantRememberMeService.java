package com.edu.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Service
public class ApplicantRememberMeService {
    public static final String COOKIE_NAME = "QIT_APPLICANT_REMEMBER";
    private static final Duration VALIDITY = Duration.ofDays(30);
    private final byte[] secret;

    public ApplicantRememberMeService(
            @Value("${app.remember-me-secret:q-itoffer-local-remember-secret}") String secret) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
    }

    public void remember(HttpServletRequest request, HttpServletResponse response, Integer applicantId) {
        long expiresAt = Instant.now().plus(VALIDITY).getEpochSecond();
        String payload = applicantId + ":" + expiresAt;
        writeCookie(request, response, payload + ":" + sign(payload), VALIDITY);
    }

    public Integer readApplicantId(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (var cookie : request.getCookies()) {
            if (!COOKIE_NAME.equals(cookie.getName())) continue;
            String[] parts = cookie.getValue().split(":", 3);
            if (parts.length != 3) return null;
            try {
                long expiresAt = Long.parseLong(parts[1]);
                if (expiresAt < Instant.now().getEpochSecond()) return null;
                String payload = parts[0] + ":" + parts[1];
                if (!MessageDigest.isEqual(sign(payload).getBytes(StandardCharsets.UTF_8),
                        parts[2].getBytes(StandardCharsets.UTF_8))) return null;
                return Integer.valueOf(parts[0]);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    public void forget(HttpServletRequest request, HttpServletResponse response) {
        writeCookie(request, response, "", Duration.ZERO);
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to create remember-me token", e);
        }
    }

    private void writeCookie(HttpServletRequest request, HttpServletResponse response,
                             String value, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
