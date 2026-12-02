package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("company_job_invitation")
@Data
public class CompanyJobInvitation {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("company_id")
    private Integer companyId;
    @TableField("candidate_id")
    private Integer candidateId;
    @TableField("job_id")
    private Integer jobId;
    @TableField("sender_user_id")
    private Integer senderUserId;
    @TableField("title")
    private String title;
    @TableField("content")
    private String content;
    @TableField("status")
    private String status;
    @TableField("is_read")
    private Integer isRead;
    @TableField("created_at")
    private Date createdAt;
    @TableField("responded_at")
    private Date respondedAt;
}
