package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.RecruitmentInterview;
import com.edu.mapper.RecruitmentInterviewMapper;
import com.edu.service.RecruitmentInterviewService;
import org.springframework.stereotype.Service;

@Service
public class RecruitmentInterviewServiceImpl extends ServiceImpl<RecruitmentInterviewMapper, RecruitmentInterview>
        implements RecruitmentInterviewService {
}
