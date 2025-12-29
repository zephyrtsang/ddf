package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderLineDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitDayCountEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderLineDayCountDTO;
import com.yelink.dfs.mapper.order.RecordWorkOrderLineDayCountMapper;
import com.yelink.dfs.service.order.RecordWorkOrderLineDayCountService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitDayCountService;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-11 10:18
 */
@Slf4j
@Service
@AllArgsConstructor
public class WorkOrderLineDayCountServiceImpl extends ServiceImpl<RecordWorkOrderLineDayCountMapper, RecordWorkOrderLineDayCountEntity> implements RecordWorkOrderLineDayCountService {

    @Resource
    private WorkOrderBasicUnitDayCountService workOrderBasicUnitDayCountService;
    @Override
    public void saveOrUpdateWorkOrderLineDayCount(RecordWorkOrderDayCountEntity entity) {
        RecordWorkOrderLineDayCountEntity lineDayCountEntity = new RecordWorkOrderLineDayCountEntity();
        BeanUtils.copyProperties(entity, lineDayCountEntity);
        List<RecordWorkOrderLineDayCountEntity> list = this.lambdaQuery().select(RecordWorkOrderLineDayCountEntity::getId)
                .eq(RecordWorkOrderLineDayCountEntity::getWorkOrderNumber, lineDayCountEntity.getWorkOrderNumber())
                .eq(RecordWorkOrderLineDayCountEntity::getTime, lineDayCountEntity.getTime())
                .eq(lineDayCountEntity.getLineId() != null, RecordWorkOrderLineDayCountEntity::getLineId, lineDayCountEntity.getLineId())
                .eq(lineDayCountEntity.getTeamId() != null, RecordWorkOrderLineDayCountEntity::getTeamId, lineDayCountEntity.getTeamId())
                .eq(lineDayCountEntity.getDeviceId() != null, RecordWorkOrderLineDayCountEntity::getDeviceId, lineDayCountEntity.getDeviceId())
                .list();
        if (CollectionUtils.isEmpty(list)) {
            lineDayCountEntity.setId(null);
            save(lineDayCountEntity);
        } else {
            if (list.size() > 1) {
                for (int i = 1; i < list.size(); i++) {
                    this.removeById(list.get(i));
                }
            }
            lineDayCountEntity.setId(list.get(0).getId());
            updateById(lineDayCountEntity);
        }
    }

    @Override
    public void saveOrUpdateWorkOrderLineDayCount(RecordWorkOrderDayCountEntity entity, List<WorkOrderLineDayCountDTO> lineDayCounts) {
        if (CollectionUtils.isEmpty(lineDayCounts)) {
            return;
        }
        for (WorkOrderLineDayCountDTO dto : lineDayCounts) {
            RecordWorkOrderLineDayCountEntity lineDayCountEntity = new RecordWorkOrderLineDayCountEntity();
            BeanUtils.copyProperties(entity, lineDayCountEntity);
            lineDayCountEntity.setInput(dto.getInput());
            lineDayCountEntity.setCount(dto.getCount());
            lineDayCountEntity.setUnqualified(dto.getUnqualified());
            lineDayCountEntity.setLineId(dto.getLineId());

            List<RecordWorkOrderLineDayCountEntity> list = this.lambdaQuery().select(RecordWorkOrderLineDayCountEntity::getId)
                    .eq(RecordWorkOrderLineDayCountEntity::getWorkOrderNumber, lineDayCountEntity.getWorkOrderNumber())
                    .eq(RecordWorkOrderLineDayCountEntity::getTime, lineDayCountEntity.getTime())
                    .eq(lineDayCountEntity.getLineId() != null, RecordWorkOrderLineDayCountEntity::getLineId, lineDayCountEntity.getLineId())
                    .isNull(lineDayCountEntity.getLineId() == null, RecordWorkOrderLineDayCountEntity::getLineId)
                    .list();
            if (CollectionUtils.isEmpty(list)) {
                lineDayCountEntity.setId(null);
                save(lineDayCountEntity);
            } else {
                if (list.size() > 1) {
                    for (int i = 1; i < list.size(); i++) {
                        this.removeById(list.get(i));
                    }
                }
                lineDayCountEntity.setId(list.get(0).getId());
                updateById(lineDayCountEntity);
            }
        }
        Date now = new Date();
        workOrderBasicUnitDayCountService.batchUpsertByUniCode(
                lineDayCounts.stream().map(e -> WorkOrderBasicUnitDayCountEntity.builder()
                        .workOrderNumber(entity.getWorkOrderNumber())
                        .isMain(true)
                        .productionBasicUnitType(WorkCenterTypeEnum.LINE.getCode())
                        .productionBasicUnitId(e.getLineId())
                        .recordDate(entity.getTime())
                        .materialCode(entity.getMaterialCode())
                        .count(e.getCount())
                        .input(e.getInput())
                        .unqualified(e.getUnqualified())
                        .updateTime(now)
                        .build()
                ).collect(Collectors.toList()),
                false
        );
    }

    @Override
    public List<RecordWorkOrderLineDayCountEntity> getDayCountByDays(String start, String end) {
        if (StringUtils.isAnyBlank(start, end)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<RecordWorkOrderLineDayCountEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(RecordWorkOrderLineDayCountEntity::getTime, start, end);
        return this.list(wrapper);
    }

    @Override
    public List<RecordWorkOrderDayCountEntity> getLineDayCountListByWorkOrder(String workOrderNumber) {
        List<RecordWorkOrderLineDayCountEntity> list = this.lambdaQuery().eq(RecordWorkOrderLineDayCountEntity::getWorkOrderNumber, workOrderNumber).list();
        return JacksonUtil.convertArray(list, RecordWorkOrderDayCountEntity.class);
    }

    @Override
    public List<RecordWorkOrderDayCountEntity> getByDateAndLineIds(Date date, List<Integer> lineIds) {
        //过滤掉null
        if (!CollectionUtils.isEmpty(lineIds)) {
            lineIds = lineIds.stream().filter(Objects::nonNull).collect(Collectors.toList());
        }
        List<RecordWorkOrderLineDayCountEntity> list = this.lambdaQuery().eq(RecordWorkOrderLineDayCountEntity::getTime, date)
                .in(!CollectionUtils.isEmpty(lineIds), RecordWorkOrderLineDayCountEntity::getLineId, lineIds)
                .list();
        return JacksonUtil.convertArray(list, RecordWorkOrderDayCountEntity.class);
    }
}
