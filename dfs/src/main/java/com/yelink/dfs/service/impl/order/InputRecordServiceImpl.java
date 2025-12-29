package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ReportType;
import com.yelink.dfs.entity.model.FacSensorEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.FacInputRecordEntity;
import com.yelink.dfs.entity.order.InputRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.mapper.model.FacilitiesMapper;
import com.yelink.dfs.mapper.order.InputRecordMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.order.EuiMarkService;
import com.yelink.dfs.service.order.FacInputRecordService;
import com.yelink.dfs.service.order.InputRecordService;
import com.yelink.dfs.service.target.CountService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * @author yangyang
 * @Date 2021/10/22 19:04
 */
@Slf4j
@Service
@AllArgsConstructor
public class InputRecordServiceImpl extends ServiceImpl<InputRecordMapper, InputRecordEntity> implements InputRecordService {

    private FacilitiesMapper facilitiesMapper;
    private CommonService commonService;
    private CountService countService;
    private FacInputRecordService facInputRecordService;
    private EuiMarkService euiMarkService;


    @Override
    public Double getCountByList(Integer lineId, List<InputRecordEntity> inputRecordEntityList) {
        QueryWrapper<FacilitiesEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FacilitiesEntity::getIsInput, true).eq(FacilitiesEntity::getProductionLineId, lineId);
        List<FacilitiesEntity> facilitiesEntities = facilitiesMapper.selectList(queryWrapper);
        //获取计数器数量
        return getTotalCount(inputRecordEntityList, facilitiesEntities);
    }

    /**
     * 获取计数器数量
     */
    private Double getTotalCount(List<InputRecordEntity> inputRecordEntityList, List<FacilitiesEntity> facilitiesEntities) {
        if (CollectionUtils.isEmpty(facilitiesEntities)) {
            return 0.0;
        }
        Double total = 0.0;
        InputRecordEntity lastInputRecordEntity = inputRecordEntityList.get(inputRecordEntityList.size() - 1);
        //判断最后一条记录是否为投入状态
        //投入状态
        if (lastInputRecordEntity.getType().equals(ReportType.INVESTMENT.getType())) {
            inputRecordEntityList.add(InputRecordEntity.builder().inputRecordTime(new Date()).build());
        }
        for (int i = 0; i < inputRecordEntityList.size() - 1; i++) {
            //当前工单
            InputRecordEntity inputRecordEntity1 = inputRecordEntityList.get(i);
            //下一个工单
            InputRecordEntity inputRecordEntity2 = inputRecordEntityList.get(i + 1);
            Date start = inputRecordEntity1.getInputRecordTime();
            Date end = inputRecordEntity2.getInputRecordTime();
            if (!inputRecordEntity1.getType().equals(ReportType.INVESTMENT.getType())) {
                continue;
            }
            for (FacilitiesEntity facility : facilitiesEntities) {
                FacSensorEntity counterFacSensor = commonService.getCounterFacSensor(facility.getFid(), Constant.INPUT_RECORD);
                if (counterFacSensor != null) {
                    Double count = countService.getCount(counterFacSensor.getEui(), counterFacSensor.getCountTarget(), start, end);
                    total += count;
                }
            }
        }

        return total;
    }

    @Override
    public Double getInputCountByWorkOrder(WorkOrderEntity workOrder) {
        //投入量
        LambdaQueryWrapper<InputRecordEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InputRecordEntity::getLineId, workOrder.getLineId())
                .orderByDesc(InputRecordEntity::getCreateTime)
                .orderByDesc(InputRecordEntity::getId)
                .last("limit 1");

        InputRecordEntity last = getOne(wrapper);
        //产线最后一条记录不是投产，或者不是当前工单则不累计
        if (!last.getType().equals(ReportType.INVESTMENT.getType()) || !last.getWorkOrder().equals(workOrder.getWorkOrderNumber())) {
            return workOrder.getInputTotal();
        }
        Date now = new Date();

        Double increaseCount = commonService.getInputAutoCountByLineAccumulation(
                workOrder.getLineId(),
                last.getInputRecordTime(),
                DateUtil.formatToDate(now, DateUtil.DATETIME_FORMAT),
                last.getId(),
                Constant.INPUT_RECORD);

        return increaseCount + (workOrder.getInputTotal() == null ? 0 : workOrder.getInputTotal());
    }

    @Override
    public InputRecordEntity getLastRecordByLineId(Integer lineId) {
        LambdaQueryWrapper<InputRecordEntity> inputRecordWrapper = new LambdaQueryWrapper<>();
        inputRecordWrapper.eq(InputRecordEntity::getLineId, lineId)
                .orderByDesc(InputRecordEntity::getInputRecordTime)
                .orderByDesc(InputRecordEntity::getId)
                .last("limit 1");
        return getOne(inputRecordWrapper);
    }

    @Override
    public void updateInputRecord(WorkOrderEntity entity) {
        if (entity.getLineId() == null) {
            return;
        }
        if (!entity.getState().equals(WorkOrderStateEnum.INVESTMENT.getCode())
                && !entity.getState().equals(WorkOrderStateEnum.HANG_UP.getCode())
                && !entity.getState().equals(WorkOrderStateEnum.FINISHED.getCode())) {
            return;
        }
        String type;
        if (entity.getState().equals(WorkOrderStateEnum.INVESTMENT.getCode())) {
            type = ReportType.INVESTMENT.getType();
        } else if (entity.getState().equals(WorkOrderStateEnum.HANG_UP.getCode())) {
            type = ReportType.HANG_UP.getType();
        } else {
            type = ReportType.FINISHED.getType();
        }
        if (entity.getState().equals(WorkOrderStateEnum.INVESTMENT.getCode())) {
            //插入一条投产记录
            save(InputRecordEntity.builder()
                    .workOrder(entity.getWorkOrderNumber())
                    .lineId(entity.getLineId())
                    .inputRecordTime(new Date())
                    .createTime(new Date())
                    .type(type).build());

            //删除工位投入数记录点
            deleteFacInputEuiMark(entity.getWorkOrderNumber());
        }
        if (entity.getState().equals(WorkOrderStateEnum.HANG_UP.getCode())
                || entity.getState().equals(WorkOrderStateEnum.FINISHED.getCode())
                || entity.getState().equals(WorkOrderStateEnum.CLOSED.getCode())
                || entity.getState().equals(WorkOrderStateEnum.CANCELED.getCode())
        ) {
            //删除该工单插入的投产记录
            LambdaQueryWrapper<InputRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(InputRecordEntity::getWorkOrder, entity.getWorkOrderNumber());
            remove(queryWrapper);
        }
    }

    private void deleteFacInputEuiMark(String workOrderNumber) {
        LambdaQueryWrapper<FacInputRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FacInputRecordEntity::getWorkOrder, workOrderNumber);
        List<FacInputRecordEntity> facInputRecordEntities = facInputRecordService.list(queryWrapper);
        if (!CollectionUtils.isEmpty(facInputRecordEntities)) {
            for (FacInputRecordEntity entity : facInputRecordEntities) {
                euiMarkService.removeEuiMarkByIdAndType(entity.getId(), Constant.FAC_INPUT_RECORD);
                entity.setInputRecordTime(new Date());
            }
            facInputRecordService.updateBatchById(facInputRecordEntities);
        }
    }


}
