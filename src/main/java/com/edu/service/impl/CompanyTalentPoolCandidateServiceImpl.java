package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.CompanyTalentPoolCandidate;
import com.edu.mapper.CompanyTalentPoolCandidateMapper;
import com.edu.service.CompanyTalentPoolCandidateService;
import org.springframework.stereotype.Service;

@Service
public class CompanyTalentPoolCandidateServiceImpl extends ServiceImpl<CompanyTalentPoolCandidateMapper, CompanyTalentPoolCandidate>
        implements CompanyTalentPoolCandidateService {
}
