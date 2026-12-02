package com.edu.mapper;

import com.edu.entity.TbCompany;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
* @author Aline
* @description 针对表【tb_company】的数据库操作Mapper
* @createDate 2026-07-23 11:10:15
* @Entity com.edu.entity.TbCompany
*/
public interface TbCompanyMapper extends BaseMapper<TbCompany> {

    @Update("UPDATE tb_company SET company_viewnum = " +
            "CAST(COALESCE(NULLIF(company_viewnum, ''), '0') AS UNSIGNED) + 1 " +
            "WHERE company_id = #{companyId}")
    int incrementViewCount(@Param("companyId") Integer companyId);

}




