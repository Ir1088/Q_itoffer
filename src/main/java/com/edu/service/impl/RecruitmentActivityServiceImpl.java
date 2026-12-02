package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.RecruitmentActivity;
import com.edu.mapper.RecruitmentActivityMapper;
import com.edu.service.RecruitmentActivityService;
import org.springframework.stereotype.Service;

@Service
public class RecruitmentActivityServiceImpl extends ServiceImpl<RecruitmentActivityMapper, RecruitmentActivity>
        implements RecruitmentActivityService {
}
