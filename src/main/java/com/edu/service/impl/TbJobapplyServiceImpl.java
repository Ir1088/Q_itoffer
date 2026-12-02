package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.TbJobapply;
import com.edu.enums.RecruitmentStage;
import com.edu.service.TbJobapplyService;
import com.edu.mapper.TbJobapplyMapper;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Date;
import java.util.List;

/**
* @author Aline
* @description 针对表【tb_jobapply】的数据库操作Service实现
* @createDate 2026-07-23 11:10:16
*/
@Service
public class TbJobapplyServiceImpl extends ServiceImpl<TbJobapplyMapper, TbJobapply>
    implements TbJobapplyService{
    @Override
    @Transactional
    public void submitApplication(Integer applicantId, Integer jobId) {
        submitApplication(applicantId, jobId, null);
    }

    @Override
    @Transactional
    public void submitApplication(Integer applicantId, Integer jobId, String applyGreeting) {
        long count = baseMapper.selectCount(Wrappers.<TbJobapply>lambdaQuery()
                .eq(TbJobapply::getApplicantId, applicantId).eq(TbJobapply::getJobId, jobId));
        if (count > 0) throw new IllegalStateException("该职位已经申请过");
        TbJobapply apply = new TbJobapply();
        apply.setApplicantId(applicantId);
        apply.setJobId(jobId);
        apply.setApplyDate(new Date());
        apply.setApplyState(0);
        apply.setApplyGreeting(normalizeGreeting(applyGreeting));
        apply.setRecruitmentStage(RecruitmentStage.APPLIED.getCode());
        apply.setStageUpdatedAt(apply.getApplyDate());
        apply.setPipelineVersion(0);
        try {
            save(apply);
        } catch (DuplicateKeyException ex) {
            throw new IllegalStateException("该职位已经申请过", ex);
        }
    }

    @Override
    public List<TbJobapply> findByApplicantId(Integer applicantId) {
        return list(Wrappers.<TbJobapply>lambdaQuery()
                .eq(TbJobapply::getApplicantId, applicantId)
                .orderByDesc(TbJobapply::getApplyDate));
    }

    @Override
    public boolean withdrawApplication(Integer applicantId, Integer applyId) {
        Date earliestAllowed = new Date(System.currentTimeMillis() - 10 * 60 * 1000L);
        return remove(Wrappers.<TbJobapply>lambdaQuery()
                .eq(TbJobapply::getApplyId, applyId)
                .eq(TbJobapply::getApplicantId, applicantId)
                .eq(TbJobapply::getApplyState, 0)
                .ge(TbJobapply::getApplyDate, earliestAllowed));
    }

    @Override
    public long count(LambdaQueryWrapper<TbJobapply> eq) {
        return baseMapper.selectCount(eq);
    }

    private String normalizeGreeting(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() > 1000 ? trimmed.substring(0, 1000) : trimmed;
    }
}




