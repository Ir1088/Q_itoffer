package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.CompanyTalentPool;
import com.edu.mapper.CompanyTalentPoolMapper;
import com.edu.service.CompanyTalentPoolService;
import org.springframework.stereotype.Service;

@Service
public class CompanyTalentPoolServiceImpl extends ServiceImpl<CompanyTalentPoolMapper, CompanyTalentPool>
        implements CompanyTalentPoolService {
}
