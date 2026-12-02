package com.edu.service;

import com.edu.entity.TbUsers;
import com.baomidou.mybatisplus.spring.service.IService;

/**
* @author Aline
* @description 针对表【tb_users】的数据库操作Service
* @createDate 2026-07-23 11:10:16
*/
public interface TbUsersService extends IService<TbUsers> {
    TbUsers login(String loginName, String password);
}
