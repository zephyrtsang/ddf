package com.yelink.dfs.service.impl.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmVo;
import com.yelink.dfs.entity.alarm.dto.ScreenDeviceAlarmVo;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.device.vo.ScreenRecordDeviceOeeVo;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.screen.ConfigYzjScreenEntity;
import com.yelink.dfs.entity.screen.dto.ScreenDeviceDTO;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfs.entity.target.dto.RecordManualCollectionDTO;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.entity.target.record.RecordManualCollectionEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.screen.ConfigYzjScreenMapper;
import com.yelink.dfs.mapper.target.TargetThresholdMapper;
import com.yelink.dfs.open.v1.device.dto.DeviceOeeChartDTO;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.screen.YangtzeRiverService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.record.RecordDeviceOeeService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.vo.ScreenTargetModelVo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Shawn
 * @description: 处理1.6扬子江大屏逻辑
 * @time 2021/6/3 11:26
 */
@Service
@AllArgsConstructor
@Slf4j
public class YangtzeRiverServiceImpl implements YangtzeRiverService {
    private DictService dictService;
    private IndicatorService indicatorService;
    private DeviceService deviceService;
    private AlarmService alarmService;
    private RecordDeviceOeeService recordDeviceOeeService;
    private ConfigYzjScreenMapper configYzjScreenMapper;
    private SysUserService userService;
    private TargetDictService targetDictService;
    private TargetModelService targetModelService;
    private TargetThresholdMapper targetThresholdMapper;
    private ModelService modelService;

