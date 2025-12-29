package com.yelink.dfs.service.impl.target.record;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.record.RecordWorkOrderStateEntity;
import com.yelink.dfs.mapper.target.record.RecordWorkOrderStateMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.target.record.RecordWorkOrderStateService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-16 20:39
 */
@Service
@AllArgsConstructor
public class RecordWorkOrderStateServiceImpl extends ServiceImpl<RecordWorkOrderStateMapper, RecordWorkOrderStateEntity> implements RecordWorkOrderStateService {


    private static final String START_DATE = "startDate";
    private static final String END_DATE = "endDate";
    private DictService dictService;
    private RedisTemplate<String, String> redisTemplate;
    private RecordWorkOrderStateMapper recordWorkOrderStateMapper;

    @Override
    public void setProduceRange(WorkOrderEntity workOrderEntity) {
        if (workOrderEntity == null) {
            return;
        }
        List<Map> produceRange = new ArrayList<>();
        String key = RedisKeyPrefix.WORK_ORDER_STATE + workOrderEntity.getWorkOrderNumber();
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            String produceRangeStr = redisTemplate.opsForValue().get(key);
            workOrderEntity.setProduceRange(JSONArray.parseArray(produceRangeStr, Map.class));
            return;
        }

        Date now = new Date();
        Date beginTime = dictService.getDayOutputBeginTime(now);
        //查询今天的状态记录表
        LambdaQueryWrapper<RecordWorkOrderStateEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordWorkOrderStateEntity::getWorkOrder, workOrderEntity.getWorkOrderNumber())
                .between(RecordWorkOrderStateEntity::getTime, beginTime, now);
        List<RecordWorkOrderStateEntity> list = this.list(wrapper);

        //查询该第一条数据的上一条
        LambdaQueryWrapper<RecordWorkOrderStateEntity> wq = new LambdaQueryWrapper<>();
        wq.eq(RecordWorkOrderStateEntity::getWorkOrder, workOrderEntity.getWorkOrderNumber())
                .lt(RecordWorkOrderStateEntity::getTime, beginTime)
                .orderByDesc(RecordWorkOrderStateEntity::getTime)
                .orderByDesc(RecordWorkOrderStateEntity::getId).last(" limit 1");
        RecordWorkOrderStateEntity beforeFirst = getOne(wq);

        if (beforeFirst != null && beforeFirst.getState().equals(WorkOrderStateEnum.INVESTMENT.getCode())) {
            list.add(0, RecordWorkOrderStateEntity.builder().state(WorkOrderStateEnum.INVESTMENT.getCode()).time(beginTime).build());
        }
        //找出投产的时间点，则下一个点为结束时间点
        //若开始时间点为最后一个元素，则结束时间点为当前时间

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getState().equals(WorkOrderStateEnum.INVESTMENT.getCode())) {
                HashMap<String, String> map = new HashMap<>(2);
                map.put(START_DATE, DateUtil.format(list.get(i).getTime(), DateUtil.DATETIME_FORMAT));
                Date end;
                if (i == list.size() - 1) {
                    end = now;
                } else {
                    end = list.get(i + 1).getTime();
                }
                map.put(END_DATE, DateUtil.format(end, DateUtil.DATETIME_FORMAT));
                produceRange.add(map);
            }
        }
        redisTemplate.opsForValue().set(key, JSON.toJSONString(produceRange), 5, TimeUnit.MINUTES);
        workOrderEntity.setProduceRange(produceRange);
    }

    @Override
    public Date getOldRecordWorkOrderStateEntity(String orderNumber) {
        QueryWrapper<RecordWorkOrderStateEntity> oldQueryWrapper = new QueryWrapper<>();
        oldQueryWrapper.lambda().eq(RecordWorkOrderStateEntity::getWorkOrder, orderNumber)
                .eq(RecordWorkOrderStateEntity::getState, WorkOrderStateEnum.HANG_UP.getCode())
                .orderByDesc(RecordWorkOrderStateEntity::getTime)
                .orderByDesc(RecordWorkOrderStateEntity::getId).last(" limit 1");
        RecordWorkOrderStateEntity newRecordWorkOrderStateEntity = this.getOne(oldQueryWrapper);
        if (newRecordWorkOrderStateEntity == null) {
            return null;
        }
        return newRecordWorkOrderStateEntity.getTime();
    }

    @Override
    public Date getNewRecordWorkOrderStateEntity(String orderNumber) {
        QueryWrapper<RecordWorkOrderStateEntity> newQueryWrapper = new QueryWrapper<>();
        newQueryWrapper.lambda().eq(RecordWorkOrderStateEntity::getWorkOrder, orderNumber)
                .eq(RecordWorkOrderStateEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode())
                .orderByDesc(RecordWorkOrderStateEntity::getTime)
                .orderByDesc(RecordWorkOrderStateEntity::getId).last(" limit 1");
        RecordWorkOrderStateEntity oldRecordWorkOrderStateEntity = this.getOne(newQueryWrapper);
        if (oldRecordWorkOrderStateEntity == null) {
            return null;
        }
        return oldRecordWorkOrderStateEntity.getTime();
    }

    @Override
    public Double getInvestmentToFinishedDuration(String workOrderNumber) {
        //先获取该工单投产、挂起、完成状态的所有记录并排序
        QueryWrapper<RecordWorkOrderStateEntity> newQueryWrapper = new QueryWrapper<>();
        newQueryWrapper.lambda().eq(RecordWorkOrderStateEntity::getWorkOrder, workOrderNumber)
                .in(RecordWorkOrderStateEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode(), WorkOrderStateEnum.HANG_UP.getCode(), WorkOrderStateEnum.FINISHED.getCode())
                .orderByAsc(RecordWorkOrderStateEntity::getTime);
        List<RecordWorkOrderStateEntity> list = this.list(newQueryWrapper);
        //计算期间投产到挂起的时长
        double totalTime = 0.0;
        if (CollectionUtils.isEmpty(list)) {
            return totalTime;
        }
        //如果最后一次是投产则加上当前时间
        if (WorkOrderStateEnum.INVESTMENT.getCode().equals(list.get(list.size() - 1).getState())) {
            list.add(RecordWorkOrderStateEntity.builder().time(new Date()).build());
        }
        for (int i = 0; i < list.size() - 1; i++) {
            if (list.get(i).getState().equals(WorkOrderStateEnum.INVESTMENT.getCode())) {
                totalTime += DateUtil.getDifferenceHour(list.get(i).getTime(), list.get(i + 1).getTime());
            }
        }
        return totalTime;
    }

    @Override
    public void insertState(String number, Integer state, Date time) {
        save(RecordWorkOrderStateEntity.builder()
                .time(time)
                .workOrder(number)
                .state(state)
                .build());

        //插入实时表
        //recordWorkOrderStateMapper.insertConstantRecord(number, state, time);
    }

    @Override
    public Map<String, Double> calWorkingHourDaily(List<WorkOrderEntity> allWorkOrders, Date recordDate) {
        Date startTime = dictService.getBeginTimeByReportDate(recordDate);
        Date originEndTime = DateUtil.addDate(startTime, 1);
        // 先过滤掉无需计算的： (已完成 || 已关闭 || 挂起) && 最后状态改变时间 < startTime
        List<WorkOrderEntity> needCalWorkOrders = allWorkOrders.stream().filter(e ->
            !(
                (
                    WorkOrderStateEnum.FINISHED.getCode().equals(e.getState()) ||
                    WorkOrderStateEnum.CLOSED.getCode().equals(e.getState()) ||
                    WorkOrderStateEnum.HANG_UP.getCode().equals(e.getState())
                ) &&
                e.getStateChangeTime() != null && e.getStateChangeTime().before(startTime)
            )
        ).collect(Collectors.toList());
        List<String> workOrderNumbers = needCalWorkOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        // 所有状态的记录
        List<RecordWorkOrderStateEntity> allStateRecords = CollectionUtils.isEmpty(workOrderNumbers)? Collections.emptyList() :
            this.lambdaQuery()
                    .in(RecordWorkOrderStateEntity::getWorkOrder, workOrderNumbers)
                    .in(RecordWorkOrderStateEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode(), WorkOrderStateEnum.HANG_UP.getCode(), WorkOrderStateEnum.FINISHED.getCode())
                    .orderByAsc(RecordWorkOrderStateEntity::getTime)
                    .list();

        // 如果当前时间处于记录时间区间, endTime = now
        Date now = new Date();
        Date endTime = now.after(startTime) && now.before(originEndTime)? now : originEndTime;

        // 按照工单号分组
        Map<String, List<RecordWorkOrderStateEntity>> workOrderNumberStateRecordsMap = allStateRecords.stream().collect(Collectors.groupingBy(RecordWorkOrderStateEntity::getWorkOrder));
        return workOrderNumberStateRecordsMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> {
                    double hour = 0;
                    // 本次工单的状态记录
                    List<RecordWorkOrderStateEntity> records = e.getValue();
                    for (int i = 0; i < records.size(); i++) {
                        RecordWorkOrderStateEntity sRecord = records.get(i);
                        // 先找到一个投产的
                        if(!WorkOrderStateEnum.INVESTMENT.getCode().equals(sRecord.getState())) {
                            continue;
                        }
                        Date sTime = sRecord.getTime();
                        Date eTime;
                        // 如果最后一个是投产, 结束计时取当前时间
                        if(i < records.size() - 1) {
                            // 理论上说，投产的后面是挂起或者完成
                            RecordWorkOrderStateEntity eRecord = records.get(i + 1);
                            if(WorkOrderStateEnum.INVESTMENT.getCode().equals(eRecord.getState())) {
                                continue;
                            }
                            eTime = eRecord.getTime();
                        }else {
                            eTime = now;
                        }
                        // 开始计时的时间在:
                        //     1 记录时间的区间之前, 开始计时 = startTime
                        //     2 记录时间的区间之后, 跳出循环
                        if(sTime.before(startTime)) {
                            sTime = startTime;
                        }
                        if(sTime.after(endTime)) {
                            break;
                        }
                        // 结束计时的时间在：
                        //     1 记录时间的区间之前, 跳过本次循环
                        //     2 记录时间的区间之后, 结束计时 = endTime
                        if(eTime.before(startTime)) {
                            continue;
                        }
                        if(eTime.after(endTime)) {
                            eTime = endTime;
                        }
                        hour += DateUtil.getDifferenceHour(sTime, eTime, 2);
                    }
                    return hour;
                })
        );
    }
}
