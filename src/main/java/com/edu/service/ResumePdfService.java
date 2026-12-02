package com.edu.service;

import com.edu.dto.ResumeExportDTO;
import com.edu.entity.TbResumeBasicinfo;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ResumePdfService {
    private static final Path AVATAR_DIR = Paths.get("uploads", "avatars").toAbsolutePath().normalize();
    private static final int MAX_FIELD_LENGTH = 10_000;

    private final TemplateEngine templateEngine;
    private final ResourceLoader resourceLoader;

    public ResumePdfService(TemplateEngine templateEngine, ResourceLoader resourceLoader) {
        this.templateEngine = templateEngine;
        this.resourceLoader = resourceLoader;
    }

    public byte[] generate(ResumeExportDTO dto, TbResumeBasicinfo storedResume) {
        validate(dto);
        try {
            Context context = new Context(Locale.CHINA);
            context.setVariable("resume", buildView(dto, storedResume));
            context.setVariable("pdfCss", loadPdfCss());
            String html = normalizeXhtml(templateEngine.process("resume/pdf-template", context));
            try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                PdfRendererBuilder builder = new PdfRendererBuilder();
                builder.useFastMode();
                registerChineseFont(builder);
                builder.withHtmlContent(html, resourceBaseUri());
                builder.toStream(output);
                builder.run();
                return output.toByteArray();
            }
        } catch (Exception exception) {
            throw new IllegalStateException("PDF 生成失败，请稍后重试", exception);
        }
    }

    private String normalizeXhtml(String html) {
        String normalized = value(html).replace("\uFEFF", "").trim();
        normalized = normalized.replaceFirst("(?is)^<!doctype[^>]*>\\s*", "");
        normalized = normalized.replaceAll("(?i)<meta([^>/]*?)>", "<meta$1 />");
        normalized = normalized.replaceAll("(?i)<img([^>/]*?)>", "<img$1 />");
        return normalized;
    }

    public String exportFilename(ResumeExportDTO dto) {
        String name = hasText(dto.getRealname()) ? dto.getRealname().trim() : "我的";
        return sanitizeFilename(name) + "-个人简历.pdf";
    }

    private Map<String, Object> buildView(ResumeExportDTO dto, TbResumeBasicinfo storedResume) throws IOException {
        String realname = firstText(dto.getRealname(), storedResume == null ? null : storedResume.getRealname());
        String jobIntension = firstText(dto.getJobIntension(), storedResume == null ? null : storedResume.getJobIntension());
        String careerCategory = firstText(dto.getCareerCategory(), storedResume == null ? null : storedResume.getCareerCategory());
        return Map.ofEntries(
                Map.entry("realname", fallback(realname, "姓名")),
                Map.entry("headline", join(" / ", jobIntension, careerCategory)),
                Map.entry("telephone", firstText(dto.getTelephone(), storedResume == null ? null : storedResume.getTelephone())),
                Map.entry("email", firstText(dto.getEmail(), storedResume == null ? null : storedResume.getEmail())),
                Map.entry("currentLoc", firstText(dto.getCurrentLoc(), storedResume == null ? null : storedResume.getCurrentLoc())),
                Map.entry("gender", firstText(dto.getGender(), storedResume == null ? null : storedResume.getGender())),
                Map.entry("educationLevel", firstText(dto.getEducationLevel(), storedResume == null ? null : storedResume.getEducationLevel())),
                Map.entry("personalAdvantage", lines(firstText(dto.getPersonalAdvantage(), storedResume == null ? null : storedResume.getPersonalAdvantage()))),
                Map.entry("jobExperience", lines(firstText(dto.getJobExperience(), storedResume == null ? null : storedResume.getJobExperience()))),
                Map.entry("projectExperience", lines(firstText(dto.getProjectExperience(), storedResume == null ? null : storedResume.getProjectExperience()))),
                Map.entry("campusExperience", lines(dto.getCampusExperience())),
                Map.entry("skills", splitSkillLines(dto.getSkills())),
                Map.entry("certificates", splitSkillLines(dto.getCertificates())),
                Map.entry("trainingExperience", lines(dto.getTrainingExperience())),
                Map.entry("education", education(dto, storedResume)),
                Map.entry("avatarDataUri", avatarDataUri(storedResume))
        );
    }

    private Map<String, String> education(ResumeExportDTO dto, TbResumeBasicinfo storedResume) {
        String school = firstText(dto.getEducationSchool(), storedResume == null ? null : storedResume.getEducationSchool());
        String major = firstText(dto.getEducationMajor(), storedResume == null ? null : storedResume.getEducationMajor());
        String level = firstText(dto.getEducationLevel(), storedResume == null ? null : storedResume.getEducationLevel());
        String start = firstText(dto.getEducationStart(), formatDate(storedResume == null ? null : storedResume.getEducationStart()));
        String end = firstText(dto.getEducationEnd(), formatDate(storedResume == null ? null : storedResume.getEducationEnd()));
        return Map.of(
                "school", school,
                "major", major,
                "level", level,
                "summary", join(" / ", major, level),
                "period", join(" - ", start, end)
        );
    }

    private void validate(ResumeExportDTO dto) {
        if (dto == null) throw new IllegalArgumentException("简历数据不能为空");
        if (!hasText(dto.getRealname())) throw new IllegalArgumentException("请先填写姓名再导出 PDF");
        List<String> values = List.of(
                value(dto.getRealname()), value(dto.getTelephone()), value(dto.getEmail()),
                value(dto.getPersonalAdvantage()), value(dto.getJobExperience()),
                value(dto.getProjectExperience()), value(dto.getCampusExperience()),
                value(dto.getEducationSchool()), value(dto.getEducationMajor()),
                value(dto.getSkills()), value(dto.getCertificates()), value(dto.getTrainingExperience())
        );
        if (values.stream().anyMatch(value -> value.length() > MAX_FIELD_LENGTH)) {
            throw new IllegalArgumentException("简历内容过长，请精简后再导出");
        }
    }

    private String avatarDataUri(TbResumeBasicinfo storedResume) throws IOException {
        if (storedResume == null || !hasText(storedResume.getHeadShot())) return "";
        String filename = storedFilename(storedResume.getHeadShot());
        if (!hasText(filename)) return "";
        Path file = AVATAR_DIR.resolve(filename).normalize();
        if (!file.getParent().equals(AVATAR_DIR) || !Files.exists(file)) return "";
        String type = Files.probeContentType(file);
        if (type == null) type = imageTypeFromExtension(file);
        if (type == null || !type.startsWith("image/")) return "";
        return "data:" + type + ";base64," + Base64.getEncoder().encodeToString(Files.readAllBytes(file));
    }

    private String loadPdfCss() throws IOException {
        Resource resource = resourceLoader.getResource("classpath:/static/css/resume-pdf.css");
        return new String(resource.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
    }

    private String resourceBaseUri() {
        return Paths.get(".").toAbsolutePath().normalize().toUri().toString();
    }

    private void registerChineseFont(PdfRendererBuilder builder) {
        List<Path> candidates = List.of(
                Paths.get("src", "main", "resources", "static", "fonts", "NotoSansSC-Regular.otf"),
                Paths.get("src", "main", "resources", "static", "fonts", "SourceHanSansSC-Regular.otf"),
                Paths.get("C:", "Windows", "Fonts", "NotoSansSC-VF.ttf"),
                Paths.get("C:", "Windows", "Fonts", "Deng.ttf"),
                Paths.get("C:", "Windows", "Fonts", "simhei.ttf"),
                Paths.get("C:", "Windows", "Fonts", "simsunb.ttf"),
                Paths.get("C:", "Windows", "Fonts", "msyh.ttc"),
                Paths.get("C:", "Windows", "Fonts", "simsun.ttc")
        );
        candidates.stream()
                .map(path -> path.toAbsolutePath().normalize())
                .filter(Files::exists)
                .findFirst()
                .ifPresent(path -> builder.useFont(path.toFile(), "ResumeCJK"));
    }

    private String imageTypeFromExtension(Path file) {
        String filename = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) return "image/jpeg";
        if (filename.endsWith(".png")) return "image/png";
        if (filename.endsWith(".gif")) return "image/gif";
        if (filename.endsWith(".webp")) return "image/webp";
        return null;
    }

    private String storedFilename(String storedName) {
        String normalized = value(storedName).replace('\\', '/').trim();
        int slash = normalized.lastIndexOf('/');
        return slash >= 0 ? normalized.substring(slash + 1) : normalized;
    }

    private List<String> lines(String value) {
        if (!hasText(value)) return List.of();
        return Arrays.stream(value.replace("\r", "\n").split("\\n+"))
                .map(String::trim)
                .filter(this::hasText)
                .toList();
    }

    private List<String> splitSkillLines(String value) {
        if (!hasText(value)) return List.of();
        String normalized = value.replace('；', ';').replace('、', ';').replace(',', ';');
        return Arrays.stream(normalized.split("[;\\n]+"))
                .map(String::trim)
                .filter(this::hasText)
                .toList();
    }

    private String formatDate(java.util.Date date) {
        return date == null ? "" : new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    private String firstText(String preferred, String fallback) {
        return hasText(preferred) ? preferred.trim() : value(fallback).trim();
    }

    private String fallback(String value, String fallback) {
        return hasText(value) ? value : fallback;
    }

    private String join(String delimiter, String... values) {
        return Arrays.stream(values)
                .filter(this::hasText)
                .map(String::trim)
                .reduce((left, right) -> left + delimiter + right)
                .orElse("");
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String sanitizeFilename(String filename) {
        return filename.replaceAll("[\\\\/:*?\"<>|\\r\\n]", "").trim();
    }
}
