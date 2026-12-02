package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("recruitment_interview")
@Data
public class RecruitmentInterview {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("apply_id")
    private Integer applyId;
    @TableField("job_id")
    private Integer jobId;
    @TableField("applicant_id")
    private Integer applicantId;
    @TableField("company_id")
    private Integer companyId;
    @TableField("interview_title")
    private String interviewTitle;
    @TableField("interview_type")
    private String interviewType;
    @TableField("start_at")
    private Date startAt;
    @TableField("end_at")
    private Date endAt;
    @TableField("location")
    private String location;
    @TableField("interviewer")
    private String interviewer;
    @TableField("status")
    private String status;
    @TableField("feedback")
    private String feedback;
    @TableField("score")
    private Integer score;
    @TableField("created_by")
    private Integer createdBy;
    @TableField("created_at")
    private Date createdAt;
    @TableField("updated_at")
    private Date updatedAt;
    @TableField("cancelled_at")
    private Date cancelledAt;
}
