package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("tb_role")
@Data
public class TbRole {

    @TableId(value = "ROLE_ID", type = IdType.AUTO)
    private Integer roleId;
    @TableField("ROLE_NAME")
    private String roleName;
    @TableField("ROLE_STATE")
    private Integer roleState;

}