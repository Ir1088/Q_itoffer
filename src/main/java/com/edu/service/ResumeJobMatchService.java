package com.edu.service;

import com.edu.vo.JobFilterResultVO;
import com.edu.vo.JobKeywordVO;
import com.edu.vo.ResumeMatchResultVO;
import java.util.List;

public interface ResumeJobMatchService {
    ResumeMatchResultVO match(Integer applicantId,
                              List<JobFilterResultVO.JobSummary> jobs,
                              List<JobKeywordVO> keywords);
}
