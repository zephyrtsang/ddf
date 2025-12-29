package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.WorkOrderFileEntity;
import com.yelink.dfs.mapper.order.WorkOrderFileMapper;
import com.yelink.dfs.service.order.WorkOrderFileService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-01-05 09:52
 */
@Service
public class WorkOrderFileServiceImpl extends ServiceImpl<WorkOrderFileMapper, WorkOrderFileEntity> implements WorkOrderFileService {

    @Override
    public List<WorkOrderFileEntity> getEntityByWorkOrderId(Integer workOrderId) {
        QueryWrapper<WorkOrderFileEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(WorkOrderFileEntity::getWorkOrderId, workOrderId);
        return this.list(wrapper);
    }
}
