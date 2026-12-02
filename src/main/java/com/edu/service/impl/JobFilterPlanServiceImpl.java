package com.edu.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.dto.JobFilterPlanCreateDTO;
import com.edu.dto.JobFilterPlanUpdateDTO;
import com.edu.entity.JobFilterPlan;
import com.edu.mapper.JobFilterPlanMapper;
import com.edu.service.JobFilterPlanService;
import com.edu.vo.JobFilterPlanVO;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobFilterPlanServiceImpl extends ServiceImpl<JobFilterPlanMapper, JobFilterPlan>
        implements JobFilterPlanService {
    private static final int NAME_MAX = 80;
    private static final int TEXT_MAX = 500;

    @Override
    public List<JobFilterPlanVO> listPlans(Integer applicantId) {
        requireApplicant(applicantId);
        return list(Wrappers.<JobFilterPlan>lambdaQuery()
                .eq(JobFilterPlan::getApplicantId, applicantId)
                .orderByDesc(JobFilterPlan::getDefaultPlan)
                .orderByDesc(JobFilterPlan::getUpdatedAt)
                .orderByDesc(JobFilterPlan::getId))
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    public JobFilterPlan getOwnedPlan(Integer applicantId, Long planId) {
        requireApplicant(applicantId);
        if (planId == null) {
            throw new IllegalArgumentException("筛选方案不存在");
        }
        JobFilterPlan plan = getOne(Wrappers.<JobFilterPlan>lambdaQuery()
                .eq(JobFilterPlan::getApplicantId, applicantId)
                .eq(JobFilterPlan::getId, planId)
                .last("LIMIT 1"));
        if (plan == null) {
            throw new IllegalArgumentException("筛选方案不存在或无权访问");
        }
        return plan;
    }

    @Override
    @Transactional
    public JobFilterPlan createPlan(Integer applicantId, JobFilterPlanCreateDTO dto) {
        requireApplicant(applicantId);
        JobFilterPlan plan = new JobFilterPlan();
        plan.setApplicantId(applicantId);
        apply(plan, dto);
        Date now = new Date();
        plan.setCreatedAt(now);
        plan.setUpdatedAt(now);
        plan.setVersion(0);
        if (Boolean.TRUE.equals(plan.getDefaultPlan())) {
            clearDefault(applicantId);
        }
        save(plan);
        return plan;
    }

    @Override
    @Transactional
    public JobFilterPlan updatePlan(Integer applicantId, JobFilterPlanUpdateDTO dto) {
        requireApplicant(applicantId);
        if (dto == null || dto.getId() == null) {
            throw new IllegalArgumentException("筛选方案不存在");
        }
        JobFilterPlan plan = getOwnedPlan(applicantId, dto.getId());
        apply(plan, dto);
        plan.setUpdatedAt(new Date());
        plan.setVersion(plan.getVersion() == null ? 1 : plan.getVersion() + 1);
        if (Boolean.TRUE.equals(plan.getDefaultPlan())) {
            clearDefault(applicantId, plan.getId());
        }
        updateById(plan);
        return plan;
    }

    @Override
    public void deletePlan(Integer applicantId, Long planId) {
        JobFilterPlan plan = getOwnedPlan(applicantId, planId);
        removeById(plan.getId());
    }

    @Override
    @Transactional
    public JobFilterPlan copyPlan(Integer applicantId, Long planId) {
        JobFilterPlan source = getOwnedPlan(applicantId, planId);
        JobFilterPlan copy = new JobFilterPlan();
        copy.setApplicantId(applicantId);
        copy.setPlanName(copyName(source.getPlanName()));
        copy.setTargetCity(source.getTargetCity());
        copy.setJobNameInclude(source.getJobNameInclude());
        copy.setJobNameExclude(source.getJobNameExclude());
        copy.setCompanyNameInclude(source.getCompanyNameInclude());
        copy.setCompanyNameExclude(source.getCompanyNameExclude());
        copy.setJobDescExclude(source.getJobDescExclude());
        copy.setSalaryMin(source.getSalaryMin());
        copy.setSalaryMax(source.getSalaryMax());
        copy.setCompanySizeMin(source.getCompanySizeMin());
        copy.setCompanySizeMax(source.getCompanySizeMax());
        copy.setEducationRequirement(source.getEducationRequirement());
        copy.setWorkExperience(source.getWorkExperience());
        copy.setIndustry(source.getIndustry());
        copy.setJobCategory(source.getJobCategory());
        copy.setExcludeOutsource(source.getExcludeOutsource());
        copy.setExcludeAgency(source.getExcludeAgency());
        copy.setActiveCompanyOnly(source.getActiveCompanyOnly());
        copy.setDefaultPlan(false);
        copy.setEnabled(true);
        copy.setCreatedAt(new Date());
        copy.setUpdatedAt(copy.getCreatedAt());
        copy.setVersion(0);
        save(copy);
        return copy;
    }

    @Override
    public void setEnabled(Integer applicantId, Long planId, boolean enabled) {
        JobFilterPlan plan = getOwnedPlan(applicantId, planId);
        plan.setEnabled(enabled);
        plan.setUpdatedAt(new Date());
        updateById(plan);
    }

    @Override
    @Transactional
    public void setDefaultPlan(Integer applicantId, Long planId) {
        JobFilterPlan plan = getOwnedPlan(applicantId, planId);
        clearDefault(applicantId, planId);
        plan.setDefaultPlan(true);
        plan.setUpdatedAt(new Date());
        updateById(plan);
    }

    private void apply(JobFilterPlan plan, JobFilterPlanCreateDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("筛选方案不能为空");
        }
        String name = trim(dto.getPlanName());
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("方案名称不能为空");
        }
        plan.setPlanName(limit(name, NAME_MAX));
        plan.setTargetCity(limit(trim(dto.getTargetCity()), 80));
        plan.setJobNameInclude(limit(trim(dto.getJobNameInclude()), TEXT_MAX));
        plan.setJobNameExclude(limit(trim(dto.getJobNameExclude()), TEXT_MAX));
        plan.setCompanyNameInclude(limit(trim(dto.getCompanyNameInclude()), TEXT_MAX));
        plan.setCompanyNameExclude(limit(trim(dto.getCompanyNameExclude()), TEXT_MAX));
        plan.setJobDescExclude(limit(trim(dto.getJobDescExclude()), TEXT_MAX));
        plan.setSalaryMin(nonNegative(dto.getSalaryMin(), "最低薪资"));
        plan.setSalaryMax(nonNegative(dto.getSalaryMax(), "最高薪资"));
        if (plan.getSalaryMin() != null && plan.getSalaryMax() != null
                && plan.getSalaryMin() > plan.getSalaryMax()) {
            throw new IllegalArgumentException("最低薪资不能大于最高薪资");
        }
        plan.setCompanySizeMin(nonNegative(dto.getCompanySizeMin(), "公司最小规模"));
        plan.setCompanySizeMax(nonNegative(dto.getCompanySizeMax(), "公司最大规模"));
        if (plan.getCompanySizeMin() != null && plan.getCompanySizeMax() != null
                && plan.getCompanySizeMin() > plan.getCompanySizeMax()) {
            throw new IllegalArgumentException("公司最小规模不能大于最大规模");
        }
        plan.setEducationRequirement(limit(trim(dto.getEducationRequirement()), 60));
        plan.setWorkExperience(limit(trim(dto.getWorkExperience()), 60));
        plan.setIndustry(limit(trim(dto.getIndustry()), 80));
        plan.setJobCategory(limit(trim(dto.getJobCategory()), 80));
        plan.setExcludeOutsource(Boolean.TRUE.equals(dto.getExcludeOutsource()));
        plan.setExcludeAgency(Boolean.TRUE.equals(dto.getExcludeAgency()));
        plan.setActiveCompanyOnly(Boolean.TRUE.equals(dto.getActiveCompanyOnly()));
        plan.setDefaultPlan(Boolean.TRUE.equals(dto.getDefaultPlan()));
        plan.setEnabled(dto.getEnabled() == null || Boolean.TRUE.equals(dto.getEnabled()));
    }

    private Integer nonNegative(Integer value, String label) {
        if (value == null) {
            return null;
        }
        if (value < 0) {
            throw new IllegalArgumentException(label + "不能小于 0");
        }
        return value;
    }

    private void clearDefault(Integer applicantId) {
        clearDefault(applicantId, null);
    }

    private void clearDefault(Integer applicantId, Long exceptId) {
        var update = Wrappers.<JobFilterPlan>lambdaUpdate()
                .eq(JobFilterPlan::getApplicantId, applicantId)
                .eq(JobFilterPlan::getDefaultPlan, true)
                .set(JobFilterPlan::getDefaultPlan, false)
                .set(JobFilterPlan::getUpdatedAt, new Date());
        if (exceptId != null) {
            update.ne(JobFilterPlan::getId, exceptId);
        }
        update(update);
    }

    private JobFilterPlanVO toVO(JobFilterPlan plan) {
        JobFilterPlanVO vo = new JobFilterPlanVO();
        vo.setId(plan.getId());
        vo.setPlanName(plan.getPlanName());
        vo.setTargetCity(plan.getTargetCity());
        vo.setIndustry(plan.getIndustry());
        vo.setJobCategory(plan.getJobCategory());
        vo.setDefaultPlan(plan.getDefaultPlan());
        vo.setEnabled(plan.getEnabled());
        vo.setCreatedAt(plan.getCreatedAt());
        vo.setUpdatedAt(plan.getUpdatedAt());
        return vo;
    }

    private void requireApplicant(Integer applicantId) {
        if (applicantId == null) {
            throw new IllegalArgumentException("请先登录求职者账号");
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String limit(String value, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        if (value.length() > max) {
            throw new IllegalArgumentException("输入内容过长，请控制在 " + max + " 个字符以内");
        }
        return value;
    }

    private String copyName(String sourceName) {
        String base = sourceName == null || sourceName.isBlank() ? "筛选方案" : sourceName.trim();
        String suffix = " 副本";
        int maxBaseLength = Math.max(1, NAME_MAX - suffix.length());
        if (base.length() > maxBaseLength) {
            base = base.substring(0, maxBaseLength);
        }
        return base + suffix;
    }
}
