package com.edu.service;

import com.edu.vo.JobFilterResultVO;
import com.edu.vo.JobKeywordVO;
import java.util.List;
import java.util.Set;

public interface JobKeywordService {
    List<JobKeywordVO> analyze(List<JobFilterResultVO.JobSummary> jobs);

    Set<String> extractKeywords(String text);
}
