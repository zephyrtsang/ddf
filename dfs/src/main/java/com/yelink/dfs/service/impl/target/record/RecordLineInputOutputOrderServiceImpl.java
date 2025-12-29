package com.yelink.dfs.service.impl.target.record;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.target.record.RecordLineInputOutputOrderEntity;
import com.yelink.dfs.entity.target.record.RecordLineInputOutputOrderHourEntity;
import com.yelink.dfs.mapper.target.record.RecordLineInputOutputOrderMapper;
import com.yelink.dfs.service.target.record.RecordLineInputOutputOrderHourService;
import com.yelink.dfs.service.target.record.RecordLineInputOutputOrderService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-10-19 14:24
 */
@Service
@AllArgsConstructor
public class RecordLineInputOutputOrderServiceImpl extends ServiceImpl<RecordLineInputOutputOrderMapper, RecordLineInputOutputOrderEntity> implements RecordLineInputOutputOrderService {
    private RedisTemplate redisTemplate;
    private RecordLineInputOutputOrderHourService recordLineInputOutputOrderHourService;

    /*@Override
    public List<RecordLineInputOutputOrderEntity> getInputOutput(Integer lineId, List<Integer> lineIds, Date start, Date end) {
        LambdaQueryWrapper<RecordLineInputOutputOrderEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, RecordLineInputOutputOrderEntity::getLineId, lineId);
        if (!ObjectUtils.isEmpty(lineIds)) {
            wrapper.in(RecordLineInputOutputOrderEntity::getLineId, lineIds);
        }
        wrapper.between(RecordLineInputOutputOrderEntity::getTime, start, end)
                .orderByAsc(RecordLineInputOutputOrderEntity::getTime);
        return this.list(wrapper);
    }*/

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertPerMin(Date now, Integer lineId, String workOrderNumber, Double input, Double output) {
        //更新投入产出表(一分钟一条)
        Date minTime = DateUtil.formatToDate(now, DateUtil.DATETIME_FORMAT_MIN);
        LambdaQueryWrapper<RecordLineInputOutputOrderEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordLineInputOutputOrderEntity::getTime, minTime)
                .eq(RecordLineInputOutputOrderEntity::getWorkOrder, workOrderNumber);

        List<RecordLineInputOutputOrderEntity> list = this.list(wrapper);

        RecordLineInputOutputOrderEntity entity;
        if (CollectionUtils.isEmpty(list)) {
            entity = RecordLineInputOutputOrderEntity.builder()
                    .lineId(lineId)
                    .workOrder(workOrderNumber)
                    .input(input)
                    .output(output)
                    .time(minTime).build();
            this.save(entity);
        } else {
            for (int i = 0; i < list.size() - 1; i++) {
                removeById(list.get(i).getId());
            }
            entity = list.get(list.size() - 1);
            entity.setInput(input);
            entity.setOutput(output);
            this.updateById(entity);
        }

        //更新小时表
        //1、更新当前小时记录
        String currentHourTimeStr = DateUtil.format(now, DateUtil.DATETIME_FORMAT_HOUR_SHORT);
        String key = RedisKeyPrefix.getWorkOrderHourInputRecord(workOrderNumber, currentHourTimeStr);
        redisTemplate.opsForValue().set(key, JSON.toJSONString(entity), 1, TimeUnit.DAYS);

        //2、查询上个小时记录
        RecordLineInputOutputOrderEntity previousHourRecord = getPreviousHourRecord(now, lineId, workOrderNumber);

        //3、计算差值，插入小时记录
        Date currentHour = DateUtil.formatToDate(now, DateUtil.DATETIME_FORMAT_HOUR);

        Double hourInput = entity.getInput() - previousHourRecord.getInput();
        Double hourOutput = entity.getOutput() - previousHourRecord.getOutput();

