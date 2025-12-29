package com.yelink.dfs.service.impl.target.device;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.target.DeviceStateCommonService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * 工位指标处理
 * 所有的key都是model(大写)+target中缀+id
 *
 * @author zengzhengfu
 * @Date 2021-03-03 15:47
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.DEVICE_STATE_BY_REPORT)
public class DeviceStateByReportImpl implements MethodService {

    private DeviceMapper deviceMapper;
    private DictService dictService;
    private DeviceStateCommonService deviceStateCommonService;

    /**
     * 用于手工上报设备状态时统计
     * 工作、暂停、停止时长
     *
     * @param targetModel
     */
    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        String recordDateStr = DateUtil.format(recordDate, DateUtil.DATE_FORMAT);
        Date outputBeginTime = dictService.getDayOutputBeginTime(now);

        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);

        for (DeviceEntity entity : list) {
            deviceStateCommonService.dealDeviceStateAndDuration(targetModel, recordDateStr, outputBeginTime, now, entity.getState(), entity);
        }
    }



}
