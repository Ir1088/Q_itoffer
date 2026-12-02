package com.edu.common;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.CubicCurve2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;

@Service
public class ApplicantCaptchaService {
    private static final String CODE_KEY = "applicantCaptchaCode";
    private static final String ISSUED_AT_KEY = "applicantCaptchaIssuedAt";
    private static final long VALID_MILLIS = 5 * 60 * 1000L;
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();

    public byte[] generatePng(HttpSession session) {
        StringBuilder code = new StringBuilder(4);
        for (int i = 0; i < 4; i++) code.append(CHARS.charAt(random.nextInt(CHARS.length())));
        session.setAttribute(CODE_KEY, code.toString());
        session.setAttribute(ISSUED_AT_KEY, System.currentTimeMillis());

        BufferedImage image = new BufferedImage(140, 48, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setColor(lightColor());
        graphics.fillRect(0, 0, 140, 48);

        for (int i = 0; i < 80; i++) {
            graphics.setColor(withAlpha(darkColor(), 95));
            int size = 1 + random.nextInt(3);
            graphics.fillOval(random.nextInt(140), random.nextInt(48), size, size);
        }
        for (int i = 0; i < 7; i++) {
            graphics.setColor(withAlpha(darkColor(), 110));
            graphics.draw(new CubicCurve2D.Double(-5, random.nextInt(48),
                    35 + random.nextInt(35), random.nextInt(48),
                    75 + random.nextInt(40), random.nextInt(48),
                    145, random.nextInt(48)));
        }
        for (int i = 0; i < code.length(); i++) {
            int x = 17 + i * 29 + random.nextInt(5);
            int y = 35 + random.nextInt(5) - 2;
            Graphics2D characterGraphics = (Graphics2D) graphics.create();
            characterGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            characterGraphics.setFont(new Font("Arial", Font.BOLD, 26 + random.nextInt(4)));
            characterGraphics.setColor(darkColor());
            characterGraphics.rotate(Math.toRadians(random.nextInt(43) - 21), x + 10, y - 10);
            characterGraphics.drawString(String.valueOf(code.charAt(i)), x, y);
            characterGraphics.dispose();
        }
        graphics.setColor(withAlpha(darkColor(), 125));
        graphics.drawLine(2, 23 + random.nextInt(8), 138, 18 + random.nextInt(13));
        graphics.dispose();

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("验证码图片生成失败", exception);
        }
    }

    public String validate(HttpSession session, String input) {
        String expected = (String) session.getAttribute(CODE_KEY);
        Long issuedAt = (Long) session.getAttribute(ISSUED_AT_KEY);
        session.removeAttribute(CODE_KEY);
        session.removeAttribute(ISSUED_AT_KEY);
        if (input == null || input.isBlank()) return "请输入验证码";
        if (expected == null || issuedAt == null) return "请先生成验证码，再输入验证码";
        if (System.currentTimeMillis() - issuedAt > VALID_MILLIS) return "验证码已过期，请点击图片重新生成";
        if (!expected.equalsIgnoreCase(input.trim())) return "验证码错误，请点击图片重新生成后再试";
        return null;
    }

    private Color lightColor() {
        return new Color(232 + random.nextInt(18), 220 + random.nextInt(25), 210 + random.nextInt(28));
    }

    private Color darkColor() {
        return new Color(65 + random.nextInt(70), 45 + random.nextInt(55), 35 + random.nextInt(50));
    }

    private Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
