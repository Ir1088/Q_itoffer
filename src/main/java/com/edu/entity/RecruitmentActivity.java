package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("recruitment_activity")
@Data
public class RecruitmentActivity {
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
    @TableField("actor_user_id")
    private Integer actorUserId;
    @TableField("activity_type")
    private String activityType;
    @TableField("from_stage")
    private String fromStage;
    @TableField("to_stage")
    private String toStage;
    @TableField("content")
    private String content;
    @TableField("created_at")
    private Date createdAt;
}
