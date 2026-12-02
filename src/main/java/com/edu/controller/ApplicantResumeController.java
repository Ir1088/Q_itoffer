package com.edu.controller;

import com.edu.common.CategoryOptions;
import com.edu.common.AiResumeImportService;
import com.edu.common.ResumeDocumentTextExtractor;
import com.edu.entity.TbResumeBasicinfo;
import com.edu.service.TbResumeBasicinfoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Controller
@RequestMapping("/applicant")
public class ApplicantResumeController {
    private static final Path AVATAR_DIR = Paths.get("uploads", "avatars").toAbsolutePath().normalize();
    private static final Path ATTACHMENT_DIR = Paths.get("uploads", "resume-attachments").toAbsolutePath().normalize();
    private static final Set<String> ATTACHMENT_EXTENSIONS = Set.of(".pdf", ".doc", ".docx", ".jpg", ".jpeg", ".png");
    private static final long MAX_ATTACHMENT_SIZE = 10L * 1024 * 1024;

    private final TbResumeBasicinfoService resumeService;
    private final ResumeDocumentTextExtractor documentTextExtractor;
    private final AiResumeImportService aiResumeImportService;

    public ApplicantResumeController(TbResumeBasicinfoService resumeService,
                                     ResumeDocumentTextExtractor documentTextExtractor,
                                     AiResumeImportService aiResumeImportService) {
        this.resumeService = resumeService;
        this.documentTextExtractor = documentTextExtractor;
        this.aiResumeImportService = aiResumeImportService;
    }

    @GetMapping("/resume")
    public String resume(HttpSession session, Model model) {
        Integer id = ApplicantSession.currentApplicantId(session);
        if (id == null) return "redirect:/";
        TbResumeBasicinfo resume = resumeService.findByApplicantId(id);
        if (resume == null) {
            resume = new TbResumeBasicinfo();
            resume.setApplicantId(id);
        }
        populateResumeView(model, resume, session);
        return "template/reg/resume";
    }

    @PostMapping("/resume")
    public String saveResume(TbResumeBasicinfo resume,
                             @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
                             @RequestParam(value = "qualificationFile", required = false) MultipartFile qualificationFile,
                             @RequestParam(value = "trainingFile", required = false) MultipartFile trainingFile,
                             @RequestParam(value = "skillsFile", required = false) MultipartFile skillsFile,
                             HttpSession session,
                             Model model) {
        Integer id = ApplicantSession.currentApplicantId(session);
        if (id == null) return "redirect:/";
        TbResumeBasicinfo existing = resumeService.findByApplicantId(id);
        if (resume.getEducationStart() != null && resume.getEducationEnd() != null
                && resume.getEducationEnd().before(resume.getEducationStart())) {
            model.addAttribute("error", "毕业日期不能早于入学日期");
            preserveStoredFiles(resume, existing);
            populateResumeView(model, resume, session);
            return "template/reg/resume";
        }
        if (avatarFile == null || avatarFile.isEmpty()) {
            if (existing != null) resume.setHeadShot(existing.getHeadShot());
        }
        preserveSectionAttachmentWhenEmpty(resume, existing, qualificationFile, "qualification");
        preserveSectionAttachmentWhenEmpty(resume, existing, trainingFile, "training");
        preserveSectionAttachmentWhenEmpty(resume, existing, skillsFile, "skills");
        if (avatarFile != null && !avatarFile.isEmpty()) {
            try {
                String type = avatarFile.getContentType();
                if (type == null || !type.startsWith("image/")) throw new IOException("not image");
                Files.createDirectories(AVATAR_DIR);
                String original = avatarFile.getOriginalFilename();
                String extension = original != null && original.lastIndexOf('.') >= 0
                        ? original.substring(original.lastIndexOf('.')).toLowerCase() : "";
                String filename = UUID.randomUUID() + extension;
                avatarFile.transferTo(AVATAR_DIR.resolve(filename));
                resume.setHeadShot(filename);
            } catch (IOException e) {
                model.addAttribute("error", "头像上传失败，请选择图片文件");
                populateResumeView(model, resume, session);
                return "template/reg/resume";
            }
        }
        try {
            saveSectionAttachment(resume, qualificationFile, "qualification");
            saveSectionAttachment(resume, trainingFile, "training");
            saveSectionAttachment(resume, skillsFile, "skills");
        } catch (IOException e) {
            preserveStoredFiles(resume, existing);
            model.addAttribute("error", e.getMessage());
            populateResumeView(model, resume, session);
            return "template/reg/resume";
        }
        resume.setApplicantId(id);
        resumeService.saveApplicantResume(resume);
        model.addAttribute("message", "简历保存成功");
        populateResumeView(model, resume, session);
        return "template/reg/resume";
    }

