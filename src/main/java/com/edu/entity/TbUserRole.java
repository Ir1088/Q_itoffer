package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("tb_user_role")
@Data
public class TbUserRole {

    @TableId(value = "UER_ROLE_ID", type = IdType.AUTO)
    private Integer uerRoleId;
    @TableField("USER_ID")
    private Integer userId;
    @TableField("ROLE_ID")
    private Integer roleId;

}