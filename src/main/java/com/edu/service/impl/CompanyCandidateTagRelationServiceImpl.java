package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.CompanyCandidateTagRelation;
import com.edu.mapper.CompanyCandidateTagRelationMapper;
import com.edu.service.CompanyCandidateTagRelationService;
import org.springframework.stereotype.Service;

@Service
public class CompanyCandidateTagRelationServiceImpl extends ServiceImpl<CompanyCandidateTagRelationMapper, CompanyCandidateTagRelation>
        implements CompanyCandidateTagRelationService {
}
