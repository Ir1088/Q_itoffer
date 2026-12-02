package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.TbResumeBasicinfo;
import com.edu.service.TbResumeBasicinfoService;
import com.edu.mapper.TbResumeBasicinfoMapper;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;

/**
* @author Aline
* @description 针对表【tb_resume_basicinfo】的数据库操作Service实现
* @createDate 2026-07-23 11:10:16
*/
@Service
public class TbResumeBasicinfoServiceImpl extends ServiceImpl<TbResumeBasicinfoMapper, TbResumeBasicinfo>
    implements TbResumeBasicinfoService{
    @Override
    public TbResumeBasicinfo findByApplicantId(Integer applicantId) {
        return getOne(Wrappers.<TbResumeBasicinfo>lambdaQuery()
                .eq(TbResumeBasicinfo::getApplicantId, applicantId).last("LIMIT 1"));
    }

    @Override
    public void saveApplicantResume(TbResumeBasicinfo resume) {
        TbResumeBasicinfo old = findByApplicantId(resume.getApplicantId());
        if (old == null) save(resume);
        else {
            resume.setBasicinfoId(old.getBasicinfoId());
            updateById(resume);
        }
    }
}




