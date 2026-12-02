package com.edu.service.impl;

import com.edu.common.CityCatalog;
import com.edu.common.CompanySizeParser;
import com.edu.common.JobCategoryCatalog;
import com.edu.common.SalaryRangeParser;
import com.edu.dto.JobFilterExecuteDTO;
import com.edu.entity.JobFilterPlan;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.entity.TbJobapply;
import com.edu.service.JobFilterPlanService;
import com.edu.service.JobFilterService;
import com.edu.service.TbCompanyService;
import com.edu.service.TbJobService;
import com.edu.service.TbJobapplyService;
import com.edu.vo.JobFilterResultVO;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class JobFilterServiceImpl implements JobFilterService {
    private final JobFilterPlanService planService;
    private final TbJobService jobService;
    private final TbCompanyService companyService;
    private final TbJobapplyService jobapplyService;

    public JobFilterServiceImpl(JobFilterPlanService planService,
                                TbJobService jobService,
                                TbCompanyService companyService,
                                TbJobapplyService jobapplyService) {
        this.planService = planService;
        this.jobService = jobService;
        this.companyService = companyService;
        this.jobapplyService = jobapplyService;
    }

    @Override
    public JobFilterResultVO execute(Integer applicantId, JobFilterExecuteDTO dto) {
        if (applicantId == null) {
            throw new IllegalStateException("请先登录求职者账号");
        }
        Criteria criteria = criteriaOf(applicantId, dto);
        List<JobFilterResultVO.JobSummary> matched = findMatchedJobs(applicantId, criteria);

        int safeSize = Math.min(Math.max(criteria.size(), 5), 50);
        int totalPages = Math.max(1, (matched.size() + safeSize - 1) / safeSize);
        int safePage = Math.min(Math.max(criteria.page(), 1), totalPages);
        int from = Math.min((safePage - 1) * safeSize, matched.size());
        int to = Math.min(from + safeSize, matched.size());

        JobFilterResultVO vo = new JobFilterResultVO();
        vo.setTotal(matched.size());
        vo.setPage(safePage);
        vo.setSize(safeSize);
        vo.setJobs(matched.subList(from, to));
        return vo;
    }

    @Override
    public JobFilterResultVO executeForAnalysis(Integer applicantId, JobFilterExecuteDTO dto) {
        if (applicantId == null) {
            throw new IllegalStateException("请先登录求职者账号");
        }
        Criteria criteria = criteriaOf(applicantId, dto);
        List<JobFilterResultVO.JobSummary> matched = findMatchedJobs(applicantId, criteria);
        JobFilterResultVO vo = new JobFilterResultVO();
        vo.setTotal(matched.size());
        vo.setPage(1);
        vo.setSize(matched.size());
        vo.setJobs(matched);
        return vo;
    }

    private List<JobFilterResultVO.JobSummary> findMatchedJobs(Integer applicantId, Criteria criteria) {
        Map<Integer, TbCompany> companies = companyService.list().stream()
                .filter(company -> Integer.valueOf(1).equals(company.getCompanyState()))
                .collect(Collectors.toMap(TbCompany::getCompanyId, Function.identity(), (a, b) -> a));
        Set<Integer> appliedJobIds = jobapplyService.findByApplicantId(applicantId).stream()
                .map(TbJobapply::getJobId)
                .collect(Collectors.toSet());

        return jobService.findOpenJobs().stream()
                .filter(job -> !appliedJobIds.contains(job.getJobId()))
                .filter(job -> companies.containsKey(job.getCompanyId()))
                .filter(job -> matches(job, companies.get(job.getCompanyId()), criteria))
                .sorted(Comparator.comparing(TbJob::getJobId, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(job -> toSummary(job, companies.get(job.getCompanyId())))
                .toList();
    }

    private Criteria criteriaOf(Integer applicantId, JobFilterExecuteDTO dto) {
        JobFilterExecuteDTO input = dto == null ? new JobFilterExecuteDTO() : dto;
        if (input.getPlanId() != null) {
            JobFilterPlan plan = planService.getOwnedPlan(applicantId, input.getPlanId());
            return new Criteria(
                    safePage(input.getPage()), safeSize(input.getSize()), plan.getTargetCity(),
                    input.getKeyword(),
                    plan.getJobNameInclude(), plan.getJobNameExclude(),
                    plan.getCompanyNameInclude(), plan.getCompanyNameExclude(), plan.getJobDescExclude(),
                    plan.getSalaryMin(), plan.getSalaryMax(), plan.getCompanySizeMin(), plan.getCompanySizeMax(),
                    plan.getEducationRequirement(), plan.getWorkExperience(), plan.getIndustry(), plan.getJobCategory(),
                    Boolean.TRUE.equals(plan.getExcludeOutsource()), Boolean.TRUE.equals(plan.getExcludeAgency()),
                    Boolean.TRUE.equals(plan.getActiveCompanyOnly()));
        }
        return new Criteria(
                safePage(input.getPage()), safeSize(input.getSize()), input.getTargetCity(),
                input.getKeyword(),
                input.getJobNameInclude(), input.getJobNameExclude(),
                input.getCompanyNameInclude(), input.getCompanyNameExclude(), input.getJobDescExclude(),
                input.getSalaryMin(), input.getSalaryMax(), input.getCompanySizeMin(), input.getCompanySizeMax(),
                input.getEducationRequirement(), input.getWorkExperience(), input.getIndustry(), input.getJobCategory(),
                Boolean.TRUE.equals(input.getExcludeOutsource()), Boolean.TRUE.equals(input.getExcludeAgency()),
                Boolean.TRUE.equals(input.getActiveCompanyOnly()));
    }

    private boolean matches(TbJob job, TbCompany company, Criteria criteria) {
        if (!CityCatalog.matchesArea(job.getJobArea(), criteria.targetCity())
                && !CityCatalog.matchesArea(company.getCompanyArea(), criteria.targetCity())) {
            return false;
        }
        if (!isBlank(criteria.industry()) && !criteria.industry().equals(company.getCompanyIndustry())) {
            return false;
        }
        if (!matchesInclude(job.getJobName(), criteria.jobNameInclude())) {
            return false;
        }
        if (!isBlank(criteria.keyword()) && !contains(join(job.getJobName(), job.getJobDesc()), criteria.keyword())) {
            return false;
        }
        if (matchesAny(job.getJobName(), criteria.jobNameExclude())) {
            return false;
        }
        if (!matchesInclude(company.getCompanyName(), criteria.companyNameInclude())) {
            return false;
        }
        if (matchesAny(company.getCompanyName(), criteria.companyNameExclude())) {
            return false;
        }
        if (matchesAny(job.getJobDesc(), criteria.jobDescExclude())) {
            return false;
        }
        if (!SalaryRangeParser.overlaps(job.getJobSalary(), criteria.salaryMin(), criteria.salaryMax())) {
            return false;
        }
        if (!CompanySizeParser.overlaps(company.getCompanySize(), criteria.companySizeMin(), criteria.companySizeMax())) {
            return false;
        }
        String joined = join(job.getJobName(), job.getJobDesc(), company.getCompanyName(), company.getCompanyBrief(), company.getCompanyType());
        if (criteria.excludeOutsource() && containsAny(joined, List.of("外包", "驻场", "外派"))) {
            return false;
        }
        if (criteria.excludeAgency() && containsAny(joined, List.of("猎头", "中介", "人力资源", "劳务", "派遣"))) {
            return false;
        }
        if (!isBlank(criteria.educationRequirement()) && !contains(job.getJobDesc(), criteria.educationRequirement())) {
            return false;
        }
        if (!isBlank(criteria.workExperience()) && !contains(job.getJobDesc(), criteria.workExperience())) {
            return false;
        }
        if (!isBlank(criteria.jobCategory()) && !containsAny(joined, categoryTokens(criteria.jobCategory()))) {
            return false;
        }
        if (criteria.activeCompanyOnly() && parseInt(company.getCompanyViewnum()) <= 0) {
            return false;
        }
        return true;
    }

    private JobFilterResultVO.JobSummary toSummary(TbJob job, TbCompany company) {
        JobFilterResultVO.JobSummary summary = new JobFilterResultVO.JobSummary();
        summary.setJobId(job.getJobId());
        summary.setJobName(job.getJobName());
        summary.setJobSalary(job.getJobSalary());
        summary.setJobArea(job.getJobArea());
        summary.setJobDesc(job.getJobDesc());
        summary.setCompanyId(company.getCompanyId());
        summary.setCompanyName(company.getCompanyName());
        summary.setCompanyArea(company.getCompanyArea());
        summary.setCompanySize(company.getCompanySize());
        summary.setCompanyIndustry(company.getCompanyIndustry());
        return summary;
    }

    private boolean matchesInclude(String value, String rawTokens) {
        List<String> tokens = tokens(rawTokens);
        return tokens.isEmpty() || containsAny(value, tokens);
    }

    private boolean matchesAny(String value, String rawTokens) {
        return containsAny(value, tokens(rawTokens));
    }

    private boolean containsAny(String value, List<String> tokens) {
        return tokens.stream().anyMatch(token -> contains(value, token));
    }

    private boolean contains(String value, String token) {
        return !isBlank(token) && value != null
                && value.toLowerCase(Locale.ROOT).contains(token.toLowerCase(Locale.ROOT));
    }

    private List<String> tokens(String value) {
        if (isBlank(value)) {
            return List.of();
        }
        return Arrays.stream(value.split("[,，、\\s]+"))
                .map(String::trim)
                .filter(token -> !token.isBlank())
                .distinct()
                .toList();
    }

    private List<String> categoryTokens(String category) {
        if (isBlank(category)) {
            return List.of();
        }
        for (JobCategoryCatalog.Group group : JobCategoryCatalog.GROUPS) {
            if (category.equals(group.name())) {
                return group.jobs();
            }
            if (group.jobs().contains(category)) {
                return List.of(category);
            }
        }
        return List.of(category);
    }

    private String join(String... values) {
        return Arrays.stream(values)
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.joining(" "));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private int parseInt(String value) {
        try {
            return value == null || value.isBlank() ? 0 : Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private int safePage(Integer page) {
        return page == null ? 1 : page;
    }

    private int safeSize(Integer size) {
        return size == null ? 20 : size;
    }

    private record Criteria(int page,
                            int size,
                            String targetCity,
                            String keyword,
                            String jobNameInclude,
                            String jobNameExclude,
                            String companyNameInclude,
                            String companyNameExclude,
                            String jobDescExclude,
                            Integer salaryMin,
                            Integer salaryMax,
                            Integer companySizeMin,
                            Integer companySizeMax,
                            String educationRequirement,
                            String workExperience,
                            String industry,
                            String jobCategory,
                            boolean excludeOutsource,
                            boolean excludeAgency,
                            boolean activeCompanyOnly) {
    }
}
