package com.edu.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.BatchApplicationItem;
import com.edu.mapper.BatchApplicationItemMapper;
import com.edu.service.BatchApplicationItemService;
import org.springframework.stereotype.Service;

@Service
public class BatchApplicationItemServiceImpl
        extends ServiceImpl<BatchApplicationItemMapper, BatchApplicationItem>
        implements BatchApplicationItemService {
}
