package com.edu.service;

import com.edu.entity.TbApplicant;
import com.baomidou.mybatisplus.spring.service.IService;

/**
* @author Aline
* @description 针对表【tb_applicant】的数据库操作Service
* @createDate 2026-07-23 11:10:15
*/
public interface TbApplicantService extends IService<TbApplicant> {
    TbApplicant register(String email, String password);
    TbApplicant login(String email, String password);
}
