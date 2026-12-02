package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.TbCompany;
import com.edu.service.TbCompanyService;
import com.edu.mapper.TbCompanyMapper;
import org.springframework.stereotype.Service;

/**
* @author Aline
* @description 针对表【tb_company】的数据库操作Service实现
* @createDate 2026-07-23 11:10:15
*/
@Service
public class TbCompanyServiceImpl extends ServiceImpl<TbCompanyMapper, TbCompany>
    implements TbCompanyService{

    @Override
    public void incrementViewCount(Integer companyId) {
        baseMapper.incrementViewCount(companyId);
    }

}




