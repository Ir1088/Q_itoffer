package com.edu.common;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Set;

@Component
public class ResumeDocumentTextExtractor {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx");
    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private static final int MAX_TEXT_LENGTH = 30_000;

    public String extract(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new IOException("请选择需要识别的简历文件");
        if (file.getSize() > MAX_FILE_SIZE) throw new IOException("AI 导入文件不能超过 10MB");
        String extension = extensionOf(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) throw new IOException("仅支持 PDF、DOC、DOCX 格式");
        String text;
        try (InputStream input = file.getInputStream()) {
            text = switch (extension) {
                case "pdf" -> extractPdf(input);
                case "doc" -> extractDoc(input);
                case "docx" -> extractDocx(input);
                default -> throw new IOException("不支持的文件格式");
            };
        }
        text = text == null ? "" : text.replace('\u0000', ' ').replaceAll("[\\t\\x0B\\f\\r]+", " ").trim();
        if (text.isBlank()) throw new IOException("文件中没有提取到可识别文字，请确认文件不是纯扫描图片");
        return text.length() > MAX_TEXT_LENGTH ? text.substring(0, MAX_TEXT_LENGTH) : text;
    }

    private String extractPdf(InputStream input) throws IOException {
        try (PDDocument document = PDDocument.load(input)) {
            return new PDFTextStripper().getText(document);
        }
    }

    private String extractDoc(InputStream input) throws IOException {
        try (HWPFDocument document = new HWPFDocument(input)) {
            return document.getRange().text();
        }
    }

    private String extractDocx(InputStream input) throws IOException {
        try (XWPFDocument document = new XWPFDocument(input)) {
            String paragraphs = document.getParagraphs().stream()
                    .map(org.apache.poi.xwpf.usermodel.XWPFParagraph::getText)
                    .reduce("", (left, right) -> left + "\n" + right);
            String tables = document.getTables().stream()
                    .flatMap(table -> table.getRows().stream())
                    .flatMap(row -> row.getTableCells().stream())
                    .map(org.apache.poi.xwpf.usermodel.XWPFTableCell::getText)
                    .reduce("", (left, right) -> left + "\n" + right);
            return paragraphs + tables;
        }
    }

    private String extensionOf(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot < 0 ? "" : filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
