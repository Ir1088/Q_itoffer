package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.CompanyCandidateSavedSearch;
import com.edu.mapper.CompanyCandidateSavedSearchMapper;
import com.edu.service.CompanyCandidateSavedSearchService;
import org.springframework.stereotype.Service;

@Service
public class CompanyCandidateSavedSearchServiceImpl extends ServiceImpl<CompanyCandidateSavedSearchMapper, CompanyCandidateSavedSearch>
        implements CompanyCandidateSavedSearchService {
}
