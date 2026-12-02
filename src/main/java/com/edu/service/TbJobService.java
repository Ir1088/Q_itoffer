package com.edu.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.dto.admin.JobListDTO;
import com.edu.entity.TbJob;
import com.baomidou.mybatisplus.spring.service.IService;
import java.util.List;

/**
* @author Aline
* @description 针对表【tb_job】的数据库操作Service
* @createDate 2026-07-23 11:10:15
*/
public interface TbJobService extends IService<TbJob> {

    /**
     * 分页查询职位列表（含企业名称和申请数）
     */
    IPage<JobListDTO> selectJobPage(Page<JobListDTO> page, Integer companyId, String keyword);

    IPage<JobListDTO> selectJobPage(Page<JobListDTO> page, Integer companyId, String keyword, Integer tenantCompanyId);

    /**
     * 根据ID查询单个职位（含企业名称和申请数）
     */
    JobListDTO selectJobById(Integer jobId);

    JobListDTO selectJobById(Integer jobId, Integer tenantCompanyId);

    List<TbJob> findOpenJobs();
}
