package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("tb_company")
@Data
public class TbCompany {

    @TableId(value = "COMPANY_ID", type = IdType.AUTO)
    private Integer companyId;
    @TableField("COMPANY_NAME")
    private String companyName;
    @TableField("COMPANY_AREA")
    private String companyArea;
    @TableField("COMPANY_SIZE")
    private String companySize;
    @TableField("COMPANY_TYPE")
    private String companyType;
    @TableField("COMPANY_BRIEF")
    private String companyBrief;
    @TableField("COMPANY_STATE")
    private Integer companyState;
    @TableField("COMPANY_SORT")
    private Integer companySort;
    @TableField("COMPANY_VIEWNUM")
    private String companyViewnum;
    @TableField("COMPANY_PIC")
    private String companyPic;
    @TableField("CREATE_USER_ID")
    private Integer createUserId;
    @TableField("AUDIT_STATE")
    private Integer auditState;
    @TableField("AUDIT_REASON")
    private String auditReason;
    @TableField("CREATE_TIME")
    private Date createTime;
    @TableField("UPDATE_TIME")
    private Date updateTime;
    @TableField("COMPANY_INDUSTRY")
    private String companyIndustry;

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
        TbCompany other = (TbCompany) that;
        return (this.getCompanyId() == null ? other.getCompanyId() == null : this.getCompanyId().equals(other.getCompanyId()))
            && (this.getCompanyName() == null ? other.getCompanyName() == null : this.getCompanyName().equals(other.getCompanyName()))
            && (this.getCompanyArea() == null ? other.getCompanyArea() == null : this.getCompanyArea().equals(other.getCompanyArea()))
            && (this.getCompanySize() == null ? other.getCompanySize() == null : this.getCompanySize().equals(other.getCompanySize()))
            && (this.getCompanyType() == null ? other.getCompanyType() == null : this.getCompanyType().equals(other.getCompanyType()))
            && (this.getCompanyIndustry() == null ? other.getCompanyIndustry() == null : this.getCompanyIndustry().equals(other.getCompanyIndustry()))
            && (this.getCompanyBrief() == null ? other.getCompanyBrief() == null : this.getCompanyBrief().equals(other.getCompanyBrief()))
            && (this.getCompanyState() == null ? other.getCompanyState() == null : this.getCompanyState().equals(other.getCompanyState()))
            && (this.getCompanySort() == null ? other.getCompanySort() == null : this.getCompanySort().equals(other.getCompanySort()))
            && (this.getCompanyViewnum() == null ? other.getCompanyViewnum() == null : this.getCompanyViewnum().equals(other.getCompanyViewnum()))
            && (this.getCompanyPic() == null ? other.getCompanyPic() == null : this.getCompanyPic().equals(other.getCompanyPic()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getCompanyId() == null) ? 0 : getCompanyId().hashCode());
        result = prime * result + ((getCompanyName() == null) ? 0 : getCompanyName().hashCode());
        result = prime * result + ((getCompanyArea() == null) ? 0 : getCompanyArea().hashCode());
        result = prime * result + ((getCompanySize() == null) ? 0 : getCompanySize().hashCode());
        result = prime * result + ((getCompanyType() == null) ? 0 : getCompanyType().hashCode());
        result = prime * result + ((getCompanyIndustry() == null) ? 0 : getCompanyIndustry().hashCode());
        result = prime * result + ((getCompanyBrief() == null) ? 0 : getCompanyBrief().hashCode());
        result = prime * result + ((getCompanyState() == null) ? 0 : getCompanyState().hashCode());
        result = prime * result + ((getCompanySort() == null) ? 0 : getCompanySort().hashCode());
        result = prime * result + ((getCompanyViewnum() == null) ? 0 : getCompanyViewnum().hashCode());
        result = prime * result + ((getCompanyPic() == null) ? 0 : getCompanyPic().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", companyId=").append(companyId);
        sb.append(", companyName=").append(companyName);
        sb.append(", companyArea=").append(companyArea);
        sb.append(", companySize=").append(companySize);
        sb.append(", companyType=").append(companyType);
        sb.append(", companyIndustry=").append(companyIndustry);
        sb.append(", companyBrief=").append(companyBrief);
        sb.append(", companyState=").append(companyState);
        sb.append(", companySort=").append(companySort);
        sb.append(", companyViewnum=").append(companyViewnum);
        sb.append(", companyPic=").append(companyPic);
        sb.append("]");
        return sb.toString();
    }
}