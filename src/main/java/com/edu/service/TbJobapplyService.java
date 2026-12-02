package com.edu.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.entity.TbJobapply;
import com.baomidou.mybatisplus.spring.service.IService;
import java.util.List;

/**
* @author Aline
* @description 针对表【tb_jobapply】的数据库操作Service
* @createDate 2026-07-23 11:10:16
*/
public interface TbJobapplyService extends IService<TbJobapply> {
    void submitApplication(Integer applicantId, Integer jobId);
    void submitApplication(Integer applicantId, Integer jobId, String applyGreeting);
    List<TbJobapply> findByApplicantId(Integer applicantId);
    boolean withdrawApplication(Integer applicantId, Integer applyId);

    long count(LambdaQueryWrapper<TbJobapply> eq);
}
