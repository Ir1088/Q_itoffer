package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("company_candidate_tag")
@Data
public class CompanyCandidateTag {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("company_id")
    private Integer companyId;
    @TableField("name")
    private String name;
    @TableField("color")
    private String color;
    @TableField("created_by")
    private Integer createdBy;
    @TableField("created_at")
    private Date createdAt;
    @TableField("updated_at")
    private Date updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
