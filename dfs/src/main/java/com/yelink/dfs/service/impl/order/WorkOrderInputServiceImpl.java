package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderInputEntity;
import com.yelink.dfs.mapper.order.WorkOrderInputMapper;
import com.yelink.dfs.open.v2.order.dto.InputQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderInputAddDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderInputUpdateDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.WorkOrderInputService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Service
 *
 * @author Chensn
 * @Date 2022-06-21 10:01
 */
@Service
public class WorkOrderInputServiceImpl extends ServiceImpl<WorkOrderInputMapper, WorkOrderInputEntity> implements WorkOrderInputService {

    @Resource
    protected SysUserService sysUserService;
    @Resource
    protected DictService dictService;
    @Resource
    protected RecordWorkOrderDayCountService recordWorkOrderDayCountService;

    @Override
    public boolean saveWorkOrderInput(WorkOrderInputEntity entity, String username) {
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(entity.getWorkOrderNumber());
        if (workOrderEntity == null) {
            return false;
        }
        String workOrderNumber = workOrderEntity.getWorkOrderNumber();
        List<WorkOrderInputEntity> workOrderInputList = getWorkOrderInputList(workOrderNumber);
        double historySum = workOrderInputList.stream().filter(o -> o.getInput() != null).mapToDouble(WorkOrderInputEntity::getInput).sum();
        double allSum = historySum + entity.getInput();
        Date date = Optional.ofNullable(entity.getCreateDate()).orElse(new Date());
        entity.setCreateDate(date);
        // 投入归属日期
        Date recordDate = dictService.getRecordDate(date);
        entity.setReportDate(recordDate);
        entity.setOperation(username);
        // 更新工单投入数量
        LambdaUpdateWrapper<WorkOrderEntity> workOrderUW = new LambdaUpdateWrapper<>();
        workOrderUW.eq(WorkOrderEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber())
                .set(WorkOrderEntity::getInputTotal, allSum);
        boolean update = workOrderService.update(workOrderUW);
        // 更新工单每日产量记录表
        Double workOrderDayCount = recordWorkOrderDayCountService.getWorkOrderDayCount(workOrderNumber, recordDate);
        recordWorkOrderDayCountService.updateOrSaveInput(workOrderEntity, recordDate, workOrderDayCount + allSum);
        return this.save(entity) && update;
    }

    @Override
    public List<WorkOrderInputEntity> getWorkOrderInputList(String workOrderNumber) {
        LambdaQueryWrapper<WorkOrderInputEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkOrderInputEntity::getWorkOrderNumber, workOrderNumber)
                .orderByDesc(WorkOrderInputEntity::getCreateDate);
        List<WorkOrderInputEntity> list = this.list(queryWrapper);
        for (WorkOrderInputEntity entity : list) {
            entity.setOperation(sysUserService.getNicknameByUsername(entity.getOperation()));
        }
        return list;
    }

    @Override
    public boolean updateWorkOrderInput(WorkOrderInputUpdateDTO dto) {
        Double input = dto.getInput();
        WorkOrderInputEntity entity = this.getById(dto.getId());
        if (entity != null) {
            WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
            entity.setInput(input);
            entity.setCreateDate(Optional.ofNullable(dto.getCreateDate()).orElse(new Date()));
            entity.setOperation(dto.getOperation());
            boolean updateById = this.updateById(entity);
            WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(entity.getWorkOrderNumber());
            if (workOrderEntity == null) {
                return false;
            }
            String workOrderNumber = workOrderEntity.getWorkOrderNumber();
            List<WorkOrderInputEntity> workOrderInputList = getWorkOrderInputList(workOrderEntity.getWorkOrderNumber());
            double historySum = workOrderInputList.stream().filter(o -> o.getInput() != null).mapToDouble(WorkOrderInputEntity::getInput).sum();
            double allSum = historySum + input - entity.getInput();
            // 更新工单投入数量
            LambdaUpdateWrapper<WorkOrderEntity> workOrderUW = new LambdaUpdateWrapper<>();
            workOrderUW.eq(WorkOrderEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber())
                    .set(WorkOrderEntity::getInputTotal, allSum);
            boolean updateOrder = workOrderService.update(workOrderUW);
            // 更新工单每日产量记录表
            Double workOrderDayCount = recordWorkOrderDayCountService.getWorkOrderDayCount(workOrderNumber, entity.getReportDate());
            recordWorkOrderDayCountService.updateOrSaveInput(workOrderEntity, entity.getReportDate(), workOrderDayCount + allSum);
            return updateOrder && updateById;
        }
        return false;
    }

    @Override
    public Page<WorkOrderInputEntity> getList(InputQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<WorkOrderInputEntity> page = this.baseMapper.getList(sql, dto.getPage());
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<Integer> batchAdd(List<WorkOrderInputAddDTO> list, String username) {
        List<Integer> ids = new ArrayList<>();
        for (WorkOrderInputAddDTO dto : list) {
            if (StringUtils.isBlank(dto.getOperation())) {
                dto.setOperation(username);
            }
            WorkOrderInputEntity inputEntity = JacksonUtil.convertObject(dto, WorkOrderInputEntity.class);
            this.saveWorkOrderInput(inputEntity, dto.getOperation());
            ids.add(inputEntity.getId());
        }
        return ids;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchUpdate(List<WorkOrderInputUpdateDTO> list, String username) {
        for (WorkOrderInputUpdateDTO dto : list) {
            if (StringUtils.isBlank(dto.getOperation())) {
                dto.setOperation(username);
            }
            this.updateWorkOrderInput(dto);
        }
    }

}
