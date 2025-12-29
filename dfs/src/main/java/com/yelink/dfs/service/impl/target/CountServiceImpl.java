package com.yelink.dfs.service.impl.target;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.order.EuiMarkEntity;
import com.yelink.dfs.entity.sensor.SensorRecordEntity;
import com.yelink.dfs.entity.target.CountEntity;
import com.yelink.dfs.mapper.target.CountMapper;
import com.yelink.dfs.service.target.CountService;
import com.yelink.dfs.utils.SensorValueTemp;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/1/16
 */
@Slf4j
@Service
@AllArgsConstructor
public class CountServiceImpl extends ServiceImpl<CountMapper, CountEntity> implements CountService {

    private CountMapper countMapper;

    @Override
    public Double getCountByEntity(SensorRecordEntity entity, String countTarget) {
        List<SensorValueTemp> array = JSON.parseArray(entity.getSensorValue(), SensorValueTemp.class);
        List<SensorValueTemp> collect = array.stream().filter(o -> o.getEname().equals(countTarget)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return 0.0;
        }
        return Double.valueOf(collect.get(0).getValue());
    }

    private Double getCountByList(List<CountEntity> countEntities) {
        Double count = 0.0;
        for (int i = 0; i < countEntities.size() - 1; i++) {
            Double current = countEntities.get(i).getCount();
            Double next = countEntities.get(i + 1).getCount();
            if (current - next >= 0) {
                count = count + (current - next);
            } else {
                count += current;
            }
        }
        return count;
    }

    @Override
    public Double getCount(String eui, String countTarget, Date start, Date end) {
        long a = System.currentTimeMillis();
        List<CountEntity> countEntities = new ArrayList<>();
        countEntities.add(getOneBeforeDate(eui, start));
        countEntities.add(getOneBeforeDate(eui, end));
        QueryWrapper<CountEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(CountEntity::getEui, eui)
                .eq(CountEntity::getRemark, Constant.ZERO_VALUE)
                .ge(CountEntity::getCreateTime, start)
                .lt(CountEntity::getCreateTime, end);
        List<CountEntity> countList = countMapper.selectList(wrapper);

        for (CountEntity countEntity : countList) {
            countEntities.add(getLastInRange(countEntity.getEui(), start, countEntity.getCreateTime()));
            countEntities.add(getFirstInRange(countEntity.getEui(), countEntity.getCreateTime(), end));
        }
        countEntities = countEntities.stream().filter(Objects::nonNull).filter(WrapperUtil.distinctByKey(CountEntity::getId))
                .sorted(Comparator.comparing(CountEntity::getCreateTime, Comparator.reverseOrder())
                        .thenComparing(CountEntity::getId, Comparator.reverseOrder()))
                .collect(Collectors.toList());

        Double count = getCountByList(countEntities);
        long b = System.currentTimeMillis();
        log.info("getCount eui:{},start:{},end:{},结果:{}，用时:{}毫秒", eui, start, end, count, b - a);
        return count;
    }

    @Override
    public Double getCountForLineBeat(String eui, Date start, Date end) {
        long a = System.currentTimeMillis();
        List<CountEntity> countEntities = new ArrayList<>();
        countEntities.add(getLastInRange(eui, start, end));
        countEntities.add(getFirstInRange(eui, start, end));

        QueryWrapper<CountEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(CountEntity::getEui, eui)
                .eq(CountEntity::getRemark, Constant.ZERO_VALUE)
                .ge(CountEntity::getCreateTime, start)
                .lt(CountEntity::getCreateTime, end);
        List<CountEntity> countList = countMapper.selectList(wrapper);

        for (CountEntity countEntity : countList) {
            countEntities.add(getLastInRange(countEntity.getEui(), start, countEntity.getCreateTime()));
            countEntities.add(getFirstInRange(countEntity.getEui(), countEntity.getCreateTime(), end));
        }
        countEntities = countEntities.stream().filter(Objects::nonNull).filter(WrapperUtil.distinctByKey(CountEntity::getId))
                .sorted(Comparator.comparing(CountEntity::getCreateTime, Comparator.reverseOrder())
                        .thenComparing(CountEntity::getId, Comparator.reverseOrder()))
                .collect(Collectors.toList());

        Double count = getCountByList(countEntities);
        long b = System.currentTimeMillis();
        log.info("getCountForLineBeat eui:{},start:{},end:{},结果:{}，用时:{}毫秒", eui, start, end, count, b - a);
        return count;
    }