    @PostMapping("/resume/ai-import")
    public String importResumeWithAi(@RequestParam("resumeFile") MultipartFile resumeFile,
                                     HttpSession session, Model model) {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null) return "redirect:/";
        TbResumeBasicinfo resume = resumeService.findByApplicantId(applicantId);
        if (resume == null) {
            resume = new TbResumeBasicinfo();
            resume.setApplicantId(applicantId);
        }
        try {
            String documentText = documentTextExtractor.extract(resumeFile);
            AiResumeImportService.AiResumeData data = aiResumeImportService.recognize(documentText);
            mergeAiResumeData(resume, data);
            model.addAttribute("message", "AI 识别完成，请检查各项内容并点击“保存简历”确认写入");
            model.addAttribute("aiImportReady", true);
        } catch (Exception exception) {
            model.addAttribute("error", exception.getMessage() == null ? "AI 简历识别失败，请稍后重试" : exception.getMessage());
        }
        populateResumeView(model, resume, session);
        return "template/reg/resume";
    }

    @GetMapping("/avatar/{filename:.+}")
    @ResponseBody
    public ResponseEntity<byte[]> avatar(@PathVariable String filename) throws IOException {
        Path file = AVATAR_DIR.resolve(filename).normalize();
        if (!file.getParent().equals(AVATAR_DIR) || !Files.exists(file)) {
            return ResponseEntity.notFound().build();
        }
        String type = Files.probeContentType(file);
        return ResponseEntity.ok()
                .contentType(type == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(type))
                .body(Files.readAllBytes(file));
    }

    @GetMapping("/resume/attachment")
    public ResponseEntity<byte[]> downloadResumeAttachment(HttpSession session) throws IOException {
        return buildAttachmentResponse(session, true);
    }

    @GetMapping("/resume/attachment/preview")
    public ResponseEntity<byte[]> previewResumeAttachment(HttpSession session) throws IOException {
        return buildAttachmentResponse(session, false);
    }

    private ResponseEntity<byte[]> buildAttachmentResponse(HttpSession session, boolean download) throws IOException {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null) return ResponseEntity.status(401).build();
        TbResumeBasicinfo resume = resumeService.findByApplicantId(applicantId);
        if (resume == null || !hasText(resume.getResumeAttachment())) return ResponseEntity.notFound().build();
        Path file = ATTACHMENT_DIR.resolve(resume.getResumeAttachment()).normalize();
        if (!file.getParent().equals(ATTACHMENT_DIR) || !Files.exists(file)) return ResponseEntity.notFound().build();
        String downloadName = hasText(resume.getAttachmentOriginalName())
                ? resume.getAttachmentOriginalName() : "resume-attachment";
        MediaType contentType = resolveAttachmentContentType(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, (download ? ContentDisposition.attachment() : ContentDisposition.inline())
                        .filename(downloadName, StandardCharsets.UTF_8).build().toString())
                .contentType(contentType)
                .body(Files.readAllBytes(file));
    }

    @GetMapping("/resume/section-attachment/{type}/{mode}")
    public ResponseEntity<byte[]> sectionAttachment(@PathVariable String type,
                                                    @PathVariable String mode,
                                                    HttpSession session) throws IOException {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null) return ResponseEntity.status(401).build();
        TbResumeBasicinfo resume = resumeService.findByApplicantId(applicantId);
        if (resume == null) return ResponseEntity.notFound().build();
        SectionAttachment attachment = switch (type) {
            case "qualification" -> new SectionAttachment(resume.getQualificationAttachment(), resume.getQualificationOriginalName());
            case "training" -> new SectionAttachment(resume.getTrainingAttachment(), resume.getTrainingOriginalName());
            case "skills" -> new SectionAttachment(resume.getSkillsAttachment(), resume.getSkillsOriginalName());
            default -> null;
        };
        if (attachment == null || !hasText(attachment.filename())) return ResponseEntity.notFound().build();
        Path file = ATTACHMENT_DIR.resolve(attachment.filename()).normalize();
        if (!file.getParent().equals(ATTACHMENT_DIR) || !Files.exists(file)) return ResponseEntity.notFound().build();
        boolean download = "download".equals(mode);
        if (!download && !"preview".equals(mode)) return ResponseEntity.notFound().build();
        String originalName = hasText(attachment.originalName()) ? attachment.originalName() : "resume-material";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, (download ? ContentDisposition.attachment() : ContentDisposition.inline())
                        .filename(originalName, StandardCharsets.UTF_8).build().toString())
                .contentType(resolveAttachmentContentType(file))
                .body(Files.readAllBytes(file));
    }

    private void populateResumeView(Model model, TbResumeBasicinfo resume, HttpSession session) {
        List<ResumeSectionStatus> sectionStatuses = List.of(
                new ResumeSectionStatus("基本名片", "basic-card", hasText(resume.getRealname())
                        && hasText(resume.getEducationLevel()) && resume.getEducationEnd() != null),
                new ResumeSectionStatus("联系方式", "contact-section", hasText(resume.getTelephone())
                        && hasText(resume.getEmail()) && hasText(resume.getCurrentLoc())),
                new ResumeSectionStatus("个人优势", "advantage-section", hasText(resume.getPersonalAdvantage())),
                new ResumeSectionStatus("期望职位", "expectation-section", hasText(resume.getJobIntension())
                        && hasText(resume.getCareerCategory())),
                new ResumeSectionStatus("工作经历", "work-section", hasText(resume.getJobExperience())),
                new ResumeSectionStatus("项目经历", "project-section", hasText(resume.getProjectExperience())),
                new ResumeSectionStatus("教育经历", "education-section", hasText(resume.getEducationSchool())
                        && hasText(resume.getEducationMajor()) && resume.getEducationStart() != null),
                new ResumeSectionStatus("资格证书", "certificate-section", hasText(resume.getQualificationAttachment())),
                new ResumeSectionStatus("培训经历", "training-section", hasText(resume.getTrainingAttachment())),
                new ResumeSectionStatus("专业技能", "skills-section", hasText(resume.getSkillsAttachment()))
        );
        List<String> missingItems = sectionStatuses.stream()
                .filter(status -> !status.completed())
                .map(ResumeSectionStatus::label)
                .toList();
        int completion = (sectionStatuses.size() - missingItems.size()) * 100 / sectionStatuses.size();
        model.addAttribute("resume", resume);
        model.addAttribute("careerCategories", CategoryOptions.CAREERS);
        model.addAttribute("qualificationPreviewable", hasPreviewableExtension(resume.getQualificationAttachment()));
        model.addAttribute("trainingPreviewable", hasPreviewableExtension(resume.getTrainingAttachment()));
        model.addAttribute("skillsPreviewable", hasPreviewableExtension(resume.getSkillsAttachment()));
        model.addAttribute("resumeSectionStatuses", sectionStatuses);
        model.addAttribute("resumeCompletion", completion);
        model.addAttribute("resumeComplete", missingItems.isEmpty());
        model.addAttribute("resumeMissingItems", missingItems);
        model.addAttribute("userEmail", session.getAttribute("applicantEmail"));
    }

    private void preserveStoredFiles(TbResumeBasicinfo resume, TbResumeBasicinfo existing) {
        if (existing == null) return;
        resume.setHeadShot(existing.getHeadShot());
        resume.setResumeAttachment(existing.getResumeAttachment());
        resume.setAttachmentOriginalName(existing.getAttachmentOriginalName());
        resume.setQualificationAttachment(existing.getQualificationAttachment());
        resume.setQualificationOriginalName(existing.getQualificationOriginalName());
        resume.setTrainingAttachment(existing.getTrainingAttachment());
        resume.setTrainingOriginalName(existing.getTrainingOriginalName());
        resume.setSkillsAttachment(existing.getSkillsAttachment());
        resume.setSkillsOriginalName(existing.getSkillsOriginalName());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleUploadTooLarge(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "上传失败，附件不能超过 10MB");
        return "redirect:/applicant/resume";
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private void mergeAiResumeData(TbResumeBasicinfo resume, AiResumeImportService.AiResumeData data) {
        if (data == null) return;
        if (hasText(data.realname())) resume.setRealname(data.realname());
        if (hasText(data.gender())) resume.setGender(data.gender());
        if (hasText(data.currentLoc())) resume.setCurrentLoc(data.currentLoc());
        if (hasText(data.residentLoc())) resume.setResidentLoc(data.residentLoc());
        if (hasText(data.telephone())) resume.setTelephone(data.telephone());
        if (hasText(data.email())) resume.setEmail(data.email());
        if (hasText(data.jobIntension())) resume.setJobIntension(data.jobIntension());
        if (hasText(data.careerCategory())) resume.setCareerCategory(data.careerCategory());
        if (hasText(data.personalAdvantage())) resume.setPersonalAdvantage(data.personalAdvantage());
        if (hasText(data.jobExperience())) resume.setJobExperience(data.jobExperience());
        if (hasText(data.educationSchool())) resume.setEducationSchool(data.educationSchool());
        if (hasText(data.educationLevel())) resume.setEducationLevel(data.educationLevel());
        if (hasText(data.educationMajor())) resume.setEducationMajor(data.educationMajor());
        if (hasText(data.projectExperience())) resume.setProjectExperience(data.projectExperience());
        java.util.Date birthday = parseAiDate(data.birthday());
        java.util.Date educationStart = parseAiDate(data.educationStart());
        java.util.Date educationEnd = parseAiDate(data.educationEnd());
        if (birthday != null) resume.setBirthday(birthday);
        if (educationStart != null) resume.setEducationStart(educationStart);
        if (educationEnd != null) resume.setEducationEnd(educationEnd);
    }

    private java.util.Date parseAiDate(String value) {
        if (!hasText(value)) return null;
        try {
            return java.sql.Date.valueOf(java.time.LocalDate.parse(value.trim()));
        } catch (java.time.format.DateTimeParseException ignored) {
            return null;
        }
    }

    private boolean hasPreviewableExtension(String filename) {
        if (!hasText(filename)) return false;
        String lower = filename.toLowerCase();
        return lower.endsWith(".pdf") || lower.endsWith(".jpg")
                || lower.endsWith(".jpeg") || lower.endsWith(".png");
    }

    private MediaType resolveAttachmentContentType(Path file) throws IOException {
        String type = Files.probeContentType(file);
        if (type != null) return MediaType.parseMediaType(type);
        String lower = file.getFileName().toString().toLowerCase();
        if (lower.endsWith(".pdf")) return MediaType.APPLICATION_PDF;
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return MediaType.IMAGE_JPEG;
        if (lower.endsWith(".png")) return MediaType.IMAGE_PNG;
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    public record ResumeSectionStatus(String label, String anchor, boolean completed) {
    }

    private void preserveSectionAttachmentWhenEmpty(TbResumeBasicinfo resume,
                                                    TbResumeBasicinfo existing,
                                                    MultipartFile file,
                                                    String type) {
        if (existing == null || (file != null && !file.isEmpty())) return;
        switch (type) {
            case "qualification" -> {
                resume.setQualificationAttachment(existing.getQualificationAttachment());
                resume.setQualificationOriginalName(existing.getQualificationOriginalName());
            }
            case "training" -> {
                resume.setTrainingAttachment(existing.getTrainingAttachment());
                resume.setTrainingOriginalName(existing.getTrainingOriginalName());
            }
            case "skills" -> {
                resume.setSkillsAttachment(existing.getSkillsAttachment());
                resume.setSkillsOriginalName(existing.getSkillsOriginalName());
            }
            default -> throw new IllegalArgumentException("unknown attachment type");
        }
    }

    private void saveSectionAttachment(TbResumeBasicinfo resume, MultipartFile file, String type) throws IOException {
        if (file == null || file.isEmpty()) return;
        if (file.getSize() > MAX_ATTACHMENT_SIZE) throw new IOException("附件上传失败，文件不能超过 10MB");
        String original = file.getOriginalFilename();
        String safeOriginal = original == null ? "resume-material" : Paths.get(original).getFileName().toString();
        int dot = safeOriginal.lastIndexOf('.');
        String extension = dot >= 0 ? safeOriginal.substring(dot).toLowerCase() : "";
        if (!ATTACHMENT_EXTENSIONS.contains(extension)) {
            throw new IOException("附件上传失败，仅支持 PDF、DOC、DOCX、JPG、PNG 文件");
        }
        Files.createDirectories(ATTACHMENT_DIR);
        String filename = UUID.randomUUID() + extension;
        file.transferTo(ATTACHMENT_DIR.resolve(filename));
        switch (type) {
            case "qualification" -> {
                resume.setQualificationAttachment(filename);
                resume.setQualificationOriginalName(safeOriginal);
            }
            case "training" -> {
                resume.setTrainingAttachment(filename);
                resume.setTrainingOriginalName(safeOriginal);
            }
            case "skills" -> {
                resume.setSkillsAttachment(filename);
                resume.setSkillsOriginalName(safeOriginal);
            }
            default -> throw new IllegalArgumentException("unknown attachment type");
        }
    }

    private record SectionAttachment(String filename, String originalName) {
    }
}
