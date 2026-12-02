package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("tb_role_permission")
@Data
public class TbRolePermission {

    @TableId(value = "ROLE_PERMISSION_ID", type = IdType.AUTO)
    private Integer rolePermissionId;
    @TableField("ROLE_ID")
    private Integer roleId;
    @TableField("PERMISSION_ID")
    private Integer permissionId;

}