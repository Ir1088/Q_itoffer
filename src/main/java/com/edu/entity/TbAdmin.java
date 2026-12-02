package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("tb_admin")
@Data
public class TbAdmin {

    @TableId(value = "ADMIN_ID", type = IdType.AUTO)
    private Integer adminId;
    @TableField("ADMIN_NAME")
    private String adminName;
    @TableField("ADMIN_STATUS")
    private Integer adminStatus;
    @TableField("ADMIN_PWD")
    private String adminPwd;
    @TableField("USER_ID")
    private Integer userId;

}