package com.yelink.dfs.service.impl.target.device;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.shift.ShiftDTO;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.shift.ShiftService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 通用的能耗基础类
 * @author zengzhengfu
 */
@Slf4j
public abstract class BaseConsumptionConstantImpl implements MethodService {
    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Resource
    private CommonService commonService;
    @Resource
    private IndicatorService indicatorService;
    @Resource
    private ShiftService shiftService;
    @Resource
    private DictService dictService;
    @Resource
    private DeviceService deviceService;
    /**
     * 获取自身的指标名 TargetConst.DAILY_ENERGY_CONSUMPTION
     * @return 自身的指标名
     */
    public abstract String originTargetName();

    /**
     * 处理指标
     * @param entity 设备
     * @param shift 班次
     * @param now 当前时间
     * @param recordDate 记录时间
     * @param calIncrement 假数据入口
     */
    public abstract void dealTarget(DeviceEntity entity, ShiftDTO shift, Date now, Date recordDate, CalIncrement calIncrement);



    /**
     * 查询该设备最新能耗的 前一条能耗
     */
    private IndicatorEntityDTO getPenultimateRecord(IndicatorEntityDTO latestTargetValue, Integer deviceId, String targetName) {
        if (latestTargetValue == null) {
            return null;
        }
        String key = "DEVICE_TARGET:" + deviceId + "_" + targetName + "_penultimate_record";
        IndicatorEntityDTO penultimateTargetValue;
        String dtoJson = redisTemplate.opsForValue().get(key);
        if (StringUtils.isNotBlank(dtoJson)) {
            penultimateTargetValue = JSON.parseObject(dtoJson, IndicatorEntityDTO.class);
        } else {
            // 倒数第二条应该是当前最新能耗记录时间上面的前一条，而不是最新倒数第二条
            String time = latestTargetValue.getTime();
            IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(targetName);
            String fieldName = dto.getFieldName();
            String tableName = dto.getTableName();

            penultimateTargetValue = indicatorService.getNewValByTime(tableName, fieldName, deviceId, DateUtil.parse(time, DateUtil.DATETIME_FORMAT));
        }
        // 最后需要将最新的放进缓存作为下一次执行的倒数第二条
        redisTemplate.opsForValue().set(key, JSON.toJSONString(latestTargetValue));
        return penultimateTargetValue;
    }

    public CalIncrement calIncrement(Integer deviceId, String targetName) {
        IndicatorEntityDTO latestTargetValue = commonService.getLatestTargetValue(deviceId, targetName);
        double currentVal = 0.0;
        if (latestTargetValue != null) {
            currentVal = Double.parseDouble(latestTargetValue.getDataVal());
        }

        // 查询该设备最新能耗的 前一条能耗
        IndicatorEntityDTO penultimateTargetValue = getPenultimateRecord(latestTargetValue, deviceId, targetName);
        double beforeEpt = 0.0;
        if (latestTargetValue != null) {
            beforeEpt = Double.parseDouble(penultimateTargetValue.getDataVal());
        }
        //算出增量,小于0则去0
        double increment = BigDecimal.valueOf(currentVal).subtract(BigDecimal.valueOf(beforeEpt)).doubleValue();
        increment = increment < 0 ? 0 : increment;
        return CalIncrement.builder()
                .currentVal(currentVal)
                .increment(increment)
                .latestTargetValue(latestTargetValue)
                .penultimateTargetValue(penultimateTargetValue)
                .build();
    }


    @Builder
    @Data
    public static class CalIncrement {
        private Double currentVal;
        private Double increment;
        private IndicatorEntityDTO penultimateTargetValue;
        private IndicatorEntityDTO latestTargetValue;
    }

    public void dealFromBeginTime(TargetModelEntity targetModel) {
        //查询当前时间班次
        ShiftDTO shift = shiftService.getShitByCurrentTime();

        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);

        //拿到对应模块下的所有设备
        List<DeviceEntity> list = deviceService.lambdaQuery().eq(DeviceEntity::getModelId, targetModel.getModelId()).list();
        for (DeviceEntity entity : list) {
            dealTarget(entity, shift, now, recordDate, null);
        }
    }

    public void dealFromZeroHour(TargetModelEntity targetModel) {
        ShiftDTO shift = shiftService.getShitByCurrentTime();
        Date now = new Date();
        Date todayBeginTime = DateUtil.getDayBegin(now);

        //拿到对应模块下的所有设备
        List<DeviceEntity> list = deviceService.lambdaQuery().eq(DeviceEntity::getModelId, targetModel.getModelId()).list();
        for (DeviceEntity entity : list) {
            dealTarget(entity, shift, now, todayBeginTime, null);
        }
    }
}
