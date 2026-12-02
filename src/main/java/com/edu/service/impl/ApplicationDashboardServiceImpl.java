package com.edu.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.edu.common.JobCategoryCatalog;
import com.edu.entity.BatchApplicationItem;
import com.edu.entity.BatchApplicationTask;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.entity.TbJobapply;
import com.edu.service.ApplicationDashboardService;
import com.edu.service.BatchApplicationItemService;
import com.edu.service.BatchApplicationTaskService;
import com.edu.service.JobKeywordService;
import com.edu.service.TbCompanyService;
import com.edu.service.TbJobService;
import com.edu.service.TbJobapplyService;
import com.edu.vo.AdminApplicationDashboardVO;
import com.edu.vo.ApplicantJobDashboardVO;
import com.edu.vo.DashboardPointVO;
import com.edu.vo.JobFilterResultVO;
import com.edu.vo.JobKeywordVO;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ApplicationDashboardServiceImpl implements ApplicationDashboardService {
    private static final ZoneId ZONE = ZoneId.systemDefault();
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("MM-dd");

    private final TbJobapplyService jobapplyService;
    private final TbJobService jobService;
    private final TbCompanyService companyService;
    private final BatchApplicationTaskService taskService;
    private final BatchApplicationItemService itemService;
    private final JobKeywordService keywordService;

    public ApplicationDashboardServiceImpl(TbJobapplyService jobapplyService,
                                           TbJobService jobService,
                                           TbCompanyService companyService,
                                           BatchApplicationTaskService taskService,
                                           BatchApplicationItemService itemService,
                                           JobKeywordService keywordService) {
        this.jobapplyService = jobapplyService;
        this.jobService = jobService;
        this.companyService = companyService;
        this.taskService = taskService;
        this.itemService = itemService;
        this.keywordService = keywordService;
    }

    @Override
    public ApplicantJobDashboardVO applicantDashboard(Integer applicantId) {
        if (applicantId == null) {
            throw new IllegalArgumentException("请先登录求职者账号");
        }
        List<TbJobapply> applications = jobapplyService.findByApplicantId(applicantId);
        Map<Integer, TbJob> jobs = jobsByApplications(applications);
        List<BatchApplicationTask> tasks = taskService.list(Wrappers.<BatchApplicationTask>lambdaQuery()
                .eq(BatchApplicationTask::getUserId, applicantId));
        List<BatchApplicationItem> items = itemService.list(Wrappers.<BatchApplicationItem>lambdaQuery()
                .eq(BatchApplicationItem::getUserId, applicantId));

        ApplicantJobDashboardVO vo = new ApplicantJobDashboardVO();
        vo.setTodayApplyCount(applications.stream().filter(this::isToday).count());
        vo.setTotalApplyCount(applications.size());
        vo.setPendingCount(countState(applications, 0));
        vo.setViewedCount(countState(applications, 1));
        vo.setInterviewInviteCount(countState(applications, 2));
        vo.setRejectedCount(countState(applications, 3));
        vo.setBatchSuccessRate(successRate(tasks));
        vo.setSevenDayTrend(trend(applications));
        vo.setCategoryDistribution(distribution(applications, apply -> categoryOf(jobs.get(apply.getJobId()))));
        vo.setCityDistribution(distribution(applications, apply -> text(jobs.get(apply.getJobId()) == null ? null : jobs.get(apply.getJobId()).getJobArea(), "未填写城市")));
        vo.setFilteredReasonDistribution(reasonDistribution(items));
        return vo;
    }

    @Override
    public AdminApplicationDashboardVO adminDashboard() {
        List<TbJobapply> applications = jobapplyService.list();
        Map<Integer, TbJob> jobs = jobsByApplications(applications);
        List<BatchApplicationTask> tasks = taskService.list();
        List<BatchApplicationItem> items = itemService.list();

        AdminApplicationDashboardVO vo = new AdminApplicationDashboardVO();
        vo.setActiveApplicantCount(applications.stream()
                .filter(this::inLastSevenDays)
                .map(TbJobapply::getApplicantId)
                .filter(Objects::nonNull)
                .distinct()
                .count());
        vo.setActiveCompanyCount(applications.stream()
                .filter(this::inLastSevenDays)
                .map(apply -> jobs.get(apply.getJobId()))
                .filter(Objects::nonNull)
                .map(TbJob::getCompanyId)
                .filter(Objects::nonNull)
                .distinct()
                .count());
        vo.setApplicationSuccessRate(applications.isEmpty() ? 0 : (int) Math.round(countState(applications, 2) * 100.0 / applications.size()));
        vo.setAbnormalTaskCount(tasks.stream().filter(task -> "FAILED".equals(task.getStatus()) || safeInt(task.getFailedCount()) > 0).count());
        vo.setApplicationTrend(trend(applications));
        vo.setHotJobKeywords(hotKeywords(jobs.values().stream().toList()));
        vo.setHighFrequencyFailureReasons(reasonDistribution(items));
        return vo;
    }

    private Map<Integer, TbJob> jobsByApplications(List<TbJobapply> applications) {
        List<Integer> ids = applications.stream().map(TbJobapply::getJobId).filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? Map.of() : jobService.listByIds(ids).stream()
                .collect(Collectors.toMap(TbJob::getJobId, Function.identity(), (a, b) -> a));
    }

    private Map<Integer, TbCompany> companiesByJobs(Map<Integer, TbJob> jobs) {
        List<Integer> ids = jobs.values().stream().map(TbJob::getCompanyId).filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? Map.of() : companyService.listByIds(ids).stream()
                .collect(Collectors.toMap(TbCompany::getCompanyId, Function.identity(), (a, b) -> a));
    }

    private List<DashboardPointVO> trend(List<TbJobapply> applications) {
        LocalDate today = LocalDate.now(ZONE);
        Map<LocalDate, Long> counts = applications.stream()
                .filter(apply -> apply.getApplyDate() != null)
                .collect(Collectors.groupingBy(apply -> toLocalDate(apply.getApplyDate()), Collectors.counting()));
        List<DashboardPointVO> points = java.util.stream.IntStream.rangeClosed(0, 6)
                .mapToObj(offset -> today.minusDays(6L - offset))
                .map(day -> new DashboardPointVO(day.format(DAY_FORMAT), counts.getOrDefault(day, 0L), 0))
                .toList();
        return withPercent(points);
    }

    private List<DashboardPointVO> distribution(List<TbJobapply> applications, Function<TbJobapply, String> classifier) {
        Map<String, Long> counts = applications.stream()
                .map(classifier)
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return topPoints(counts, 8);
    }

    private List<DashboardPointVO> reasonDistribution(List<BatchApplicationItem> items) {
        Map<String, Long> counts = items.stream()
                .filter(item -> item.getFailureReason() != null && !item.getFailureReason().isBlank())
                .collect(Collectors.groupingBy(item -> normalizeReason(item.getFailureReason()), Collectors.counting()));
        return topPoints(counts, 8);
    }

    private List<DashboardPointVO> hotKeywords(List<TbJob> jobs) {
        List<JobFilterResultVO.JobSummary> summaries = jobs.stream()
                .map(this::summaryOf)
                .toList();
        List<JobKeywordVO> keywords = keywordService.analyze(summaries);
        return keywords.stream()
                .map(keyword -> new DashboardPointVO(keyword.getKeyword(), keyword.getCount(), keyword.getPercent()))
                .toList();
    }

    private JobFilterResultVO.JobSummary summaryOf(TbJob job) {
        JobFilterResultVO.JobSummary summary = new JobFilterResultVO.JobSummary();
        summary.setJobId(job.getJobId());
        summary.setJobName(job.getJobName());
        summary.setJobDesc(job.getJobDesc());
        return summary;
    }

    private String categoryOf(TbJob job) {
        if (job == null) {
            return "未知类别";
        }
        String joined = text(job.getJobName(), "") + " " + text(job.getJobDesc(), "");
        String lower = joined.toLowerCase(Locale.ROOT);
        for (JobCategoryCatalog.Group group : JobCategoryCatalog.GROUPS) {
            for (String token : group.jobs()) {
                if (lower.contains(token.toLowerCase(Locale.ROOT))) {
                    return group.name();
                }
            }
        }
        return "其他职位";
    }

    private List<DashboardPointVO> topPoints(Map<String, Long> counts, int limit) {
        List<DashboardPointVO> points = counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry::getKey))
                .limit(limit)
                .map(entry -> new DashboardPointVO(entry.getKey(), entry.getValue(), 0))
                .toList();
        return withPercent(points);
    }

    private List<DashboardPointVO> withPercent(List<DashboardPointVO> points) {
        long max = points.stream().mapToLong(DashboardPointVO::getValue).max().orElse(0);
        for (DashboardPointVO point : points) {
            point.setPercent(max == 0 ? 0 : Math.max(6, (int) Math.round(point.getValue() * 100.0 / max)));
        }
        return points;
    }

    private boolean isToday(TbJobapply apply) {
        return apply.getApplyDate() != null && toLocalDate(apply.getApplyDate()).equals(LocalDate.now(ZONE));
    }

    private boolean inLastSevenDays(TbJobapply apply) {
        if (apply.getApplyDate() == null) {
            return false;
        }
        LocalDate day = toLocalDate(apply.getApplyDate());
        LocalDate start = LocalDate.now(ZONE).minusDays(6);
        return !day.isBefore(start);
    }

    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZONE).toLocalDate();
    }

    private long countState(List<TbJobapply> applications, int state) {
        return applications.stream().filter(apply -> Integer.valueOf(state).equals(apply.getApplyState())).count();
    }

    private int successRate(List<BatchApplicationTask> tasks) {
        int success = tasks.stream().mapToInt(task -> safeInt(task.getSuccessCount())).sum();
        int total = tasks.stream().mapToInt(task -> safeInt(task.getSuccessCount()) + safeInt(task.getFailedCount()) + safeInt(task.getSkippedCount())).sum();
        return total == 0 ? 0 : (int) Math.round(success * 100.0 / total);
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private String normalizeReason(String reason) {
        String value = reason.trim();
        return value.length() > 24 ? value.substring(0, 24) + "..." : value;
    }

    private String text(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
