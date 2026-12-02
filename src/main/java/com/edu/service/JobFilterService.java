package com.edu.service;

import com.edu.dto.JobFilterExecuteDTO;
import com.edu.vo.JobFilterResultVO;

public interface JobFilterService {
    JobFilterResultVO execute(Integer applicantId, JobFilterExecuteDTO dto);

    JobFilterResultVO executeForAnalysis(Integer applicantId, JobFilterExecuteDTO dto);
}
