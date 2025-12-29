package com.yelink.dfs.service.impl.alarm;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.alarm.AlarmClassifyDescEnum;
import com.yelink.dfs.constant.event.EventClassifyDescEnum;
import com.yelink.dfs.entity.alarm.AlarmClassifyEntity;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmDetailDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmOldDetailDTO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.event.EventClassifyEntity;
import com.yelink.dfs.entity.event.EventRecordEntity;
import com.yelink.dfs.entity.event.dto.EventDetailDTO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.service.alarm.AlarmClassifyService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.event.EventClassifyService;
import com.yelink.dfs.service.event.EventRecordService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 处理告警和事件管理旧事件的json字段问题
 * 只在系统启动执行一次,执行之后,再启动会查询字典表,有记录则不会执行
 *
 * @author yejiarun
 * @Date 2021-11-02 19:22
 */
@Service
public class AlarmAndEventConvertServiceImpl implements ApplicationRunner {

    @Autowired
    private AlarmService alarmService;
    @Autowired
    private AlarmClassifyService alarmClassifyService;
    @Autowired
    private EventRecordService eventRecordService;
    @Autowired
    private EventClassifyService eventClassifyService;
    @Autowired
    private DictService dictService;
    @Autowired
    private GridService gridService;
    @Autowired
    private WorkOrderService workOrderService;
    @Autowired
    private ProductionLineService productionLineService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private MaterialService materialService;


    @Override
    public void run(ApplicationArguments args) {
        convertEventOldValue();
        convertAlarmOldValue();
    }

    /**
     * ########################车间
     *
     * @return
     */
    private GridEntity getGridById(Integer id) {
        return gridService.getById(id);
    }

    /**
     * ########################产线
     *
     * @return
     */
    private ProductionLineEntity getLineById(Integer id) {
        return productionLineService.getById(id);
    }

    /**
     * ########################设备
     *
     * @return
     */
    private DeviceEntity getDeviceById(Integer id) {
        return deviceService.getById(id);
    }

