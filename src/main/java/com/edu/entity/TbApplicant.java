package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("tb_applicant")
@Data
public class TbApplicant {

    @TableId(value = "APPLICANT_ID", type = IdType.AUTO)
    private Integer applicantId;
    @TableField("APPLICANT_EMAIL")
    private String applicantEmail;
    @TableField("APPLICANT_PWD")
    private String applicantPwd;
    @TableField("APPLICANT_REGISTDATE")
    private Date applicantRegistdate;
    @TableField(exist = false)
    private Integer userId;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        TbApplicant other = (TbApplicant) that;
        return (this.getApplicantId() == null ? other.getApplicantId() == null : this.getApplicantId().equals(other.getApplicantId()))
                && (this.getApplicantEmail() == null ? other.getApplicantEmail() == null : this.getApplicantEmail().equals(other.getApplicantEmail()))
                && (this.getApplicantPwd() == null ? other.getApplicantPwd() == null : this.getApplicantPwd().equals(other.getApplicantPwd()))
                && (this.getApplicantRegistdate() == null ? other.getApplicantRegistdate() == null : this.getApplicantRegistdate().equals(other.getApplicantRegistdate()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getApplicantId() == null) ? 0 : getApplicantId().hashCode());
        result = prime * result + ((getApplicantEmail() == null) ? 0 : getApplicantEmail().hashCode());
        result = prime * result + ((getApplicantPwd() == null) ? 0 : getApplicantPwd().hashCode());
        result = prime * result + ((getApplicantRegistdate() == null) ? 0 : getApplicantRegistdate().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", applicantId=").append(applicantId);
        sb.append(", applicantEmail=").append(applicantEmail);
        sb.append(", applicantPwd=").append(applicantPwd);
        sb.append(", applicantRegistdate=").append(applicantRegistdate);
        sb.append("]");
        return sb.toString();
    }

}
