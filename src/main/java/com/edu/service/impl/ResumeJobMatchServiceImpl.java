package com.edu.service.impl;

import com.edu.entity.TbResumeBasicinfo;
import com.edu.service.JobKeywordService;
import com.edu.service.ResumeJobMatchService;
import com.edu.service.TbResumeBasicinfoService;
import com.edu.vo.JobFilterResultVO;
import com.edu.vo.JobKeywordVO;
import com.edu.vo.ResumeMatchResultVO;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ResumeJobMatchServiceImpl implements ResumeJobMatchService {
    private static final int MAX_RECOMMENDED = 8;

    private final TbResumeBasicinfoService resumeService;
    private final JobKeywordService keywordService;

    public ResumeJobMatchServiceImpl(TbResumeBasicinfoService resumeService,
                                     JobKeywordService keywordService) {
        this.resumeService = resumeService;
        this.keywordService = keywordService;
    }

    @Override
    public ResumeMatchResultVO match(Integer applicantId,
                                     List<JobFilterResultVO.JobSummary> jobs,
                                     List<JobKeywordVO> keywords) {
        ResumeMatchResultVO vo = new ResumeMatchResultVO();
        List<String> requiredSkills = keywords == null ? List.of() : keywords.stream()
                .map(JobKeywordVO::getKeyword)
                .toList();
        Set<String> resumeSkills = keywordService.extractKeywords(resumeText(applicantId));
        Set<String> matched = requiredSkills.stream()
                .filter(resumeSkills::contains)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        List<String> missing = requiredSkills.stream()
                .filter(skill -> !resumeSkills.contains(skill))
                .toList();
        int rate = requiredSkills.isEmpty() ? 0 : (int) Math.round(matched.size() * 100.0 / requiredSkills.size());
        vo.setMatchedSkills(List.copyOf(matched));
        vo.setMissingSkills(missing);
        vo.setRecommendedSkills(missing.stream().limit(MAX_RECOMMENDED).toList());
        vo.setMatchRate(rate);
        return vo;
    }

    private String resumeText(Integer applicantId) {
        if (applicantId == null) {
            return "";
        }
        TbResumeBasicinfo resume = resumeService.findByApplicantId(applicantId);
        if (resume == null) {
            return "";
        }
        return String.join(" ",
                nullToEmpty(resume.getJobIntension()),
                nullToEmpty(resume.getCareerCategory()),
                nullToEmpty(resume.getPersonalAdvantage()),
                nullToEmpty(resume.getJobExperience()),
                nullToEmpty(resume.getProjectExperience()),
                nullToEmpty(resume.getEducationMajor()));
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