    @Override
    public EuiMarkEntity getCountAndRecordDate(String eui, Integer countId, Date start, Date end) {
        long a = System.currentTimeMillis();
        EuiMarkEntity mark = new EuiMarkEntity();
        List<CountEntity> countEntities = new ArrayList<>();
        if (countId != null) {
            //存在id，用id查询记录作为开始端
            //查询相等的记录
            CountEntity oneEqualDate = countMapper.selectById(countId);
            countEntities.add(oneEqualDate);

            CountEntity lastInRange = getLastBetweenIdEnd(eui, countId, end);

            if (lastInRange != null) {
                countEntities.add(lastInRange);
                mark.setCountRecordTime(lastInRange.getCreateTime());
                mark.setCountId(lastInRange.getId());
            } else {
                mark.setCountRecordTime(start);
            }

            List<CountEntity> countList = getZeroCountsByIdDate(eui, countId, end);

            for (CountEntity countEntity : countList) {
                countEntities.add(getLastInRange(countEntity.getEui(), oneEqualDate.getCreateTime(), countEntity.getCreateTime()));
                countEntities.add(getFirstInRange(countEntity.getEui(), countEntity.getCreateTime(), end));
            }

        } else {
            //不存在id的情况，用时间段计算
            countEntities.add(getOneBeforeDate(eui, start));
            CountEntity lastInRange = getLastBetweenStartEnd(eui, start, end);
            if (lastInRange != null) {
                countEntities.add(lastInRange);
                mark.setCountRecordTime(lastInRange.getCreateTime());
                mark.setCountId(lastInRange.getId());
            } else {
                mark.setCountRecordTime(start);
            }

            LambdaQueryWrapper<CountEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CountEntity::getEui, eui)
                    .eq(CountEntity::getRemark, Constant.ZERO_VALUE)
                    .ge(CountEntity::getCreateTime, start)
                    .lt(CountEntity::getCreateTime, end);
            List<CountEntity> countList = countMapper.selectList(wrapper);

            for (CountEntity countEntity : countList) {
                countEntities.add(getLastInRange(countEntity.getEui(), start, countEntity.getCreateTime()));
                countEntities.add(getFirstInRange(countEntity.getEui(), countEntity.getCreateTime(), end));
            }
        }

        countEntities = countEntities.stream().filter(Objects::nonNull).filter(WrapperUtil.distinctByKey(CountEntity::getId))
                .sorted(Comparator.comparing(CountEntity::getCreateTime, Comparator.reverseOrder())
                        .thenComparing(CountEntity::getId, Comparator.reverseOrder()))
                .collect(Collectors.toList());

        Double count = getCountByList(countEntities);
        mark.setCount(count);
        mark.setEui(eui);
        long b = System.currentTimeMillis();
        log.info("getCountAndRecordDate eui:{},countId:{},start:{},end:{},结果:{}，用时:{}毫秒", eui, countId, start, end, count, b - a);
        return mark;
    }

    @Async
    @Override
    public void saveAsync(CountEntity countentity) {
        save(countentity);
    }

    private List<CountEntity> getZeroCountsByIdDate(String eui, Integer countId, Date end) {
        LambdaQueryWrapper<CountEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CountEntity::getEui, eui)
                .eq(CountEntity::getRemark, Constant.ZERO_VALUE)
                .ge(CountEntity::getId, countId)
                .lt(CountEntity::getCreateTime, end);
        return countMapper.selectList(wrapper);
    }

    private List<CountEntity> getZeroCountsById(String eui, Integer startCountId, Integer endCountId) {
        LambdaQueryWrapper<CountEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CountEntity::getEui, eui)
                .eq(CountEntity::getRemark, Constant.ZERO_VALUE)
                .gt(CountEntity::getId, startCountId)
                .lt(CountEntity::getId, endCountId);
        return countMapper.selectList(wrapper);
    }

    private CountEntity getOneBeforeDate(String eui, Date date) {
        QueryWrapper<CountEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(CountEntity::getEui, eui)
                .lt(CountEntity::getCreateTime, date)
                .orderByDesc(CountEntity::getCreateTime)
                .orderByDesc(CountEntity::getId)
                .last("limit 1");
        return countMapper.selectOne(wrapper);
    }

    private CountEntity getLastInRange(String eui, Date start, Date end) {
        QueryWrapper<CountEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(CountEntity::getEui, eui)
                .gt(CountEntity::getCreateTime, start).lt(CountEntity::getCreateTime, end)
                .orderByDesc(CountEntity::getCreateTime)
                .orderByDesc(CountEntity::getId)
                .last("limit 1");
        return countMapper.selectOne(wrapper);
    }

    private CountEntity getLastInRangeById(String eui, Integer start, Integer end) {
        QueryWrapper<CountEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(CountEntity::getEui, eui)
                .gt(CountEntity::getId, start).lt(CountEntity::getId, end)
                .orderByDesc(CountEntity::getId)
                .last("limit 1");
        return countMapper.selectOne(wrapper);
    }

    private CountEntity getFirstInRange(String eui, Date start, Date end) {
        QueryWrapper<CountEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(CountEntity::getEui, eui)
                .gt(CountEntity::getCreateTime, start).lt(CountEntity::getCreateTime, end)
                .orderByAsc(CountEntity::getCreateTime)
                .orderByAsc(CountEntity::getId)
                .last("limit 1");
        return countMapper.selectOne(wrapper);
    }

    private CountEntity getLastBetweenStartEnd(String eui, Date start, Date end) {
        LambdaQueryWrapper<CountEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CountEntity::getEui, eui)
                .ge(CountEntity::getCreateTime, start)
                .lt(CountEntity::getCreateTime, end)
                .orderByDesc(CountEntity::getCreateTime)
                .orderByDesc(CountEntity::getId)
                .last("limit 1");
        return countMapper.selectOne(wrapper);
    }

    private CountEntity getLastBetweenIdEnd(String eui, Integer countId, Date end) {
        QueryWrapper<CountEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(CountEntity::getEui, eui)
                .ge(CountEntity::getId, countId)
                .lt(CountEntity::getCreateTime, end)
                .orderByDesc(CountEntity::getCreateTime)
                .orderByDesc(CountEntity::getId)
                .last("limit 1");
        return countMapper.selectOne(wrapper);
    }


}
