package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.WorkOrderProductLineRelationEntity;
import com.yelink.dfs.mapper.order.WorkOrderProductLineRelationMapper;
import com.yelink.dfs.service.order.WorkOrderProductLineRelationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author idea
 */
@AllArgsConstructor
@Service
public class WorkOrderProductLineServiceImpl extends ServiceImpl<WorkOrderProductLineRelationMapper, WorkOrderProductLineRelationEntity> implements WorkOrderProductLineRelationService {
}
