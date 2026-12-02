package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName(value = "tb_users")
@Data
public class TbUsers {

    @TableId(value = "USER_ID", type = IdType.AUTO)
    private Integer userId;
    @TableField("USER_LOGNAME")
    private String userLogname;
    @TableField("USER_PWD")
    private String userPwd;
    @TableField("USER_REALNAME")
    private String userRealname;
    @TableField("USER_EMAIL")
    private String userEmail;
    @TableField("USER_ROLE")
    private Integer userRole;
    @TableField("COMPANY_ID")
    private Integer companyId;
    @TableField("USER_STATE")
    private Integer userState;

    @Override
    public boolean equals(Object that) {
        if (this == that) return true;
        if (that == null) return false;
        if (getClass() != that.getClass()) return false;
        TbUsers other = (TbUsers) that;
        return (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
                && (this.getUserLogname() == null ? other.getUserLogname() == null : this.getUserLogname().equals(other.getUserLogname()))
                && (this.getUserPwd() == null ? other.getUserPwd() == null : this.getUserPwd().equals(other.getUserPwd()))
                && (this.getUserRealname() == null ? other.getUserRealname() == null : this.getUserRealname().equals(other.getUserRealname()))
                && (this.getUserEmail() == null ? other.getUserEmail() == null : this.getUserEmail().equals(other.getUserEmail()))
                && (this.getUserRole() == null ? other.getUserRole() == null : this.getUserRole().equals(other.getUserRole()))
                && (this.getCompanyId() == null ? other.getCompanyId() == null : this.getCompanyId().equals(other.getCompanyId()))
                && (this.getUserState() == null ? other.getUserState() == null : this.getUserState().equals(other.getUserState()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getUserLogname() == null) ? 0 : getUserLogname().hashCode());
        result = prime * result + ((getUserPwd() == null) ? 0 : getUserPwd().hashCode());
        result = prime * result + ((getUserRealname() == null) ? 0 : getUserRealname().hashCode());
        result = prime * result + ((getUserEmail() == null) ? 0 : getUserEmail().hashCode());
        result = prime * result + ((getUserRole() == null) ? 0 : getUserRole().hashCode());
        result = prime * result + ((getCompanyId() == null) ? 0 : getCompanyId().hashCode());
        result = prime * result + ((getUserState() == null) ? 0 : getUserState().hashCode());
        return result;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " [Hash = " + hashCode()
                + ", userId=" + userId
                + ", userLogname=" + userLogname
                + ", userPwd=***"
                + ", userRealname=" + userRealname
                + ", userEmail=" + userEmail
                + ", userRole=" + userRole
                + ", companyId=" + companyId
                + ", userState=" + userState + "]";
    }
}
