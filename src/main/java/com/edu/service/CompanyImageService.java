package com.edu.service;

import com.edu.entity.TbCompany;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

@Service
public class CompanyImageService {
    public static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final int MAX_IMAGE_DIMENSION = 8000;
    private static final Path IMAGE_DIR = Paths.get("uploads", "company-images").toAbsolutePath().normalize();
    private static final Set<String> ALLOWED_FORMATS = Set.of("jpg", "jpeg", "png");

    private final TbCompanyService companyService;

    public CompanyImageService(TbCompanyService companyService) {
        this.companyService = companyService;
    }

    public void save(TbCompany company, MultipartFile image) throws IOException {
        if (image == null || image.isEmpty()) throw new IllegalArgumentException("请选择要上传的企业图片");
        if (image.getSize() > MAX_IMAGE_SIZE) throw new IllegalArgumentException("企业图片不能超过 5MB");

        String format = detectFormat(image);
        Files.createDirectories(IMAGE_DIR);
        String filename = UUID.randomUUID() + "." + ("jpeg".equals(format) ? "jpg" : format);
        Path target = IMAGE_DIR.resolve(filename).normalize();
        if (!IMAGE_DIR.equals(target.getParent())) throw new IOException("无效的企业图片路径");
        try (InputStream input = image.getInputStream()) {
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        }

        String previous = company.getCompanyPic();
        boolean updated = companyService.lambdaUpdate()
                .eq(TbCompany::getCompanyId, company.getCompanyId())
                .set(TbCompany::getCompanyPic, filename)
                .update();
        if (!updated) {
            Files.deleteIfExists(target);
            throw new IOException("企业图片信息保存失败");
        }
        company.setCompanyPic(filename);
        deleteOldUploadedImage(previous);
    }

    public ImageResource load(TbCompany company) {
        if (company != null && hasText(company.getCompanyPic())) {
            Path file = IMAGE_DIR.resolve(company.getCompanyPic()).normalize();
            if (IMAGE_DIR.equals(file.getParent()) && Files.isRegularFile(file)) {
                return new ImageResource(new FileSystemResource(file), mediaType(file.getFileName().toString()));
            }
        }
        int companyId = company == null || company.getCompanyId() == null ? 1 : company.getCompanyId();
        int defaultNumber = Math.floorMod(companyId - 1, 3) + 1;
        return new ImageResource(new ClassPathResource("static/portal/images/company-" + defaultNumber + ".svg"),
                MediaType.valueOf("image/svg+xml"));
    }

    private String detectFormat(MultipartFile image) throws IOException {
        String original = image.getOriginalFilename();
        String extension = original == null || !original.contains(".") ? ""
                : original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_FORMATS.contains(extension)) {
            throw new IllegalArgumentException("仅支持 JPG、JPEG、PNG 格式的企业图片");
        }
        String actualFormat;
        int width;
        int height;
        try (InputStream input = image.getInputStream(); ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {
            if (imageInput == null) throw new IllegalArgumentException("文件内容不是有效图片");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) throw new IllegalArgumentException("文件内容不是有效图片");
            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                actualFormat = reader.getFormatName().toLowerCase(Locale.ROOT);
                width = reader.getWidth(0);
                height = reader.getHeight(0);
            } finally {
                reader.dispose();
            }
        }
        if (!("jpg".equals(actualFormat) || "jpeg".equals(actualFormat) || "png".equals(actualFormat))) {
            throw new IllegalArgumentException("文件内容不是 JPG 或 PNG 图片");
        }
        String normalizedActual = "jpeg".equals(actualFormat) ? "jpg" : actualFormat;
        String normalizedExtension = "jpeg".equals(extension) ? "jpg" : extension;
        if (!normalizedActual.equals(normalizedExtension)) {
            throw new IllegalArgumentException("图片扩展名与文件内容不一致");
        }
        if (width > MAX_IMAGE_DIMENSION || height > MAX_IMAGE_DIMENSION) {
            throw new IllegalArgumentException("图片宽高不能超过 8000 像素");
        }
        return normalizedActual;
    }

    private void deleteOldUploadedImage(String filename) {
        if (!hasText(filename)) return;
        Path oldFile = IMAGE_DIR.resolve(filename).normalize();
        if (!IMAGE_DIR.equals(oldFile.getParent())) return;
        try {
            Files.deleteIfExists(oldFile);
        } catch (IOException ignored) {
            // 新图片已经可用；旧文件清理失败不回滚本次上传。
        }
    }

    private MediaType mediaType(String filename) {
        return filename.toLowerCase(Locale.ROOT).endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public record ImageResource(Resource resource, MediaType mediaType) {}
}
