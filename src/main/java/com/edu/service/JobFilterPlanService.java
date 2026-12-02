package com.edu.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.edu.dto.JobFilterPlanCreateDTO;
import com.edu.dto.JobFilterPlanUpdateDTO;
import com.edu.entity.JobFilterPlan;
import com.edu.vo.JobFilterPlanVO;
import java.util.List;

public interface JobFilterPlanService extends IService<JobFilterPlan> {
    List<JobFilterPlanVO> listPlans(Integer applicantId);
    JobFilterPlan getOwnedPlan(Integer applicantId, Long planId);
    JobFilterPlan createPlan(Integer applicantId, JobFilterPlanCreateDTO dto);
    JobFilterPlan updatePlan(Integer applicantId, JobFilterPlanUpdateDTO dto);
    void deletePlan(Integer applicantId, Long planId);
    JobFilterPlan copyPlan(Integer applicantId, Long planId);
    void setEnabled(Integer applicantId, Long planId, boolean enabled);
    void setDefaultPlan(Integer applicantId, Long planId);
}
