package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@TableName(value ="tb_resume_project_experience")
@Data
public class TbResumeProjectExperience {

    @TableId(value = "PROJECT_ID",type = IdType.AUTO)
    private Integer projectId;
    @TableField("BASICINFO_ID")
    private Integer basicinfoId;
    @TableField("PROJECT_NAME")
    private String projectName;
    @TableField("PROJECT_PERIOD")
    private String projectPeriod;
    @TableField("JOB_TITLE")
    private String jobTitle;
    @TableField("JOB_DESC")
    private String jobDesc;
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
        TbResumeProjectExperience other = (TbResumeProjectExperience) that;
        return (this.getProjectId() == null ? other.getProjectId() == null : this.getProjectId().equals(other.getProjectId()))
                && (this.getBasicinfoId() == null ? other.getBasicinfoId() == null : this.getBasicinfoId().equals(other.getBasicinfoId()))
                && (this.getProjectName() == null ? other.getProjectName() == null : this.getProjectName().equals(other.getProjectName()))
                && (this.getProjectPeriod() == null ? other.getProjectPeriod() == null : this.getProjectPeriod().equals(other.getProjectPeriod()))
                && (this.getJobTitle() == null ? other.getJobTitle() == null : this.getJobTitle().equals(other.getJobTitle()))
                && (this.getJobDesc() == null ? other.getJobDesc() == null : this.getJobDesc().equals(other.getJobDesc()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getProjectId() == null) ? 0 : getProjectId().hashCode());
        result = prime * result + ((getBasicinfoId() == null) ? 0 : getBasicinfoId().hashCode());
        result = prime * result + ((getProjectName() == null) ? 0 : getProjectName().hashCode());
        result = prime * result + ((getProjectPeriod() == null) ? 0 : getProjectPeriod().hashCode());
        result = prime * result + ((getJobTitle() == null) ? 0 : getJobTitle().hashCode());
        result = prime * result + ((getJobDesc() == null) ? 0 : getJobDesc().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", projectId=").append(projectId);
        sb.append(", basicinfoId=").append(basicinfoId);
        sb.append(", projectName=").append(projectName);
        sb.append(", projectPeriod=").append(projectPeriod);
        sb.append(", jobTitle=").append(jobTitle);
        sb.append(", jobDesc=").append(jobDesc);
        sb.append("]");
        return sb.toString();
    }
}