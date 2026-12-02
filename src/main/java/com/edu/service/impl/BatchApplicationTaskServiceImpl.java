package com.edu.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.common.BatchApplicationItemStatus;
import com.edu.common.BatchApplicationStatus;
import com.edu.dto.BatchApplicationCreateDTO;
import com.edu.dto.JobFilterExecuteDTO;
import com.edu.entity.BatchApplicationItem;
import com.edu.entity.BatchApplicationTask;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.entity.TbJobapply;
import com.edu.entity.TbResumeBasicinfo;
import com.edu.mapper.BatchApplicationTaskMapper;
import com.edu.service.BatchApplicationItemService;
import com.edu.service.BatchApplicationTaskService;
import com.edu.service.GreetingTemplateService;
import com.edu.service.JobFilterPlanService;
import com.edu.service.JobFilterService;
import com.edu.service.TbJobService;
import com.edu.service.TbJobapplyService;
import com.edu.service.TbResumeBasicinfoService;
import com.edu.service.TbCompanyService;
import com.edu.vo.BatchApplicationTaskVO;
import com.edu.vo.JobFilterResultVO;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BatchApplicationTaskServiceImpl
        extends ServiceImpl<BatchApplicationTaskMapper, BatchApplicationTask>
        implements BatchApplicationTaskService {
    private static final int MAX_RETRY_COUNT = 2;

    private final BatchApplicationItemService itemService;
    private final JobFilterService filterService;
    private final JobFilterPlanService filterPlanService;
    private final TbResumeBasicinfoService resumeService;
    private final TbJobService jobService;
    private final TbJobapplyService jobapplyService;
    private final TbCompanyService companyService;
    private final GreetingTemplateService greetingTemplateService;

    public BatchApplicationTaskServiceImpl(BatchApplicationItemService itemService,
                                           JobFilterService filterService,
                                           JobFilterPlanService filterPlanService,
                                           TbResumeBasicinfoService resumeService,
                                           TbJobService jobService,
                                           TbJobapplyService jobapplyService,
                                           TbCompanyService companyService,
                                           GreetingTemplateService greetingTemplateService) {
        this.itemService = itemService;
        this.filterService = filterService;
        this.filterPlanService = filterPlanService;
        this.resumeService = resumeService;
        this.jobService = jobService;
        this.jobapplyService = jobapplyService;
        this.companyService = companyService;
        this.greetingTemplateService = greetingTemplateService;
    }

    @Override
    public JobFilterResultVO preview(Integer applicantId, Long filterPlanId) {
        requireApplicant(applicantId);
        if (filterPlanId == null) {
            throw new IllegalArgumentException("请选择筛选方案");
        }
        filterPlanService.getOwnedPlan(applicantId, filterPlanId);
        JobFilterExecuteDTO dto = new JobFilterExecuteDTO();
        dto.setPlanId(filterPlanId);
        dto.setPage(1);
        dto.setSize(DEFAULT_MAX_TASK_ITEMS);
        return filterService.execute(applicantId, dto);
    }

    @Override
    @Transactional
    public BatchApplicationTask createTask(Integer applicantId, BatchApplicationCreateDTO dto) {
        requireApplicant(applicantId);
        if (dto == null || dto.getFilterPlanId() == null) {
            throw new IllegalArgumentException("请选择筛选方案");
        }
        if (dto.getResumeId() == null) {
            throw new IllegalArgumentException("请选择投递简历");
        }
        filterPlanService.getOwnedPlan(applicantId, dto.getFilterPlanId());
        TbResumeBasicinfo resume = resumeService.getById(dto.getResumeId());
        if (resume == null || !applicantId.equals(resume.getApplicantId())) {
            throw new IllegalArgumentException("简历不存在或无权使用");
        }
        JobFilterResultVO preview = preview(applicantId, dto.getFilterPlanId());
        List<JobFilterResultVO.JobSummary> jobs = preview.getJobs() == null ? List.of() : preview.getJobs();
        if (jobs.isEmpty()) {
            throw new IllegalArgumentException("当前方案没有可投递职位");
        }

        Date now = new Date();
        BatchApplicationTask task = new BatchApplicationTask();
        task.setUserId(applicantId);
        task.setResumeId(dto.getResumeId());
        task.setFilterPlanId(dto.getFilterPlanId());
        task.setTaskName(normalizeTaskName(dto.getTaskName()));
        task.setStatus(BatchApplicationStatus.READY.name());
        task.setTotalCount(jobs.size());
        task.setPendingCount(jobs.size());
        task.setSuccessCount(0);
        task.setFailedCount(0);
        task.setSkippedCount(0);
        task.setCurrentIndex(0);
        task.setGreetingTemplateId(dto.getGreetingTemplateId());
        task.setCreatedAt(now);
        task.setUpdatedAt(now);
        task.setVersion(0);
        save(task);

        Set<Integer> insertedJobIds = itemService.list(Wrappers.<BatchApplicationItem>lambdaQuery()
                        .eq(BatchApplicationItem::getTaskId, task.getId()))
                .stream()
                .map(BatchApplicationItem::getJobId)
                .collect(Collectors.toSet());
        List<BatchApplicationItem> items = jobs.stream()
                .filter(job -> job.getJobId() != null && insertedJobIds.add(job.getJobId()))
                .map(job -> newItem(task, job.getJobId(), now))
                .toList();
        itemService.saveBatch(items);
        refreshCounts(task.getId());
        return getById(task.getId());
    }

    @Override
    @Transactional
    public BatchApplicationTask processNextChunk(Integer applicantId, Long taskId) {
        BatchApplicationTask task = getOwnedTask(applicantId, taskId);
        if (BatchApplicationStatus.CANCELLED.name().equals(task.getStatus())
                || BatchApplicationStatus.COMPLETED.name().equals(task.getStatus())) {
            return task;
        }
        if (BatchApplicationStatus.PAUSED.name().equals(task.getStatus())) {
            return task;
        }
        Date now = new Date();
        boolean locked = update(Wrappers.<BatchApplicationTask>lambdaUpdate()
                .eq(BatchApplicationTask::getId, taskId)
                .eq(BatchApplicationTask::getUserId, applicantId)
                .in(BatchApplicationTask::getStatus, BatchApplicationStatus.READY.name(), BatchApplicationStatus.RUNNING.name(), BatchApplicationStatus.FAILED.name())
                .set(BatchApplicationTask::getStatus, BatchApplicationStatus.RUNNING.name())
                .set(task.getStartedAt() == null, BatchApplicationTask::getStartedAt, now)
                .set(BatchApplicationTask::getUpdatedAt, now)
                .setSql("version = version + 1"));
        if (!locked) {
            return getOwnedTask(applicantId, taskId);
        }
        List<BatchApplicationItem> items = nextRunnableItems(taskId);
        for (BatchApplicationItem item : items) {
            BatchApplicationTask latest = getById(taskId);
            if (BatchApplicationStatus.PAUSED.name().equals(latest.getStatus())
                    || BatchApplicationStatus.CANCELLED.name().equals(latest.getStatus())) {
                break;
            }
            processItem(item);
        }
        refreshCounts(taskId);
        return getById(taskId);
    }

    @Override
    public void pause(Integer applicantId, Long taskId) {
        getOwnedTask(applicantId, taskId);
        update(Wrappers.<BatchApplicationTask>lambdaUpdate()
                .eq(BatchApplicationTask::getId, taskId)
                .eq(BatchApplicationTask::getUserId, applicantId)
                .eq(BatchApplicationTask::getStatus, BatchApplicationStatus.RUNNING.name())
                .set(BatchApplicationTask::getStatus, BatchApplicationStatus.PAUSED.name())
                .set(BatchApplicationTask::getPausedAt, new Date())
                .set(BatchApplicationTask::getUpdatedAt, new Date())
                .setSql("version = version + 1"));
    }

    @Override
    public void resume(Integer applicantId, Long taskId) {
        getOwnedTask(applicantId, taskId);
        update(Wrappers.<BatchApplicationTask>lambdaUpdate()
                .eq(BatchApplicationTask::getId, taskId)
                .eq(BatchApplicationTask::getUserId, applicantId)
                .eq(BatchApplicationTask::getStatus, BatchApplicationStatus.PAUSED.name())
                .set(BatchApplicationTask::getStatus, BatchApplicationStatus.READY.name())
                .set(BatchApplicationTask::getUpdatedAt, new Date())
                .setSql("version = version + 1"));
    }

    @Override
    @Transactional
    public void cancel(Integer applicantId, Long taskId) {
        getOwnedTask(applicantId, taskId);
        update(Wrappers.<BatchApplicationTask>lambdaUpdate()
                .eq(BatchApplicationTask::getId, taskId)
                .eq(BatchApplicationTask::getUserId, applicantId)
                .notIn(BatchApplicationTask::getStatus, BatchApplicationStatus.COMPLETED.name(), BatchApplicationStatus.CANCELLED.name())
                .set(BatchApplicationTask::getStatus, BatchApplicationStatus.CANCELLED.name())
                .set(BatchApplicationTask::getFinishedAt, new Date())
                .set(BatchApplicationTask::getUpdatedAt, new Date())
                .setSql("version = version + 1"));
        itemService.update(Wrappers.<BatchApplicationItem>lambdaUpdate()
                .eq(BatchApplicationItem::getTaskId, taskId)
                .eq(BatchApplicationItem::getStatus, BatchApplicationItemStatus.PENDING.name())
                .set(BatchApplicationItem::getStatus, BatchApplicationItemStatus.SKIPPED.name())
                .set(BatchApplicationItem::getFailureReason, "任务已取消")
                .set(BatchApplicationItem::getProcessedAt, new Date()));
        refreshCounts(taskId);
    }

    @Override
    public BatchApplicationTask getOwnedTask(Integer applicantId, Long taskId) {
        requireApplicant(applicantId);
        if (taskId == null) {
            throw new IllegalArgumentException("任务不存在");
        }
        BatchApplicationTask task = getOne(Wrappers.<BatchApplicationTask>lambdaQuery()
                .eq(BatchApplicationTask::getId, taskId)
                .eq(BatchApplicationTask::getUserId, applicantId)
                .last("LIMIT 1"));
        if (task == null) {
            throw new IllegalArgumentException("任务不存在或无权访问");
        }
        return task;
    }

    @Override
    public List<BatchApplicationTaskVO> listTasks(Integer applicantId) {
        requireApplicant(applicantId);
        return list(Wrappers.<BatchApplicationTask>lambdaQuery()
                .eq(BatchApplicationTask::getUserId, applicantId)
                .orderByDesc(BatchApplicationTask::getCreatedAt)
                .orderByDesc(BatchApplicationTask::getId))
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    public List<BatchApplicationItem> listItems(Integer applicantId, Long taskId) {
        getOwnedTask(applicantId, taskId);
        return itemService.list(Wrappers.<BatchApplicationItem>lambdaQuery()
                .eq(BatchApplicationItem::getTaskId, taskId)
                .orderByAsc(BatchApplicationItem::getId));
    }

    @Transactional
    protected void processItem(BatchApplicationItem item) {
        boolean locked = itemService.update(Wrappers.<BatchApplicationItem>lambdaUpdate()
                .eq(BatchApplicationItem::getId, item.getId())
                .in(BatchApplicationItem::getStatus, BatchApplicationItemStatus.PENDING.name(), BatchApplicationItemStatus.FAILED.name())
                .lt(BatchApplicationItem::getRetryCount, MAX_RETRY_COUNT + 1)
                .set(BatchApplicationItem::getStatus, BatchApplicationItemStatus.PROCESSING.name())
                .set(BatchApplicationItem::getUpdatedAt, new Date()));
        if (!locked) {
            return;
        }
        BatchApplicationItem current = itemService.getById(item.getId());
        try {
            SkipReason skipReason = validateItem(current);
            if (skipReason != null) {
                finishItem(current, BatchApplicationItemStatus.SKIPPED, skipReason.message(), null, false);
                return;
            }
            BatchApplicationTask task = getById(current.getTaskId());
            String greeting = greetingTemplateService.renderForJob(current.getUserId(),
                    task == null ? null : task.getGreetingTemplateId(), current.getJobId());
            jobapplyService.submitApplication(current.getUserId(), current.getJobId(), greeting);
            Integer applyId = latestApplicationId(current.getUserId(), current.getJobId());
            finishItem(current, BatchApplicationItemStatus.SUCCESS, null, applyId, false);
        } catch (IllegalStateException businessError) {
            finishItem(current, BatchApplicationItemStatus.SKIPPED, businessError.getMessage(), null, false);
        } catch (RuntimeException systemError) {
            boolean retryable = (current.getRetryCount() == null ? 0 : current.getRetryCount()) < MAX_RETRY_COUNT;
            finishItem(current, retryable ? BatchApplicationItemStatus.PENDING : BatchApplicationItemStatus.FAILED,
                    retryable ? "系统异常，等待重试" : "系统异常，已达到最大重试次数", null, retryable);
        }
    }

    private List<BatchApplicationItem> nextRunnableItems(Long taskId) {
        return itemService.list(Wrappers.<BatchApplicationItem>lambdaQuery()
                .eq(BatchApplicationItem::getTaskId, taskId)
                .in(BatchApplicationItem::getStatus,
                        BatchApplicationItemStatus.PENDING.name(),
                        BatchApplicationItemStatus.FAILED.name())
                .lt(BatchApplicationItem::getRetryCount, MAX_RETRY_COUNT + 1)
                .orderByAsc(BatchApplicationItem::getId)
                .last("LIMIT " + DEFAULT_CHUNK_SIZE));
    }

    private SkipReason validateItem(BatchApplicationItem item) {
        TbJob job = jobService.getById(item.getJobId());
        if (job == null) {
            return new SkipReason("职位不存在");
        }
        if (!Integer.valueOf(0).equals(job.getJobState())) {
            return new SkipReason("职位已下架");
        }
        if (job.getCompanyId() == null || job.getJobName() == null || job.getJobName().isBlank()) {
            return new SkipReason("职位信息不完整");
        }
        TbCompany company = companyService.getById(job.getCompanyId());
        if (company == null || !Integer.valueOf(1).equals(company.getCompanyState())) {
            return new SkipReason("企业异常或已停用");
        }
        long existing = jobapplyService.count(Wrappers.<TbJobapply>lambdaQuery()
                .eq(TbJobapply::getApplicantId, item.getUserId())
                .eq(TbJobapply::getJobId, item.getJobId()));
        return existing > 0 ? new SkipReason("该职位已经申请过") : null;
    }

    private void finishItem(BatchApplicationItem item, BatchApplicationItemStatus status, String reason,
                            Integer applicationId, boolean incrementRetry) {
        Date now = new Date();
        itemService.update(Wrappers.<BatchApplicationItem>lambdaUpdate()
                .eq(BatchApplicationItem::getId, item.getId())
                .set(BatchApplicationItem::getStatus, status.name())
                .set(BatchApplicationItem::getFailureReason, reason)
                .set(BatchApplicationItem::getApplicationId, applicationId)
                .set(BatchApplicationItem::getProcessedAt, status == BatchApplicationItemStatus.PENDING ? null : now)
                .set(BatchApplicationItem::getUpdatedAt, now)
                .setSql(incrementRetry, "retry_count = retry_count + 1"));
    }

    private void refreshCounts(Long taskId) {
        List<BatchApplicationItem> items = itemService.list(Wrappers.<BatchApplicationItem>lambdaQuery()
                .eq(BatchApplicationItem::getTaskId, taskId));
        int pending = 0;
        int success = 0;
        int failed = 0;
        int skipped = 0;
        for (BatchApplicationItem item : items) {
            if (BatchApplicationItemStatus.SUCCESS.name().equals(item.getStatus())) success++;
            else if (BatchApplicationItemStatus.FAILED.name().equals(item.getStatus())) failed++;
            else if (BatchApplicationItemStatus.SKIPPED.name().equals(item.getStatus())) skipped++;
            else pending++;
        }
        BatchApplicationTask task = getById(taskId);
        String status = task.getStatus();
        Date finishedAt = task.getFinishedAt();
        if ((pending == 0) && !BatchApplicationStatus.CANCELLED.name().equals(status)) {
            status = failed > 0 ? BatchApplicationStatus.FAILED.name() : BatchApplicationStatus.COMPLETED.name();
            finishedAt = new Date();
        }
        update(Wrappers.<BatchApplicationTask>lambdaUpdate()
                .eq(BatchApplicationTask::getId, taskId)
                .set(BatchApplicationTask::getTotalCount, items.size())
                .set(BatchApplicationTask::getPendingCount, pending)
                .set(BatchApplicationTask::getSuccessCount, success)
                .set(BatchApplicationTask::getFailedCount, failed)
                .set(BatchApplicationTask::getSkippedCount, skipped)
                .set(BatchApplicationTask::getCurrentIndex, success + failed + skipped)
                .set(BatchApplicationTask::getStatus, status)
                .set(BatchApplicationTask::getFinishedAt, finishedAt)
                .set(BatchApplicationTask::getUpdatedAt, new Date())
                .setSql("version = version + 1"));
    }

    private Integer latestApplicationId(Integer userId, Integer jobId) {
        TbJobapply apply = jobapplyService.getOne(Wrappers.<TbJobapply>lambdaQuery()
                .eq(TbJobapply::getApplicantId, userId)
                .eq(TbJobapply::getJobId, jobId)
                .orderByDesc(TbJobapply::getApplyDate)
                .last("LIMIT 1"));
        return apply == null ? null : apply.getApplyId();
    }

    private BatchApplicationItem newItem(BatchApplicationTask task, Integer jobId, Date now) {
        BatchApplicationItem item = new BatchApplicationItem();
        item.setTaskId(task.getId());
        item.setUserId(task.getUserId());
        item.setJobId(jobId);
        item.setStatus(BatchApplicationItemStatus.PENDING.name());
        item.setRetryCount(0);
        item.setCreatedAt(now);
        item.setUpdatedAt(now);
        return item;
    }

    private String normalizeTaskName(String name) {
        String value = name == null || name.isBlank() ? "批量投递任务" : name.trim();
        return value.length() > 120 ? value.substring(0, 120) : value;
    }

    private BatchApplicationTaskVO toVO(BatchApplicationTask task) {
        BatchApplicationTaskVO vo = new BatchApplicationTaskVO();
        vo.setId(task.getId());
        vo.setTaskName(task.getTaskName());
        vo.setStatus(task.getStatus());
        vo.setTotalCount(task.getTotalCount());
        vo.setPendingCount(task.getPendingCount());
        vo.setSuccessCount(task.getSuccessCount());
        vo.setFailedCount(task.getFailedCount());
        vo.setSkippedCount(task.getSkippedCount());
        vo.setCurrentIndex(task.getCurrentIndex());
        vo.setFilterPlanId(task.getFilterPlanId());
        vo.setResumeId(task.getResumeId());
        vo.setCreatedAt(task.getCreatedAt());
        vo.setStartedAt(task.getStartedAt());
        vo.setFinishedAt(task.getFinishedAt());
        return vo;
    }

    private void requireApplicant(Integer applicantId) {
        if (applicantId == null) {
            throw new IllegalArgumentException("请先登录求职者账号");
        }
    }

    private record SkipReason(String message) {
    }
}
