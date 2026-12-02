package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("batch_application_item")
@Data
public class BatchApplicationItem {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("task_id")
    private Long taskId;
    @TableField("user_id")
    private Integer userId;
    @TableField("job_id")
    private Integer jobId;
    @TableField("status")
    private String status;
    @TableField("failure_reason")
    private String failureReason;
    @TableField("retry_count")
    private Integer retryCount;
    @TableField("application_id")
    private Integer applicationId;
    @TableField("created_at")
    private Date createdAt;
    @TableField("processed_at")
    private Date processedAt;
    @TableField("updated_at")
    private Date updatedAt;
}
