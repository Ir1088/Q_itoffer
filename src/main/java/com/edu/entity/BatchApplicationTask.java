package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("batch_application_task")
@Data
public class BatchApplicationTask {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("user_id")
    private Integer userId;
    @TableField("resume_id")
    private Integer resumeId;
    @TableField("filter_plan_id")
    private Long filterPlanId;
    @TableField("task_name")
    private String taskName;
    @TableField("status")
    private String status;
    @TableField("total_count")
    private Integer totalCount;
    @TableField("pending_count")
    private Integer pendingCount;
    @TableField("success_count")
    private Integer successCount;
    @TableField("failed_count")
    private Integer failedCount;
    @TableField("skipped_count")
    private Integer skippedCount;
    @TableField("current_index")
    private Integer currentIndex;
    @TableField("greeting_template_id")
    private Long greetingTemplateId;
    @TableField("created_at")
    private Date createdAt;
    @TableField("started_at")
    private Date startedAt;
    @TableField("paused_at")
    private Date pausedAt;
    @TableField("finished_at")
    private Date finishedAt;
    @TableField("updated_at")
    private Date updatedAt;
    @TableField("version")
    private Integer version;
}