        RecordLineInputOutputOrderHourEntity build = RecordLineInputOutputOrderHourEntity.builder()
                .workOrder(workOrderNumber).lineId(lineId)
                .input(hourInput < 0 ? 0 : hourInput)
                .output(hourOutput < 0 ? 0 : hourOutput)
                .time(currentHour).build();
        UpdateWrapper<RecordLineInputOutputOrderHourEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(RecordLineInputOutputOrderHourEntity::getWorkOrder, workOrderNumber)
                .eq(RecordLineInputOutputOrderHourEntity::getTime, currentHour);
        RecordLineInputOutputOrderHourEntity one = recordLineInputOutputOrderHourService.getOne(updateWrapper);
        if (one == null) {
            recordLineInputOutputOrderHourService.save(build);
        } else {
            build.setId(one.getId());
            recordLineInputOutputOrderHourService.updateById(build);
        }

    }

    private RecordLineInputOutputOrderEntity getPreviousHourRecord(Date now, Integer lineId, String workOrderNumber) {
        //缓存查询上个小时最后一条的记录
        Date previousHour = DateUtil.addHour(now, -1);
        String previousHourTimeStr = DateUtil.format(previousHour, DateUtil.DATETIME_FORMAT_HOUR_SHORT);
        String key = RedisKeyPrefix.getWorkOrderHourInputRecord(workOrderNumber, previousHourTimeStr);
        RecordLineInputOutputOrderEntity entity = JSON.parseObject((String) redisTemplate.opsForValue().get(key), RecordLineInputOutputOrderEntity.class);
        if (entity != null) {
            return entity;
        }
        //如果查不到上小时的记录，则查询数据库
        //查询该工单是否有1条以上的记录，如果只有1条记录，则是新投产的工单，上个小时数据置为0
        Long count = this.lambdaQuery().eq(RecordLineInputOutputOrderEntity::getWorkOrder, workOrderNumber).count();
        if (count == 1) {
            entity = RecordLineInputOutputOrderEntity.builder().workOrder(workOrderNumber).lineId(lineId).input(0.0).output(0.0).build();
            redisTemplate.opsForValue().set(key, JSON.toJSONString(entity), 1, TimeUnit.DAYS);
        } else {
            //多条记录，则查询当前小时之前的最近的一条记录
            Date currentHour = DateUtil.formatToDate(now, DateUtil.DATETIME_FORMAT_HOUR);
            entity = this.lambdaQuery()
                    .eq(RecordLineInputOutputOrderEntity::getWorkOrder, workOrderNumber)
                    .lt(RecordLineInputOutputOrderEntity::getTime, currentHour)
                    .orderByDesc(RecordLineInputOutputOrderEntity::getTime)
                    .orderByDesc(RecordLineInputOutputOrderEntity::getId)
                    .last("limit 1").one();
            if (entity == null) {
                entity = RecordLineInputOutputOrderEntity.builder().workOrder(workOrderNumber).lineId(lineId).input(0.0).output(0.0).build();
                redisTemplate.opsForValue().set(key, JSON.toJSONString(entity), 1, TimeUnit.DAYS);
            }

            Date hour = DateUtil.formatToDate(entity.getTime(), DateUtil.DATETIME_FORMAT_HOUR);
            while (!hour.equals(DateUtil.addHour(currentHour, -1))) {
                hour = DateUtil.addHour(hour, 1);

                //如果查出来的记录，跟当前小时隔了很多个小时，则证明是停电，需要补充记录
                RecordLineInputOutputOrderHourEntity build = RecordLineInputOutputOrderHourEntity.builder().workOrder(workOrderNumber).lineId(lineId).input(0.0).output(0.0).time(hour).build();
                UpdateWrapper<RecordLineInputOutputOrderHourEntity> updateWrapper = new UpdateWrapper<>();
                updateWrapper.lambda()
                        .eq(RecordLineInputOutputOrderHourEntity::getWorkOrder, workOrderNumber)
                        .eq(RecordLineInputOutputOrderHourEntity::getTime, currentHour);

                RecordLineInputOutputOrderHourEntity one = recordLineInputOutputOrderHourService.getOne(updateWrapper);
                if (one==null){
                    recordLineInputOutputOrderHourService.save(build);
                }else {
                    build.setId(one.getId());
                    recordLineInputOutputOrderHourService.updateById(build);
                }
            }
            //设置上个小时的缓存记录
            redisTemplate.opsForValue().set(key, JSON.toJSONString(entity), 1, TimeUnit.DAYS);
        }

        return entity;
    }
}
