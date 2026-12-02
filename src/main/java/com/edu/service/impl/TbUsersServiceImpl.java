package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.TbUsers;
import com.edu.service.TbUsersService;
import com.edu.mapper.TbUsersMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;

/**
* @author Aline
* @description 针对表【tb_users】的数据库操作Service实现
* @createDate 2026-07-23 11:10:16
*/
@Service
public class TbUsersServiceImpl extends ServiceImpl<TbUsersMapper, TbUsers>
    implements TbUsersService{
    private final BCryptPasswordEncoder passwordEncoder;

    public TbUsersServiceImpl(BCryptPasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public TbUsers login(String loginName, String password) {
        if (loginName == null || password == null) {
            return null;
        }
        TbUsers user = getOne(Wrappers.<TbUsers>lambdaQuery()
                .eq(TbUsers::getUserLogname, loginName.trim())
                .eq(TbUsers::getUserState, 0)
                .last("LIMIT 1"));
        if (user == null) return null;
        String storedPassword = user.getUserPwd();
        if (storedPassword == null) return null;
        if (storedPassword.startsWith("$2") && passwordEncoder.matches(password, storedPassword)) return user;
        return storedPassword.equals(password) ? user : null;
    }

}




