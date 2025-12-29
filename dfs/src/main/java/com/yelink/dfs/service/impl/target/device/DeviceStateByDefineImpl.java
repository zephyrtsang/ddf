package com.yelink.dfs.service.impl.target.device;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.constant.target.TargetSymbolEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetStatusFormulaEntity;
import com.yelink.dfs.entity.target.vo.TargetStatusFormulaLogVO;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.dfs.service.target.DeviceStateCommonService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.TargetStatusFormulaService;
import com.yelink.dfs.utils.SensorValueTemp;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/1/13
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.DEVICE_STATE_BY_DEFINITION)
public class DeviceStateByDefineImpl implements MethodService {

    private DeviceMapper deviceMapper;
    private CommonService commonService;
    private TargetStatusFormulaService targetStatusFormulaService;
    private DictService dictService;
    private DeviceStateCommonService deviceStateCommonService;
    private DeviceSensorService deviceSensorService;
    private SensorService sensorService;
    private RedissonClient redissonClient;


    @Async
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deal(TargetModelEntity targetModel) {
        RLock lock = redissonClient.getLock(MethodConst.DEVICE_STATE_BY_DEFINITION + "_LOCK:" + targetModel.getId());
        try {
            if (lock.tryLock(0, 15, TimeUnit.SECONDS)) {
                Date now = new Date();
                Date outputBeginTime = dictService.getDayOutputBeginTime(now);
                Date recordDate = dictService.getRecordDate(now);
                String recordDateStr = DateUtil.format(recordDate, DateUtil.DATE_FORMAT);
                QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
                qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
                List<DeviceEntity> list = deviceMapper.selectList(qw);
                setExpireTime(targetModel);

                for (DeviceEntity entity : list) {
                    dealDeviceState(entity, targetModel, now, recordDateStr, outputBeginTime);
                }
            }
        } catch (Exception e) {
            log.error("处理设备状态指标的锁遇到问题: {}", e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    public void setExpireTime(TargetModelEntity targetModel) {
        //设置指标失效配置
        DictEntity one = dictService.lambdaQuery()
                .eq(DictEntity::getType, Constant.TARGET_EXPIRE_TIME)
                .eq(DictEntity::getCode, targetModel.getId()).one();
        targetModel.setExpireTime(one == null ? null : one.getValue());
        targetModel.setExpireTimeUnit(one == null ? null : one.getUnit());
    }


    private void dealDeviceState(DeviceEntity entity, TargetModelEntity targetModel, Date now, String recordDateStr, Date outputBeginTime) {
        log.info("【设备状态判定】设备id:{}.【开始】设备名称:{}", entity.getDeviceId(), entity.getDeviceName());
        int status;
        //2.通过指标模型的状态以及模型id获取关联表数据-运行状态
        List<TargetStatusFormulaEntity> runTargetStatusFormulaList = targetStatusFormulaService.getStatusFormulaEntityByIdAndStatus(DevicesStateEnum.RUNNING.getCode(), targetModel.getModelId());
        //3.通过指标模型的状态以及模型id获取关联表数据-待机状态
        List<TargetStatusFormulaEntity> notRunTargetStatusFormulaList = targetStatusFormulaService.getStatusFormulaEntityByIdAndStatus(DevicesStateEnum.SUSPEND.getCode(), targetModel.getModelId());
        //4.运行状态的list与设备指标最新值比较，判断是否在这个设置的范围中，得到最终的状态
        //5.待机状态的list与设备指标最新值比较，判断是否在这个设置的范围中，得到最终的状态
        //判断为哪个状态
        Integer deviceId = entity.getDeviceId();
        HashMap<String, SensorEntity> enameSensorMap = getEnameSensorMap(deviceId);
        if (existStatusByRelation(deviceId, runTargetStatusFormulaList, enameSensorMap, targetModel)) {
            status = DevicesStateEnum.RUNNING.getCode();
        } else if (existStatusByRelation(deviceId, notRunTargetStatusFormulaList, enameSensorMap, targetModel)) {
            status = DevicesStateEnum.SUSPEND.getCode();
        } else {
            status = DevicesStateEnum.STOP.getCode();
        }
        log.info("【设备状态判定】设备id:{}.【结束】设备名称:{}, 状态：{}", entity.getDeviceId(), entity.getDeviceName(), DevicesStateEnum.getNameByCode(status));
        deviceStateCommonService.dealDeviceStateAndDuration(targetModel, recordDateStr, outputBeginTime, now, status, entity);
    }

    /**
     * 判断设备状态
     *
     * @param deviceId
     * @param runTargetStatusFormulaList
     * @param targetModel
     */
    private Boolean existStatusByRelation(Integer deviceId, List<TargetStatusFormulaEntity> runTargetStatusFormulaList, HashMap<String, SensorEntity> enameSensorMap, TargetModelEntity targetModel) {
        List<TargetStatusFormulaEntity> runBooleanList = getBooleanByTargetStatusFormulaEntity(deviceId, runTargetStatusFormulaList, enameSensorMap, targetModel);
        boolean status;
        if (CollectionUtils.isEmpty(runBooleanList)) {
            status = false;
        } else {
            //判断list列表的长度是否大于1，避免出现数组下标越界
            if (runBooleanList.size() > 1) {
                status = runBooleanList.get(0).getFlag();
                for (int i = 1; i < runBooleanList.size(); i++) {
                    if (runBooleanList.get(i - 1).getTargetRelation().equals(TargetSymbolEnum.OR.getCode())) {
                        status = status | runBooleanList.get(i).getFlag();
                    } else {
                        status = status & runBooleanList.get(i).getFlag();
                    }
                }
            } else {
                status = runBooleanList.get(0).getFlag();
            }
        }
        logStatusRelation(runBooleanList, deviceId);
        return status;
    }

    private void logStatusRelation(List<TargetStatusFormulaEntity> runBooleanList, Integer deviceId) {
        List<TargetStatusFormulaLogVO> list = JacksonUtil.convertArray(runBooleanList, TargetStatusFormulaLogVO.class);
        log.info("【设备状态判定】设备id:{}.【结果集】关系链:{}", deviceId, JacksonUtil.toJSONString(list));
    }

    /**
     * 根据关联表对象和设备指标的最新值比较
     *
     * @param deviceId
     * @param targetStatusFormulaList
     * @param targetModel
     * @return
     */
    private List<TargetStatusFormulaEntity> getBooleanByTargetStatusFormulaEntity(Integer deviceId,
                                                                                  List<TargetStatusFormulaEntity> targetStatusFormulaList,
                                                                                  HashMap<String, SensorEntity> enameSensorMap, TargetModelEntity targetModel) {
        List<TargetStatusFormulaEntity> collect = new ArrayList<>();
        for (TargetStatusFormulaEntity targetStatusFormulaEntity : targetStatusFormulaList) {
            // 指标名称
            String ename = targetStatusFormulaEntity.getTargetName();
            String enameLowerCase = ename.toLowerCase();
            // 1.设备在线状态
            boolean exitSensor = false;
            SensorEntity targetForSensor = null;
            Boolean online = null;
            if (enameSensorMap.containsKey(enameLowerCase)) {
                exitSensor = true;
                targetForSensor = enameSensorMap.get(enameLowerCase);
                online = targetForSensor.getOnline();
                if (online == null) {
                    log.warn("【设备状态判定】设备id:{}.【对比】指标名称:{}对应采集器:{}, 在线状态尚未初始化, 用于计算可能存在误差", deviceId, ename, targetForSensor.getEui());
                }
            }
            if (!exitSensor) {
                log.info("【设备状态判定】设备id:{}.【对比】指标名称:{}对应的采集器不存在", deviceId, ename);
                targetStatusFormulaEntity.setFlag(false);
                collect.add(targetStatusFormulaEntity);
                continue;
            }
            // 未初始化或处于在线状态时， 才进行下一步获取最新指标值
            if (online != null && !online) {
                log.info("【设备状态判定】设备id:{}.【对比】指标名称:{}对应的采集器:{}, 处于离线状态", deviceId, ename, targetForSensor.getEui());
                targetStatusFormulaEntity.setFlag(false);
                collect.add(targetStatusFormulaEntity);
                continue;
            }

            //2.获取设备指标最新值
            IndicatorEntityDTO latestTargetValue = commonService.getLatestTargetValue(deviceId, ename);
            if (latestTargetValue == null) {
                log.info("【设备状态判定】设备id:{}.【对比】指标名称:{}, 没有获取到指标最新值", deviceId, ename);
                targetStatusFormulaEntity.setFlag(false);
                collect.add(targetStatusFormulaEntity);
                continue;
            }

            Date time = DateUtil.parseDateTime(latestTargetValue.getTime());
            if (time != null) {
                long interval = System.currentTimeMillis() - time.getTime();
                int configInterval = getConfigInterval(targetModel);
                if (interval > configInterval) {
                    long intervalMin = interval / 1000 / 60;
                    log.info("【设备状态判定】设备id:{}.【对比】指标名称:{}, 指标最新记录时间：{}，已有{}分钟未上报数据", deviceId, ename, time, intervalMin);
                    targetStatusFormulaEntity.setFlag(false);
                    collect.add(targetStatusFormulaEntity);
                    continue;
                }
            }

//            double dataVal = Double.parseDouble(latestTargetValue.getDataVal());
            // 设置传入的值是否在该范围内
            targetStatusFormulaService.setFlagInFormulaEntity(targetStatusFormulaEntity, latestTargetValue.getDataVal());
            collect.add(targetStatusFormulaEntity);
        }
        return collect;
    }

    public int getConfigInterval(TargetModelEntity targetModel) {
        String expireTime = targetModel.getExpireTime();
        String expireTimeUnit = targetModel.getExpireTimeUnit();
        //默认30分钟
        int configInterval = 30 * 60 * 1000;
        if (StringUtils.isNoneBlank(expireTime, expireTimeUnit)) {
            Integer expireTimeInt = Integer.valueOf(expireTime);
            if (expireTimeUnit.equals(Constant.HOUR)) {
                configInterval = expireTimeInt * 60 * 60 * 1000;
            } else if (expireTimeUnit.equals(Constant.MINUTE)) {
                configInterval = expireTimeInt * 60 * 1000;
            } else {
                configInterval = expireTimeInt * 1000;
            }
        }
        return configInterval;
    }

    private HashMap<String, SensorEntity> getEnameSensorMap(Integer deviceId) {
        // 由于指标对应采集器可能处于离线状态，此时的指标值将是不准确的，因此需要先判断采集器是否在线。不在线则直接赋予false
        // a) 查对应的采集器： deviceId -> sensor -> sensor_value -> ename(当前判断的设备指标)
        // b) 在线状态：sensor -> online
        List<String> euiList = deviceSensorService.getEuisByDeviceId(deviceId);
        List<SensorEntity> sensorList = sensorService.getListByEuis(euiList);
        // 某个设备下，指标名称:采集器的map
        HashMap<String, SensorEntity> enameSensorMap = new HashMap<>();
        for (SensorEntity sensor : sensorList) {
            List<SensorValueTemp> sensorValueList = JSON.parseArray(sensor.getSensorValue(), SensorValueTemp.class);
            if (!CollectionUtils.isEmpty(sensorValueList)) {
                // 统一转换成小写 （忽略大小写）
                sensorValueList.forEach(e -> enameSensorMap.put(Optional.ofNullable(e.getEname()).orElse("").toLowerCase(), sensor));
            }
        }
        return enameSensorMap;
    }

}
