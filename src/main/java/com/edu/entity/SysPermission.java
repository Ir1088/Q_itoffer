package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("sys_permission")
@Data
public class SysPermission {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    @TableField("perm_code")
    private String permCode;
    @TableField("perm_name")
    private String permName;
    @TableField("description")
    private String description;
}