    @Override
    public Object getIndicatorChart(Integer deviceId, String targetName) {
        Map<String, Object> resultMap = new HashMap<>(2);
        //自动采集指标
        //获取最近十五分钟数据，一分钟一条
        String deviceCode = deviceService.getDeviceByRedis(deviceId).getDeviceCode();
        List<IndicatorEntityDTO> indicatorEntityDTOList = indicatorService.getRecordInmMinute(deviceCode, targetName);
        //排序
        indicatorEntityDTOList.sort(Comparator.comparing(IndicatorEntityDTO::getTime));
        //获取参考值
        Map<String, String> referenceMap = indicatorService.getReference(deviceId, targetName);
        if (!referenceMap.isEmpty()) {
            resultMap.putAll(referenceMap);
        }
        //获取单位
        QueryWrapper<TargetDictEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TargetDictEntity::getTargetName, targetName);
        TargetDictEntity targetDictEntity = targetDictService.getOne(queryWrapper);
        if (targetDictEntity != null) {
            resultMap.put("unit", targetDictEntity.getUnit());
        }
        resultMap.put("val", indicatorEntityDTOList);
        resultMap.put("name", targetName);
        return resultMap;
    }

    /**
     * 获取多指标图表
     *
     * @param deviceId
     * @param targetNames
     * @return
     */
    @Override
    public Object getIndicatorCharts(Integer deviceId, String targetNames) {
        String[] targetNameList = targetNames.split(Constant.SEP);
        List<Object> objectList = new ArrayList<>();
        for (String targetName : targetNameList) {
            objectList.add(this.getIndicatorChart(deviceId, targetName));
        }
        return objectList;
    }

    @Override
    public Map<String, ScreenRecordDeviceOeeVo> getOEE(Integer deviceId) {
        // 获取当天时间
        Date endDate = DateUtil.dateSub(new Date());
        Date startDate = DateUtil.addDate(endDate, -7);
        Map<String, MetricsDeviceOeeEntity> oeeLine = recordDeviceOeeService.getOeeChart(
            DeviceOeeChartDTO.builder()
                .deviceId(deviceId)
                .dateType(Constant.DATE_TYPE_DAY)
                .start(startDate)
                .end(endDate)
                .build()
        );
        Map<String, ScreenRecordDeviceOeeVo> map = new HashMap<>();
        for (Map.Entry<String, MetricsDeviceOeeEntity> oeeEntityEntry : oeeLine.entrySet()) {
            ScreenRecordDeviceOeeVo oeeVo = JSONObject.parseObject(JSON.toJSONString(oeeEntityEntry.getValue()), ScreenRecordDeviceOeeVo.class);
            map.put(oeeEntityEntry.getKey(), oeeVo);
        }
        return map;
    }

    @Override
    public List<ScreenDeviceDTO> getTarget(ConfigYzjScreenEntity configYzjScreenEntity, Date time) {
        List<ScreenDeviceDTO> screenDeviceDTOS = new ArrayList<>();
        LambdaQueryWrapper<DeviceEntity> deviceWrapper = new LambdaQueryWrapper<>();
        deviceWrapper.eq(DeviceEntity::getDeviceId, configYzjScreenEntity.getDeviceId());
        DeviceEntity deviceEntity = deviceService.getOne(deviceWrapper);
        List<TargetModelEntity> targetModelList = new ArrayList<>();
        // 获取自动指标、告警信息
        getAutoTarget(deviceEntity, configYzjScreenEntity, targetModelList, time);
        // 获取当天工单的手动指标
        getManualTarget(configYzjScreenEntity, screenDeviceDTOS, deviceEntity, targetModelList, time);
        return screenDeviceDTOS;
    }

    private void getManualTarget(ConfigYzjScreenEntity configYzjScreenEntity, List<ScreenDeviceDTO> screenDeviceDTOS, DeviceEntity deviceEntity, List<TargetModelEntity> targetModelList, Date time) {
        List<Integer> deviceIdList = new ArrayList<>();
        deviceIdList.add(configYzjScreenEntity.getDeviceId());
        // 过滤得到配置表的指标
        String[] split = configYzjScreenEntity.getTargetName().split(",");
        for (String targetEname : split) {
            // 判断是否存在该指标
            Object o = judgeExistTarget(configYzjScreenEntity, targetEname);
            if (o instanceof DictEntity) {
                // 当天同一个设备有且只有一条数据
                List<RecordManualCollectionEntity> manualCollectionOnDay = configYzjScreenMapper.getManualCollectionOnDay(new Date(), deviceIdList);
                if (!CollectionUtils.isEmpty(manualCollectionOnDay)) {
                    // 解析json数据
                    RecordManualCollectionEntity manualCollectionEntity = manualCollectionOnDay.get(0);
                    JSONArray jsonArray = JSONArray.parseArray(manualCollectionEntity.getReportContent());
                    List<RecordManualCollectionDTO> dtos = JSON.parseArray(jsonArray.toJSONString(), RecordManualCollectionDTO.class);
                    for (RecordManualCollectionDTO dto : dtos) {
                        if (dto.getEname().equals(targetEname)) {
                            TargetModelEntity entity = TargetModelEntity.builder()
                                    .targetCnname(dto.getName())
                                    .targetValue(String.valueOf(dto.getValue()))
                                    .unit(dto.getUnit())
                                    .targetCollectionType(Constant.MANUAL_COLLECTION_TARGET)
                                    .build();
                            targetModelList.add(entity);
                        }
                    }
                }
            }
        }
        List<ScreenTargetModelVo> modelVoList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(targetModelList)) {
            modelVoList = JSON.parseArray(JSON.toJSONString(targetModelList), ScreenTargetModelVo.class);
        }
        ScreenDeviceDTO screenDeviceDTO = ScreenDeviceDTO.builder()
                .deviceName(deviceEntity.getDeviceName())
                .deviceStateName(DevicesStateEnum.getNameByCode(deviceEntity.getState()))
                .deviceState(deviceEntity.getState())
                .targetList(modelVoList)
                .build();
        screenDeviceDTOS.add(screenDeviceDTO);
    }

    private Object judgeExistTarget(ConfigYzjScreenEntity configYzjScreenEntity, String targetEname) {
        LambdaQueryWrapper<TargetModelEntity> tmWrapper = new LambdaQueryWrapper<>();
        tmWrapper.eq(TargetModelEntity::getTargetName, targetEname)
                .eq(TargetModelEntity::getModelId, configYzjScreenEntity.getModelId());
        TargetModelEntity targetModelEntity = targetModelService.getOne(tmWrapper);
        if (targetModelEntity == null) {
            LambdaQueryWrapper<DictEntity> dictWrapper = new LambdaQueryWrapper<>();
            dictWrapper.eq(DictEntity::getDes, configYzjScreenEntity.getModelId())
                    .eq(DictEntity::getCode, targetEname);
            DictEntity dictEntity = dictService.getOne(dictWrapper);
            if (dictEntity == null) {
                throw new ResponseException(RespCodeEnum.NOT_EXIST_TARGET.getMsgDes() + ":" + targetEname);
            }
            return dictEntity;
        }
        return targetModelEntity;
    }

    @Override
    public ScreenDeviceAlarmVo getAlarm(Integer deviceId) {
        List<AlarmVo> list = new ArrayList<>();
        // 获取设备状态
        LambdaQueryWrapper<DeviceEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(DeviceEntity::getDeviceId, deviceId);
        DeviceEntity deviceEntity = deviceService.getOne(qw);
        Page<AlarmEntity> page = alarmService.getFaultAlarmList(null, null, null,
                null, null, deviceId, null, null, true);
        for (AlarmEntity alarmEntity : page.getRecords()) {
            AlarmVo vo = AlarmVo.builder()
                    .reportTime(alarmEntity.getAlarmReportTime())
                    .duration(alarmEntity.getDuration())
                    .alarmLevel(Integer.valueOf(alarmEntity.getAlarmLevel()))
                    .alarmLevelName(alarmEntity.getAlarmLevelName())
                    .alarmName(alarmEntity.getAlarmDes())
                    .dealNickName(alarmEntity.getDealNickName()).build();
            list.add(vo);
        }
        return ScreenDeviceAlarmVo.builder()
                .deviceName(deviceEntity.getDeviceName())
                .deviceStateName(DevicesStateEnum.getNameByCode(deviceEntity.getState()))
                .vos(list).build();
    }


    @Override
    public List<SysUserEntity> getUserList(String userNames) {
        if (StringUtils.isBlank(userNames)) {
            return new ArrayList<>();
        }
        List<String> userNickNames = Arrays.asList(userNames.split(Constant.SEP));
        return userService.lambdaQuery().in(SysUserEntity::getNickname, userNickNames).list();
    }

    @Override
    public List<ModelEntity> getMonitorScreenList() {
        List<ModelEntity> list = new ArrayList<>();
        List<ModelEntity> lineList = modelService.getListByType(ModelEnum.LINE);
        List<ModelEntity> gridList = modelService.getListByType(ModelEnum.GRID);
        list.addAll(lineList);
        list.addAll(gridList);
        return list;
    }

    @Override
    public Double getLastOeeByDeviceId(Integer deviceId, Date date) {
        MetricsDeviceOeeEntity oeeEntity = recordDeviceOeeService.getOneByDate(deviceId, dictService.getRecordDate(date));
        if (oeeEntity == null) {
            return null;
        }
        return oeeEntity.getOee();
    }


    /**
     * 获取实例设备的指标信息
     */
    private void getAutoTarget(DeviceEntity deviceEntity, ConfigYzjScreenEntity configYzjScreenEntity,
                               List<TargetModelEntity> targetModelList, Date time) {
        IndicatorEntityDTO dto;
        // 过滤得到配置表的指标
        String[] split = configYzjScreenEntity.getTargetName().split(",");
        for (String targetEname : split) {
            Object o = judgeExistTarget(configYzjScreenEntity, targetEname);
            if (o instanceof TargetModelEntity) {
                IndicatorEntityDTO tableDTO = indicatorService.getFieldNameAndTableName(targetEname);
                String fieldName = tableDTO.getFieldName();
                String tableName = tableDTO.getTableName();
                if (time == null) {
                    dto = indicatorService.getNewVal(tableName, fieldName, deviceEntity.getDeviceId());
                } else {
                    dto = indicatorService.getNewValByTime(tableName, fieldName, deviceEntity.getDeviceId(), time);
                }
                if (dto != null) {
                    //找到单位
                    LambdaQueryWrapper<TargetDictEntity> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(TargetDictEntity::getTargetName, targetEname);
                    TargetDictEntity targetDictEntity = targetDictService.getOne(wrapper);
                    //找到阈值
                    LambdaQueryWrapper<TargetThresholdEntity> targetThresholdWrapper = new LambdaQueryWrapper<>();
                    targetThresholdWrapper.eq(TargetThresholdEntity::getTargetName, targetEname);
                    targetThresholdWrapper.eq(TargetThresholdEntity::getModelId, configYzjScreenEntity.getModelId());
                    targetThresholdWrapper.eq(TargetThresholdEntity::getInstanceId, configYzjScreenEntity.getDeviceId());
                    TargetThresholdEntity targetThresholdEntity = targetThresholdMapper.selectOne(targetThresholdWrapper);

                    TargetModelEntity entity = TargetModelEntity.builder()
                            .targetCnname(targetDictEntity.getTargetCnname())
                            .targetValue(dto.getDataVal())
                            .unit(targetDictEntity.getUnit())
                            .targetCollectionType(Constant.AUTO_COLLECTION_TARGET)
                            .build();
                    if (targetThresholdEntity != null) {
                        entity.setLowerLimit(targetThresholdEntity.getLowerLimit());
                        entity.setUpperLimit(targetThresholdEntity.getUpperLimit());
                    }
                    targetModelList.add(entity);
                }
            }
        }
    }

}
