package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("company_candidate_saved_search")
@Data
public class CompanyCandidateSavedSearch {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("company_id")
    private Integer companyId;
    @TableField("user_id")
    private Integer userId;
    @TableField("name")
    private String name;
    @TableField("search_conditions")
    private String searchConditions;
    @TableField("created_at")
    private Date createdAt;
    @TableField("updated_at")
    private Date updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
