package com.edu.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.dto.admin.JobListDTO;
import com.edu.entity.TbJob;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author Aline
* @description 针对表【tb_job】的数据库操作Mapper
* @createDate 2026-07-23 11:10:15
* @Entity com.edu.entity.TbJob
*/
public interface TbJobMapper extends BaseMapper<TbJob> {

    /**
     * 分页查询职位列表，关联企业名称和申请数统计
     */
    IPage<JobListDTO> selectJobPage(Page<JobListDTO> page,
                                     @Param("companyId") Integer companyId,
                                     @Param("keyword") String keyword,
                                     @Param("tenantCompanyId") Integer tenantCompanyId);

    /**
     * 根据ID查询单个职位（含企业名称和申请数）
     */
    JobListDTO selectJobById(@Param("jobId") Integer jobId,
                             @Param("tenantCompanyId") Integer tenantCompanyId);
}




