package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("tb_company_user")
@Data
public class TbCompanyUser {

    @TableId(value = "COMPANY_USER_ID", type = IdType.AUTO)
    private Integer companyUserId;
    @TableField("COMPANY_ID")
    private Integer companyId;
    @TableField("USER_ID")
    private Integer userId;
    @TableField("MEMBER_ROLE")
    private Integer memberRole;
    @TableField("MEMBER_STATE")
    private Integer memberState;
    @TableField("CREATE_TIME")
    private Date createTime;
    @TableField("UPDATE_TIME")
    private Date updateTime;

}