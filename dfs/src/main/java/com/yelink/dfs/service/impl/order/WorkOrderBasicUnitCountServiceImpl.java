package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitCountEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.mapper.order.WorkOrderBasicUnitCountMapper;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitCountService;
import com.yelink.dfs.service.target.record.ReportCountService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2025/3/25
 */
@Service
public class WorkOrderBasicUnitCountServiceImpl extends ServiceImpl<WorkOrderBasicUnitCountMapper, WorkOrderBasicUnitCountEntity> implements WorkOrderBasicUnitCountService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    @Lazy
    private ReportCountService reportCountService;

    @Async
    @Override
    public void addRecord(WorkOrderEntity workOrder, Integer basicUnitId, boolean isMain) {
        String keyLock = RedisKeyPrefix.WORK_ORDER_BASIC_UNIT_COUNT_REPORT + workOrder.getWorkOrderNumber() + ":" + basicUnitId + ":" + isMain;
        //加锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(keyLock, 1, 10, TimeUnit.SECONDS);
        if (lockStatus == null || !lockStatus) {
            return;
        }
        try {
            addBasicCountRecord(workOrder, basicUnitId, isMain);
        } finally {
            //解锁
            redisTemplate.delete(keyLock);
        }
    }

    public void addBasicCountRecord(WorkOrderEntity workOrder, Integer basicUnitId, boolean isMain) {
        WorkCenterTypeEnum workCenterTypeEnum = WorkCenterTypeEnum.getByCode(workOrder.getWorkCenterType());
        //主资源 + 产线直接用工单完成数入库
        if (WorkCenterTypeEnum.LINE == workCenterTypeEnum && isMain) {
            saveOrUpdateBasicRecord(workOrder, workOrder.getFinishCount(), workOrder.getUnqualified(), basicUnitId, workCenterTypeEnum.getCode(), true);
            return;
        }
        //设备和班组需要查询报工记录，再统计
        LambdaQueryWrapper<ReportLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReportLineEntity::getWorkOrder, workOrder.getWorkOrderNumber());
        String basicUnitType;
        if(isMain) {
            if (WorkCenterTypeEnum.DEVICE == workCenterTypeEnum) {
                wrapper.eq(ReportLineEntity::getDeviceId, basicUnitId);
            }
            if (WorkCenterTypeEnum.TEAM == workCenterTypeEnum) {
                wrapper.eq(ReportLineEntity::getTeamId, basicUnitId);
            }
            basicUnitType = workCenterTypeEnum.getCode();
        }else {
            // 关联资源: 理论上,当前自动报工的关联资源只有设备
            WorkCenterEntity workCenter = workCenterService.getByIdCache(workOrder.getWorkCenterId());
            WorkCenterTypeEnum relevanceTypeEnum = WorkCenterTypeEnum.getByCode(workCenter.getRelevanceType());
            if (WorkCenterTypeEnum.LINE == relevanceTypeEnum) {
                wrapper.eq(ReportLineEntity::getResourceLineId, basicUnitId);
            }
            if (WorkCenterTypeEnum.DEVICE == relevanceTypeEnum) {
                wrapper.eq(ReportLineEntity::getResourceDeviceId, basicUnitId);
            }
            if (WorkCenterTypeEnum.TEAM == relevanceTypeEnum) {
                wrapper.eq(ReportLineEntity::getResourceTeamId, basicUnitId);
            }
            basicUnitType = relevanceTypeEnum.getCode();

        }
        ReportLineService reportLineService = SpringUtil.getBean(ReportLineService.class);
        List<ReportLineEntity> reportLineList = reportLineService.list(wrapper);
        double finishCount = reportCountService.getFinishCount(reportLineList, workOrder.getCoefficient());
        double unqualified = reportLineList.stream().filter(o -> o.getUnqualified() != null).mapToDouble(ReportLineEntity::getUnqualified).sum();
        saveOrUpdateBasicRecord(workOrder, finishCount, unqualified, basicUnitId, basicUnitType, isMain);

    }


    private void saveOrUpdateBasicRecord(WorkOrderEntity workOrder, Double finishCount, Double unqualified, Integer basicUnitId, String basicUnitType, boolean isMain) {
        List<WorkOrderBasicUnitCountEntity> list = this.lambdaQuery()
                .eq(WorkOrderBasicUnitCountEntity::getWorkOrderNumber, workOrder.getWorkOrderNumber())
                .eq(WorkOrderBasicUnitCountEntity::getProductionBasicUnitType, basicUnitType)
                .eq(WorkOrderBasicUnitCountEntity::getProductionBasicUnitId, basicUnitId)
                .list();
        if (!CollectionUtils.isEmpty(list)) {
            WorkOrderBasicUnitCountEntity entity = list.get(0);
            entity.setCount(finishCount);
            entity.setUnqualified(unqualified);
            updateById(entity);
            for (int i = 1; i < list.size(); i++) {
                this.removeById(list.get(i).getId());
            }
        } else {
            this.save(
                    WorkOrderBasicUnitCountEntity.builder()
                            .workOrderNumber(workOrder.getWorkOrderNumber())
                            .productionBasicUnitType(basicUnitType)
                            .productionBasicUnitId(basicUnitId)
                            .materialCode(workOrder.getMaterialCode())
                            .count(finishCount)
                            .unqualified(unqualified)
                            .updateTime(new Date())
                            .isMain(isMain)
                            .build()
            );
        }
    }
}
