package com.yelink.dfs.service.impl.target.device;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.order.RecordDeviceDayCountEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.order.RecordDeviceDayCountService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/1/13
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.DAY_COUNT_CAL_BY_WORK_ORDER)
public class DeviceCountCalByWorkOrderImpl implements MethodService {

    private DeviceMapper deviceMapper;
    private DictService dictService;
    private RecordDeviceDayCountService recordDeviceDayCountService;


    @Async
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deal(TargetModelEntity targetModel) {
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        String recordDateStr = DateUtil.format(recordDate, DateUtil.DATE_FORMAT);
        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);
        for (DeviceEntity entity : list) {
            dealDeviceDayCount(entity, recordDateStr);
        }
    }


    private void dealDeviceDayCount(DeviceEntity entity, String recordDateStr) {
        RecordDeviceDayCountEntity dayCountEntity = recordDeviceDayCountService.lambdaQuery()
                .eq(RecordDeviceDayCountEntity::getDeviceId, entity.getDeviceId())
                .eq(RecordDeviceDayCountEntity::getTime, recordDateStr)
                .last("limit 1").one();
        if (dayCountEntity == null) {
            Date parse = DateUtil.parse(recordDateStr, DateUtil.DATE_FORMAT);
            RecordDeviceDayCountEntity build = RecordDeviceDayCountEntity.builder()
                    .deviceId(entity.getDeviceId())
                    .time(parse)
                    .build();
            recordDeviceDayCountService.save(build);
        }
    }


}
