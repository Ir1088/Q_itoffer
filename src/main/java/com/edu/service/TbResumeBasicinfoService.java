package com.edu.service;

import com.edu.entity.TbResumeBasicinfo;
import com.baomidou.mybatisplus.spring.service.IService;

/**
* @author Aline
* @description 针对表【tb_resume_basicinfo】的数据库操作Service
* @createDate 2026-07-23 11:10:16
*/
public interface TbResumeBasicinfoService extends IService<TbResumeBasicinfo> {
    TbResumeBasicinfo findByApplicantId(Integer applicantId);
    void saveApplicantResume(TbResumeBasicinfo resume);
}
