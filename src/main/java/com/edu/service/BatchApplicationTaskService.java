package com.edu.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.edu.dto.BatchApplicationCreateDTO;
import com.edu.entity.BatchApplicationItem;
import com.edu.entity.BatchApplicationTask;
import com.edu.vo.BatchApplicationTaskVO;
import com.edu.vo.JobFilterResultVO;
import java.util.List;

public interface BatchApplicationTaskService extends IService<BatchApplicationTask> {
    int DEFAULT_MAX_TASK_ITEMS = 20;
    int DEFAULT_CHUNK_SIZE = 5;

    JobFilterResultVO preview(Integer applicantId, Long filterPlanId);

    BatchApplicationTask createTask(Integer applicantId, BatchApplicationCreateDTO dto);

    BatchApplicationTask processNextChunk(Integer applicantId, Long taskId);

    void pause(Integer applicantId, Long taskId);

    void resume(Integer applicantId, Long taskId);

    void cancel(Integer applicantId, Long taskId);

    BatchApplicationTask getOwnedTask(Integer applicantId, Long taskId);

    List<BatchApplicationTaskVO> listTasks(Integer applicantId);

    List<BatchApplicationItem> listItems(Integer applicantId, Long taskId);
}
