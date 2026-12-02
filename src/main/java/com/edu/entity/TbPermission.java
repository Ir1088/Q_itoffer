package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("tb_permission")
@Data
public class TbPermission {

    @TableId(value = "PERMISSION_ID", type = IdType.AUTO)
    private Integer permissionId;
    @TableField("PERMISSION_NAME")
    private String permissionName;
    @TableField("PERMISSION_URL")
    private String permissionUrl;
    @TableField("REQUEST_MATHOD")
    private String requestMathod;
    @TableField("PERMISSION_TYPE")
    private Integer permissionType;
    @TableField("PERMISSION_STATE")
    private Integer permissionState;

}