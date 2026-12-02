package com.edu.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.dto.admin.JobListDTO;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.TbJob;
import com.edu.service.TbJobService;
import com.edu.mapper.TbJobMapper;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;

/**
* @author Aline
* @description 针对表【tb_job】的数据库操作Service实现
* @createDate 2026-07-23 11:10:15
*/
@Service
public class TbJobServiceImpl extends ServiceImpl<TbJobMapper, TbJob>
    implements TbJobService{

    @Override
    public IPage<JobListDTO> selectJobPage(Page<JobListDTO> page, Integer companyId, String keyword) {
        return selectJobPage(page, companyId, keyword, null);
    }

    @Override
    public IPage<JobListDTO> selectJobPage(Page<JobListDTO> page, Integer companyId, String keyword, Integer tenantCompanyId) {
        return baseMapper.selectJobPage(page, companyId, keyword, tenantCompanyId);
    }

    @Override
    public JobListDTO selectJobById(Integer jobId) {
        return selectJobById(jobId, null);
    }

    @Override
    public JobListDTO selectJobById(Integer jobId, Integer tenantCompanyId) {
        return baseMapper.selectJobById(jobId, tenantCompanyId);
    }

    @Override
    public List<TbJob> findOpenJobs() {
        return list(Wrappers.<TbJob>lambdaQuery()
                .eq(TbJob::getJobState, 0)
                .orderByDesc(TbJob::getJobId));
    }
}
