package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@TableName(value = "tb_resume_basicinfo")
@Data
public class TbResumeBasicinfo {

    @TableId(value = "BASICINFO_ID", type = IdType.AUTO)
    private Integer basicinfoId;
    @TableField("APPLICANT_ID")
    private Integer applicantId;
    @TableField("REALNAME")
    private String realname;
    @TableField("GENDER")
    private String gender;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @TableField("BIRTHDAY")
    private Date birthday;
    @TableField("CURRENT_LOC")
    private String currentLoc;
    @TableField("RESIDENT_LOC")
    private String residentLoc;
    @TableField("TELEPHONE")
    private String telephone;
    @TableField("EMAIL")
    private String email;
    @TableField("JOB_INTENSION")
    private String jobIntension;
    @TableField("CAREER_CATEGORY")
    private String careerCategory;
    @TableField("PERSONAL_ADVANTAGE")
    private String personalAdvantage;
    @TableField("JOB_EXPERIENCE")
    private String jobExperience;
    @TableField("HEAD_SHOT")
    private String headShot;
    @TableField("EDUCATION_SCHOOL")
    private String educationSchool;
    @TableField("EDUCATION_LEVEL")
    private String educationLevel;
    @TableField("EDUCATION_MAJOR")
    private String educationMajor;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @TableField("EDUCATION_START")
    private Date educationStart;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @TableField("EDUCATION_END")
    private Date educationEnd;
    @TableField("RESUME_ATTACHMENT")
    private String resumeAttachment;
    @TableField("ATTACHMENT_ORIGINAL_NAME")
    private String attachmentOriginalName;
    @TableField("PROJECT_EXPERIENCE")
    private String projectExperience;
    @TableField("QUALIFICATION_ATTACHMENT")
    private String qualificationAttachment;
    @TableField("QUALIFICATION_ORIGINAL_NAME")
    private String qualificationOriginalName;
    @TableField("TRAINING_ATTACHMENT")
    private String trainingAttachment;
    @TableField("TRAINING_ORIGINAL_NAME")
    private String trainingOriginalName;
    @TableField("SKILLS_ATTACHMENT")
    private String skillsAttachment;
    @TableField("SKILLS_ORIGINAL_NAME")
    private String skillsOriginalName;
}
