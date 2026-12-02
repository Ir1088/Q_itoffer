package com.edu.common.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.entity.TbUsers;
import com.edu.service.TbUsersService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TbUsersService tbUsersService;
    private final BCryptPasswordEncoder passwordEncoder;

    public DataInitializer(TbUsersService tbUsersService, BCryptPasswordEncoder passwordEncoder) {
        this.tbUsersService = tbUsersService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        LambdaQueryWrapper<TbUsers> qw = new LambdaQueryWrapper<>();
        qw.eq(TbUsers::getUserLogname, "admin");
        TbUsers admin = tbUsersService.getOne(qw);
        if (admin == null) {
            admin = new TbUsers();
            admin.setUserLogname("admin");
            admin.setUserPwd(passwordEncoder.encode("123456"));
            admin.setUserRealname("系统管理员");
            admin.setUserEmail("admin@itoffer.com");
            admin.setUserRole(0);
            admin.setUserState(0);
            tbUsersService.save(admin);
            System.out.println("[DataInitializer] 默认管理员已创建: admin / 123456");
        } else {
            boolean needUpdate = false;
            if (admin.getUserPwd() == null || !admin.getUserPwd().startsWith("$2a$")) {
                admin.setUserPwd(passwordEncoder.encode("123456"));
                needUpdate = true;
            }
            if (admin.getUserState() != null && admin.getUserState() != 0) {
                admin.setUserState(0);
                needUpdate = true;
            }
            if (needUpdate) {
                tbUsersService.updateById(admin);
                System.out.println("[DataInitializer] 管理员密码已升级为BCrypt加密，账号状态已恢复。admin / 123456");
            }
        }
    }
}
