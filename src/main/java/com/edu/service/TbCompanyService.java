package com.edu.service;

import com.edu.entity.TbCompany;
import com.baomidou.mybatisplus.spring.service.IService;

/**
* @author Aline
* @description 针对表【tb_company】的数据库操作Service
* @createDate 2026-07-23 11:10:16
*/
public interface TbCompanyService extends IService<TbCompany> {
    void incrementViewCount(Integer companyId);
}
