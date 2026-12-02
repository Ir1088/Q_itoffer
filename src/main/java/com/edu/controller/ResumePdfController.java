package com.edu.controller;

import com.edu.dto.ResumeExportDTO;
import com.edu.entity.TbResumeBasicinfo;
import com.edu.service.ResumePdfService;
import com.edu.service.TbResumeBasicinfoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

@Controller
public class ResumePdfController {
    private final ResumePdfService resumePdfService;
    private final TbResumeBasicinfoService resumeService;

    public ResumePdfController(ResumePdfService resumePdfService,
                               TbResumeBasicinfoService resumeService) {
        this.resumePdfService = resumePdfService;
        this.resumeService = resumeService;
    }

    @PostMapping("/api/resume/export/pdf")
    public ResponseEntity<byte[]> exportPdf(@RequestBody ResumeExportDTO exportDTO,
                                            HttpSession session) {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录后再导出 PDF");
        }

        TbResumeBasicinfo storedResume = resumeService.findByApplicantId(applicantId);
        if (exportDTO.getBasicinfoId() != null && storedResume != null
                && !exportDTO.getBasicinfoId().equals(storedResume.getBasicinfoId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "无权导出该简历");
        }

        byte[] pdf = resumePdfService.generate(exportDTO, storedResume);
        String filename = resumePdfService.exportFilename(exportDTO);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(filename, StandardCharsets.UTF_8).build().toString())
                .body(pdf);
    }
}
