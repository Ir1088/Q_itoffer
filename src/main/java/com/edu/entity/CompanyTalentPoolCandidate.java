package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("company_talent_pool_candidate")
@Data
public class CompanyTalentPoolCandidate {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("pool_id")
    private Long poolId;
    @TableField("candidate_id")
    private Integer candidateId;
    @TableField("application_id")
    private Integer applicationId;
    @TableField("company_id")
    private Integer companyId;
    @TableField("added_by")
    private Integer addedBy;
    @TableField("remark")
    private String remark;
    @TableField("created_at")
    private Date createdAt;
    @TableField("updated_at")
    private Date updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
