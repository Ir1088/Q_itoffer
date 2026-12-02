package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.TbApplicant;
import com.edu.common.EmailDomainPolicy;
import com.edu.service.TbApplicantService;
import com.edu.mapper.TbApplicantMapper;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Date;

/**
* @author Aline
* @description 针对表【tb_applicant】的数据库操作Service实现
* @createDate 2026-07-23 11:10:15
*/
@Service
public class TbApplicantServiceImpl extends ServiceImpl<TbApplicantMapper, TbApplicant>
    implements TbApplicantService{
    @Override
    public TbApplicant register(String email, String password) {
        email = EmailDomainPolicy.normalize(email);
        if (!EmailDomainPolicy.isSupported(email)) {
            throw new IllegalArgumentException("暂仅支持 QQ、Gmail、163、126、Outlook、Hotmail、Foxmail、新浪和 Yeah 邮箱");
        }
        long count = baseMapper.selectCount(Wrappers.<TbApplicant>lambdaQuery().eq(TbApplicant::getApplicantEmail, email));
        if (count > 0) throw new IllegalArgumentException("该邮箱已经注册");
        TbApplicant applicant = new TbApplicant();
        applicant.setApplicantEmail(email);
        applicant.setApplicantPwd(password);
        applicant.setApplicantRegistdate(new Date());
        save(applicant);
        return applicant;
    }

    @Override
    public TbApplicant login(String email, String password) {
        email = EmailDomainPolicy.normalize(email);
        password = password == null ? "" : password.trim();
        return getOne(Wrappers.<TbApplicant>lambdaQuery()
                .eq(TbApplicant::getApplicantEmail, email)
                .eq(TbApplicant::getApplicantPwd, password)
                .last("LIMIT 1"));
    }
}




