package com.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.dto.admin.ApplyListDTO;
import com.edu.entity.TbJobapply;
import org.apache.ibatis.annotations.Param;

public interface TbJobapplyMapper extends BaseMapper<TbJobapply> {

    IPage<ApplyListDTO> selectApplyPage(Page<ApplyListDTO> page,
                                        @Param("keyword") String keyword,
                                        @Param("tenantCompanyId") Integer tenantCompanyId);
}
