package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderFlowEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.order.WorkOrderFlowMapper;
import com.yelink.dfs.service.order.WorkOrderFlowService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ResponseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Service
 *
 * @author Chensn
 * @Date 2022-06-21 10:01
 */
@Service
public class WorkOrderFlowServiceImpl extends ServiceImpl<WorkOrderFlowMapper, WorkOrderFlowEntity> implements WorkOrderFlowService {

    @Autowired
    protected WorkOrderService workOrderService;
    @Autowired
    protected SysUserService sysUserService;

    @Override
    public boolean saveWorkOrderFlow(WorkOrderFlowEntity entity, String username) {
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(entity.getWorkOrderNumber());
        if (workOrderEntity == null) {
            return false;
        }
        List<WorkOrderFlowEntity> workOrderFlowList = getWorkOrderFlowList(workOrderEntity.getWorkOrderNumber());
        double historySum = workOrderFlowList.stream().filter(o -> o.getQuantity() != null).mapToDouble(WorkOrderFlowEntity::getQuantity).sum();
        double allSum = historySum + entity.getQuantity();
        if (allSum > workOrderEntity.getFinishCount()) {
            throw new ResponseException("流转总数不能超过工单总完成数");
        }
        SysUserEntity userEntity = sysUserService.selectRoleByUsername(username);
        entity.setCreateDate(new Date());
        entity.setOperation(userEntity.getNickname());
        // 更新工单流转数量
        LambdaUpdateWrapper<WorkOrderEntity> workOrderUW = new LambdaUpdateWrapper<>();
        workOrderUW.eq(WorkOrderEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber())
                .set(WorkOrderEntity::getInStockCount, allSum);
        boolean update = workOrderService.update(workOrderUW);
        return this.save(entity) && update;
    }

    @Override
    public List<WorkOrderFlowEntity> getWorkOrderFlowList(String workOrderNumber) {
        LambdaQueryWrapper<WorkOrderFlowEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkOrderFlowEntity::getWorkOrderNumber, workOrderNumber)
        .orderByDesc(WorkOrderFlowEntity::getCreateDate);
        return this.list(queryWrapper);
    }
}
