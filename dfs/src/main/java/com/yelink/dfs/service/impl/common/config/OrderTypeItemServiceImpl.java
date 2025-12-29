package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.common.config.OrderTypeItemMapper;
import com.yelink.dfs.service.common.config.OrderTypeItemService;
import com.yelink.dfscommon.entity.dfs.OrderTypeItemEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author zhenghengqiu
 * @since 2023-04-19 10:48:30
 */
@Slf4j
@Service
public class OrderTypeItemServiceImpl extends ServiceImpl<OrderTypeItemMapper, OrderTypeItemEntity> implements OrderTypeItemService {

}