    /**
     * ########################工单
     *
     * @return
     */
    private WorkOrderEntity getWorkOrderById(Integer id) {
        WorkOrderEntity workOrderEntity = workOrderService.getById(id);
        if (Objects.isNull(workOrderEntity)) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_ID_SELECT_FAIL.fmtDes(id));
        }
        return workOrderEntity;
    }

    /**
     * ########################物料
     *
     * @return
     */
    private MaterialEntity getMaterialById(Integer id) {
        return materialService.getById(id);
    }

    /**
     * ################################告警########################################
     * 处理告警旧数据
     *
     * @param
     * @return
     */
    private void convertAlarmOldValue() {
        //获取标识
        String name = "转换告警旧数据";
        String type = "alarmOldValue";
        String code = "convertAlarmOldValue";
        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getName, name)
                .eq(DictEntity::getType, type)
                .eq(DictEntity::getCode, code)
                .last("limit 1");
        DictEntity one = dictService.getOne(wrapper);
        if (one != null) {
            return;
        }
        //查询旧值
        LambdaQueryWrapper<AlarmEntity> alarmWrapper = new LambdaQueryWrapper<>();
        alarmWrapper.isNotNull(AlarmEntity::getAlarmDetail)
                .isNotNull(AlarmEntity::getAlarmClassifyId);
        List<AlarmEntity> list = alarmService.list(alarmWrapper);
        //查询告警定义
        List<Integer> alarmClassifyIds = list.stream().filter(o -> StringUtils.isNotBlank(o.getAlarmDetail()))
                .map(AlarmEntity::getAlarmClassifyId).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(alarmClassifyIds)) {
            dictService.save(DictEntity.builder().name(name).type(type).code(code).build());
            return;
        }
        List<AlarmClassifyEntity> classifyEntities = alarmClassifyService.listByIds(alarmClassifyIds);
        //处理告警定义字段
        Map<Integer, List<AlarmDetailDTO>> detailMap = classifyEntities.stream().filter(o -> StringUtils.isNotBlank(o.getAlarmClassifyDesc()))
                .collect(Collectors.toMap(AlarmClassifyEntity::getAlarmClassifyId,
                        o -> JSON.parseArray(o.getAlarmClassifyDesc(), AlarmDetailDTO.class)));
        //处理旧事件
        for (AlarmEntity alarmEntity : list) {
            List<AlarmDetailDTO> dtos = detailMap.get(alarmEntity.getAlarmClassifyId());
            if (dtos == null) {
                continue;
            }
            List<AlarmOldDetailDTO> oldDetails = JSON.parseArray(alarmEntity.getAlarmDetail(), AlarmOldDetailDTO.class);
            if (CollectionUtils.isEmpty(oldDetails)) {
                continue;
            }
            convertOldValueForAlarm(dtos, oldDetails);
            String jsonString = JSON.toJSONString(dtos);
            alarmEntity.setAlarmDetail(jsonString);
        }
        alarmService.updateBatchById(list);
        //保存标识
        dictService.save(DictEntity.builder().name(name).type(type).code(code).build());
    }

    private void convertOldValueForAlarm(List<AlarmDetailDTO> dtos, List<AlarmOldDetailDTO> oldDetails) {
        //旧值的ename是model
        Map<String, AlarmOldDetailDTO> oldDetailMap = oldDetails.stream()
                .collect(Collectors.toMap(AlarmOldDetailDTO::getEname, o -> o, (o1, o2) -> o2.getId() != null ? o2 : o1));
        //新字段list也按model分组
        Map<String, List<AlarmDetailDTO>> map = dtos.stream().collect(Collectors.groupingBy(AlarmDetailDTO::getModel));
        for (Map.Entry<String, List<AlarmDetailDTO>> entry : map.entrySet()) {
            String model = entry.getKey();
            AlarmOldDetailDTO dto = oldDetailMap.get(model);
            if (dto == null) {
                continue;
            }
            List<AlarmDetailDTO> dtoList = entry.getValue();
            setValueForAlarmList(dtoList, dto);
        }
    }

    private void setValueForAlarmList(List<AlarmDetailDTO> dtoList, AlarmOldDetailDTO dto) {
        String ename = dto.getEname();
        Integer id = dto.getId();
        HashMap<String, String> map = new HashMap<>();
        if (AlarmClassifyDescEnum.GRID_ID.getModel().equals(ename)) {
            GridEntity entity = getGridById(id);
            if (entity == null) {
                return;
            }
            map.put(AlarmClassifyDescEnum.GRID_ID.getEname(), String.valueOf(entity.getGid()));
            map.put(AlarmClassifyDescEnum.GRID_NAME.getEname(), entity.getGname());
            map.put(AlarmClassifyDescEnum.GRID_CODE.getEname(), entity.getGcode());
        }
        if (AlarmClassifyDescEnum.LINE_ID.getModel().equals(ename)) {
            ProductionLineEntity entity = getLineById(id);
            if (entity == null) {
                return;
            }
            map.put(AlarmClassifyDescEnum.LINE_ID.getEname(), String.valueOf(entity.getProductionLineId()));
            map.put(AlarmClassifyDescEnum.LINE_NAME.getEname(), entity.getName());
            map.put(AlarmClassifyDescEnum.LINE_CODE.getEname(), entity.getProductionLineCode());
        }
//        if (AlarmClassifyDescEnum.DEVICE_ID.getModel().equals(ename)) {
//            DeviceEntity entity = getDeviceById(id);
//            if (entity == null) {
//                return;
//            }
//            map.put(AlarmClassifyDescEnum.DEVICE_ID.getEname(), String.valueOf(entity.getDeviceId()));
//            map.put(AlarmClassifyDescEnum.DEVICE_NAME.getEname(), entity.getDeviceName());
//            map.put(AlarmClassifyDescEnum.DEVICE_CODE.getEname(), entity.getDeviceCode());
//        }
        if (AlarmClassifyDescEnum.WORK_ORDER_NUMBER.getModel().equals(ename)) {
//            WorkOrderEntity entity = getWorkOrderById(id);
//            if (entity == null) {
//                return;
//            }
//            map.put(AlarmClassifyDescEnum.WORK_ORDER_ID.getEname(), String.valueOf(entity.getWorkOrderId()));
//            map.put(AlarmClassifyDescEnum.WORK_ORDER_NAME.getEname(), entity.getWorkOrderName());
            map.put(AlarmClassifyDescEnum.WORK_ORDER_NUMBER.getEname(), ename);
        }
        if (AlarmClassifyDescEnum.MATERIAL_CODE.getModel().equals(ename)) {
            MaterialEntity entity = getMaterialById(id);
            if (entity == null) {
                return;
            }
//            map.put(AlarmClassifyDescEnum.MATERIAL_ID.getEname(), String.valueOf(entity.getId()));
            map.put(AlarmClassifyDescEnum.MATERIAL_NAME.getEname(), entity.getName());
            map.put(AlarmClassifyDescEnum.MATERIAL_CODE.getEname(), entity.getCode());
//            map.put(AlarmClassifyDescEnum.MATERIAL_STANDARD.getEname(), entity.getStandard());
        }
        if (AlarmClassifyDescEnum.ABNORMAL_INFORMATION.getModel().equals(ename)) {
            map.put(AlarmClassifyDescEnum.ABNORMAL_INFORMATION.getEname(), dto.getName());
        }
        dtoList.forEach(o -> o.setValue(map.get(o.getEname())));
    }

    /**
     * ################################事件管理########################################
     * 处理事件管理旧数据
     *
     * @param
     * @return
     */
    private void convertEventOldValue() {
        //获取标识
        String name = "转换事件管理旧数据";
        String type = "eventOldValue";
        String code = "convertEventOldValue";
        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getName, name)
                .eq(DictEntity::getType, type)
                .eq(DictEntity::getCode, code)
                .last("limit 1");
        DictEntity one = dictService.getOne(wrapper);
        if (one != null) {
            return;
        }
        //查询旧值
        LambdaQueryWrapper<EventRecordEntity> alarmWrapper = new LambdaQueryWrapper<>();
        alarmWrapper.isNotNull(EventRecordEntity::getEventDetail)
                .isNotNull(EventRecordEntity::getEventClassifyId);
        List<EventRecordEntity> list = eventRecordService.list(alarmWrapper);
        //查询事件定义
        List<Integer> eventClassifyIds = list.stream().filter(o -> StringUtils.isNotBlank(o.getEventDetail()))
                .map(EventRecordEntity::getEventClassifyId).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(eventClassifyIds)) {
            dictService.save(DictEntity.builder().name(name).type(type).code(code).build());
            return;
        }
        List<EventClassifyEntity> classifyEntities = eventClassifyService.listByIds(eventClassifyIds);
        //处理事件定义字段
        Map<Integer, List<EventDetailDTO>> detailMap = classifyEntities.stream().filter(o -> StringUtils.isNotBlank(o.getEventClassifyDesc()))
                .collect(Collectors.toMap(EventClassifyEntity::getId,
                        o -> JSON.parseArray(o.getEventClassifyDesc(), EventDetailDTO.class)));
        //处理旧事件
        for (EventRecordEntity recordEntity : list) {
            List<EventDetailDTO> dtos = detailMap.get(recordEntity.getEventClassifyId());
            if (dtos == null) {
                continue;
            }
            //事件管理里保存的也是这几个字段,就用AlarmOldDetailDTO吧
            List<AlarmOldDetailDTO> oldDetails = JSON.parseArray(recordEntity.getEventDetail(), AlarmOldDetailDTO.class);
            if (CollectionUtils.isEmpty(oldDetails)) {
                continue;
            }
            convertOldValueForEvent(dtos, oldDetails);
            String jsonString = JSON.toJSONString(dtos);
            recordEntity.setEventDetail(jsonString);
        }
        eventRecordService.updateBatchById(list);
        //保存标识
        dictService.save(DictEntity.builder().name(name).type(type).code(code).build());
    }

    /**
     * 将旧数据放入新数据中
     *
     * @param dtos
     * @param oldDetails
     */
    private void convertOldValueForEvent(List<EventDetailDTO> dtos, List<AlarmOldDetailDTO> oldDetails) {
        //旧值的ename是model
        Map<String, AlarmOldDetailDTO> oldDetailMap = oldDetails.stream()
                .collect(Collectors.toMap(AlarmOldDetailDTO::getEname, o -> o, (o1, o2) -> o2.getId() != null ? o2 : o1));
        //新字段list也按model分组
        Map<String, List<EventDetailDTO>> map = dtos.stream().filter(o -> StringUtils.isNotBlank(o.getModel()))
                .collect(Collectors.groupingBy(EventDetailDTO::getModel));
        for (Map.Entry<String, List<EventDetailDTO>> entry : map.entrySet()) {
            String model = entry.getKey();
            AlarmOldDetailDTO dto = oldDetailMap.get(model);
            if (dto == null) {
                continue;
            }
            List<EventDetailDTO> dtoList = entry.getValue();
            setValueForEventList(dtoList, dto);
        }
    }

    private void setValueForEventList(List<EventDetailDTO> dtoList, AlarmOldDetailDTO dto) {
        String ename = dto.getEname();
        Integer id = dto.getId();
        HashMap<String, String> map = new HashMap<>();
        if (EventClassifyDescEnum.GRID_ID.getModel().equals(ename)) {
            GridEntity entity = getGridById(id);
            if (entity == null) {
                return;
            }
            map.put(EventClassifyDescEnum.GRID_ID.getEname(), String.valueOf(entity.getGid()));
            map.put(EventClassifyDescEnum.GRID_NAME.getEname(), entity.getGname());
            map.put(EventClassifyDescEnum.GRID_CODE.getEname(), entity.getGcode());
        }
        if (EventClassifyDescEnum.LINE_ID.getModel().equals(ename)) {
            ProductionLineEntity entity = getLineById(id);
            if (entity == null) {
                return;
            }
            map.put(EventClassifyDescEnum.LINE_ID.getEname(), String.valueOf(entity.getProductionLineId()));
            map.put(EventClassifyDescEnum.LINE_NAME.getEname(), entity.getName());
            map.put(EventClassifyDescEnum.LINE_CODE.getEname(), entity.getProductionLineCode());
        }
        if (EventClassifyDescEnum.DEVICE_ID.getModel().equals(ename)) {
            DeviceEntity entity = getDeviceById(id);
            if (entity == null) {
                return;
            }
            map.put(EventClassifyDescEnum.DEVICE_ID.getEname(), String.valueOf(entity.getDeviceId()));
            map.put(EventClassifyDescEnum.DEVICE_NAME.getEname(), entity.getDeviceName());
            map.put(EventClassifyDescEnum.DEVICE_CODE.getEname(), entity.getDeviceCode());
        }
        if (EventClassifyDescEnum.WORK_ORDER_ID.getModel().equals(ename)) {
            WorkOrderEntity entity = getWorkOrderById(id);
            if (entity == null) {
                return;
            }
            map.put(EventClassifyDescEnum.WORK_ORDER_ID.getEname(), String.valueOf(entity.getWorkOrderId()));
            map.put(EventClassifyDescEnum.WORK_ORDER_NAME.getEname(), entity.getWorkOrderName());
            map.put(EventClassifyDescEnum.WORK_ORDER_NUMBER.getEname(), entity.getWorkOrderNumber());
        }
        if (EventClassifyDescEnum.MATERIAL_ID.getModel().equals(ename)) {
            MaterialEntity entity = getMaterialById(id);
            if (entity == null) {
                return;
            }
            map.put(EventClassifyDescEnum.MATERIAL_ID.getEname(), String.valueOf(entity.getId()));
            map.put(EventClassifyDescEnum.MATERIAL_NAME.getEname(), entity.getName());
            map.put(EventClassifyDescEnum.MATERIAL_CODE.getEname(), entity.getCode());
            map.put(EventClassifyDescEnum.MATERIAL_STANDARD.getEname(), entity.getStandard());
        }
        if (EventClassifyDescEnum.ABNORMAL_INFORMATION.getModel().equals(ename)) {
            map.put(EventClassifyDescEnum.ABNORMAL_INFORMATION.getEname(), dto.getName());
        }
        if (EventClassifyDescEnum.REMARK.getModel().equals(ename)) {
            map.put(EventClassifyDescEnum.REMARK.getEname(), dto.getName());
        }
        dtoList.forEach(o -> o.setValue(map.get(o.getEname())));
    }
}
