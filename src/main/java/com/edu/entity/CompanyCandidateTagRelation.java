package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("company_candidate_tag_relation")
@Data
public class CompanyCandidateTagRelation {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("company_id")
    private Integer companyId;
    @TableField("candidate_id")
    private Integer candidateId;
    @TableField("tag_id")
    private Long tagId;
    @TableField("application_id")
    private Integer applicationId;
    @TableField("created_by")
    private Integer createdBy;
    @TableField("created_at")
    private Date createdAt;
    @TableField("deleted")
    private Integer deleted;
}
