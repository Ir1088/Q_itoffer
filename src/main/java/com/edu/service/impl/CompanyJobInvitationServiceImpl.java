package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.CompanyJobInvitation;
import com.edu.mapper.CompanyJobInvitationMapper;
import com.edu.service.CompanyJobInvitationService;
import org.springframework.stereotype.Service;

@Service
public class CompanyJobInvitationServiceImpl extends ServiceImpl<CompanyJobInvitationMapper, CompanyJobInvitation>
        implements CompanyJobInvitationService {
}
