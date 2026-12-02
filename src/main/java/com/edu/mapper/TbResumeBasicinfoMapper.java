package com.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.entity.TbResumeBasicinfo;
import org.apache.ibatis.annotations.Param;

public interface TbResumeBasicinfoMapper extends BaseMapper<TbResumeBasicinfo> {

    IPage<TbResumeBasicinfo> selectResumePage(Page<TbResumeBasicinfo> page,
                                              @Param("keyword") String keyword,
                                              @Param("educationLevel") String educationLevel,
                                              @Param("gender") String gender);
}
