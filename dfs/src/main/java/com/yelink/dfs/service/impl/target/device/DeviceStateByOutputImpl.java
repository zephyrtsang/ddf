package com.yelink.dfs.service.impl.target.device;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.target.DeviceStateCommonService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 设备状态指标
 * 通过采集器状态赋予
 *
 * @author shiqidi
 */
@Slf4j
@Service(MethodConst.DEVICE_STATE_BY_OUTPUT)
public class DeviceStateByOutputImpl implements MethodService {

    @Resource
    private DeviceService deviceService;
    @Resource
    private DictService dictService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private DeviceStateByDefineImpl deviceStateByDefine;
    @Resource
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

        List<DeviceEntity> devices = deviceService.getListByModelId(targetModel.getModelId());
        if (CollUtil.isEmpty(devices)) {
            return;
        }
        deviceStateByDefine.setExpireTime(targetModel);

        for (DeviceEntity device : devices) {
            Long timeMillis = (Long) redisTemplate.opsForValue().get(RedisKeyPrefix.getDeviceDayCountRefreshKey(device.getDeviceId()));
            if (timeMillis == null) {
                continue;
            }
            long interval = System.currentTimeMillis() - timeMillis;
            int configInterval = deviceStateByDefine.getConfigInterval(targetModel);
            int state;
            if (interval > configInterval) {
                state = DevicesStateEnum.STOP.getCode();
            } else if (interval > (configInterval / 2)) {
                state = DevicesStateEnum.SUSPEND.getCode();
            } else {
                state = DevicesStateEnum.RUNNING.getCode();
            }
            if (state != DevicesStateEnum.RUNNING.getCode()) {
                long intervalMin = interval / 1000 / 60;
                log.info("【设备状态根据产量变化判断】设备id:{}, 指标最新记录时间：{}，已有{}分钟未上报产量", device.getDeviceId(), DateUtil.formatDateTime(new Date(timeMillis)), intervalMin);
            }
            deviceStateCommonService.dealDeviceStateAndDuration(targetModel, recordDateStr, outputBeginTime, now, state, device);
        }
    }


}
