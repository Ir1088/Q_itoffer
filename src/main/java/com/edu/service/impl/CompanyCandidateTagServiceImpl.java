package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.CompanyCandidateTag;
import com.edu.mapper.CompanyCandidateTagMapper;
import com.edu.service.CompanyCandidateTagService;
import org.springframework.stereotype.Service;

@Service
public class CompanyCandidateTagServiceImpl extends ServiceImpl<CompanyCandidateTagMapper, CompanyCandidateTag>
        implements CompanyCandidateTagService {
}
