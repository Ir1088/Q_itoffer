package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("sys_role")
@Data
public class SysRole {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    @TableField("role_code")
    private String roleCode;
    @TableField("role_name")
    private String roleName;
    @TableField("description")
    private String description;
    @TableField("sort_order")
    private Integer sortOrder;
    @TableField("create_time")
    private Date createTime;
}
