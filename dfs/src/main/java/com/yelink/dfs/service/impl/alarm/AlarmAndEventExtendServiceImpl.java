package com.yelink.dfs.service.impl.alarm;


import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.alarm.AlarmClassifyDescEnum;
import com.yelink.dfs.constant.event.EventClassifyDescEnum;
import com.yelink.dfs.entity.alarm.dto.AlarmDetailDTO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.ModelSnapshot;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.mapper.model.FacilitiesMapper;
import com.yelink.dfs.mapper.model.GridMapper;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.service.alarm.AlarmAndEventExtendService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author yangyang
 * @Date 2021-11-02 19:22
 */
@Service
public class AlarmAndEventExtendServiceImpl implements AlarmAndEventExtendService {

    /**
     * 这几个mapper要引用接口都会循环应用,从哪里切断都不是,搞不了,一团乱麻
     */
    @Resource
    private GridMapper gridMapper;
    @Resource
    private FacilitiesMapper facilitiesMapper;
    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    @Lazy
    private ProductionLineService productionLineService;
    @Resource
    @Lazy
    private DeviceService deviceService;
    @Resource
    @Lazy
    private MaterialService materialService;

    /**
     * 通过上级内容获取当前字段的列表,给告警用的
     *
     * @param higherEname
     * @param higherValue
     * @param currentEname
     * @return
     */
    @Override
    public List<String> getCurrentListForAlarm(String higherEname, String higherValue, String currentEname) {
        //按当前模型获取列表
        String model = AlarmClassifyDescEnum.getModelByEname(currentEname);
        if (AlarmClassifyDescEnum.GRID_ID.getModel().equals(model)) {
            List<GridEntity> entities = getGrids();
            HashMap<String, Function<List<GridEntity>, List<String>>> currentMap = new HashMap<>();
            currentMap.put(AlarmClassifyDescEnum.GRID_ID.getEname(), param -> entities.stream().map(o -> o.getGid().toString()).collect(Collectors.toList()));
            currentMap.put(AlarmClassifyDescEnum.GRID_NAME.getEname(), param -> entities.stream().map(GridEntity::getGname).collect(Collectors.toList()));
            currentMap.put(AlarmClassifyDescEnum.GRID_CODE.getEname(), param -> entities.stream().map(GridEntity::getGcode).collect(Collectors.toList()));
            Function<List<GridEntity>, List<String>> listFunction = currentMap.get(currentEname);
            return listFunction.apply(entities);
        }
        if (AlarmClassifyDescEnum.LINE_ID.getModel().equals(model)) {
            HashMap<String, Function<String, List<ProductionLineEntity>>> nextMap = new HashMap<>();
            nextMap.put(AlarmClassifyDescEnum.GRID_ID.getEname(), param -> getLines(Integer.valueOf(param), null, null));
            nextMap.put(AlarmClassifyDescEnum.GRID_NAME.getEname(), param -> getLines(null, param, null));
            nextMap.put(AlarmClassifyDescEnum.GRID_CODE.getEname(), param -> getLines(null, null, param));
            nextMap.put(null, param -> getLines(null, null, null));
            Function<String, List<ProductionLineEntity>> function = nextMap.get(higherEname);
            List<ProductionLineEntity> entities = function.apply(higherValue);

            HashMap<String, Function<List<ProductionLineEntity>, List<String>>> currentMap = new HashMap<>();
            currentMap.put(AlarmClassifyDescEnum.LINE_ID.getEname(), param -> entities.stream().map(o -> o.getProductionLineId().toString()).collect(Collectors.toList()));
            currentMap.put(AlarmClassifyDescEnum.LINE_NAME.getEname(), param -> entities.stream().map(ProductionLineEntity::getName).collect(Collectors.toList()));
            currentMap.put(AlarmClassifyDescEnum.LINE_CODE.getEname(), param -> entities.stream().map(ProductionLineEntity::getProductionLineCode).collect(Collectors.toList()));
            Function<List<ProductionLineEntity>, List<String>> listFunction = currentMap.get(currentEname);
            return listFunction.apply(entities);
        }
//        if (AlarmClassifyDescEnum.DEVICE_ID.getModel().equals(model)) {
//            HashMap<String, Function<String, List<DeviceEntity>>> nextMap = new HashMap<>();
//            nextMap.put(AlarmClassifyDescEnum.LINE_ID.getEname(), param -> getDevices(Integer.valueOf(param), null, null));
//            nextMap.put(AlarmClassifyDescEnum.LINE_NAME.getEname(), param -> getDevices(null, param, null));
//            nextMap.put(AlarmClassifyDescEnum.LINE_CODE.getEname(), param -> getDevices(null, null, param));
//            nextMap.put(null, param -> getDevices(null, null, null));
//            Function<String, List<DeviceEntity>> function = nextMap.get(higherEname);
//            List<DeviceEntity> entities = function.apply(higherValue);
//
//            HashMap<String, Function<List<DeviceEntity>, List<String>>> currentMap = new HashMap<>();
//            currentMap.put(AlarmClassifyDescEnum.DEVICE_ID.getEname(), param -> entities.stream().map(o -> o.getDeviceId().toString()).collect(Collectors.toList()));
//            currentMap.put(AlarmClassifyDescEnum.DEVICE_NAME.getEname(), param -> entities.stream().map(DeviceEntity::getDeviceName).collect(Collectors.toList()));
//            currentMap.put(AlarmClassifyDescEnum.DEVICE_CODE.getEname(), param -> entities.stream().map(DeviceEntity::getDeviceCode).collect(Collectors.toList()));
//            Function<List<DeviceEntity>, List<String>> listFunction = currentMap.get(currentEname);
//            return listFunction.apply(entities);
//        }
        if (AlarmClassifyDescEnum.WORK_ORDER_NUMBER.getModel().equals(model)) {
            HashMap<String, Function<String, List<WorkOrderEntity>>> nextMap = new HashMap<>();
            nextMap.put(AlarmClassifyDescEnum.LINE_ID.getEname(), param -> getWorkOrders(Integer.valueOf(param), null, null));
            nextMap.put(AlarmClassifyDescEnum.LINE_NAME.getEname(), param -> getWorkOrders(null, param, null));
            nextMap.put(AlarmClassifyDescEnum.LINE_CODE.getEname(), param -> getWorkOrders(null, null, param));
            nextMap.put(null, param -> getWorkOrders(null, null, null));
            Function<String, List<WorkOrderEntity>> function = nextMap.get(higherEname);
            List<WorkOrderEntity> entities = function.apply(higherValue);

            HashMap<String, Function<List<WorkOrderEntity>, List<String>>> currentMap = new HashMap<>();
//            currentMap.put(AlarmClassifyDescEnum.WORK_ORDER_ID.getEname(), param -> entities.stream().map(o -> o.getWorkOrderId().toString()).collect(Collectors.toList()));
//            currentMap.put(AlarmClassifyDescEnum.WORK_ORDER_NAME.getEname(), param -> entities.stream().map(WorkOrderEntity::getWorkOrderName).collect(Collectors.toList()));
            currentMap.put(AlarmClassifyDescEnum.WORK_ORDER_NUMBER.getEname(), param -> entities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList()));
            Function<List<WorkOrderEntity>, List<String>> listFunction = currentMap.get(currentEname);
            return listFunction.apply(entities);
        }
        if (AlarmClassifyDescEnum.MATERIAL_CODE.getModel().equals(model)) {
            if (StringUtils.isAnyBlank(higherEname, higherValue)) {
                return new ArrayList<>();
            }
            HashMap<String, Function<String, MaterialEntity>> nextMap = new HashMap<>();
//            nextMap.put(AlarmClassifyDescEnum.WORK_ORDER_ID.getEname(), param -> getMaterial(Integer.valueOf(param), null, null));
//            nextMap.put(AlarmClassifyDescEnum.WORK_ORDER_NAME.getEname(), param -> getMaterial(null, param, null));
            nextMap.put(AlarmClassifyDescEnum.WORK_ORDER_NUMBER.getEname(), param -> getMaterial(null, null, param));
            Function<String, MaterialEntity> function = nextMap.get(higherEname);
            MaterialEntity apply = function.apply(higherValue);

            HashMap<String, Function<MaterialEntity, List<String>>> currentMap = new HashMap<>();
//            currentMap.put(AlarmClassifyDescEnum.MATERIAL_ID.getEname(), param -> Collections.singletonList(param.getId().toString()));
            currentMap.put(AlarmClassifyDescEnum.MATERIAL_NAME.getEname(), param -> Collections.singletonList(param.getName()));
            currentMap.put(AlarmClassifyDescEnum.MATERIAL_CODE.getEname(), param -> Collections.singletonList(param.getCode()));
//            currentMap.put(AlarmClassifyDescEnum.MATERIAL_STANDARD.getEname(), param -> Collections.singletonList(param.getStandard()));
            Function<MaterialEntity, List<String>> listFunction = currentMap.get(currentEname);
            return listFunction.apply(apply);
        }
        return new ArrayList<>();
    }

    /**
     * ########################车间
     *
     * @return
     */
    private GridEntity getGridById(Integer id) {
        return gridMapper.selectById(id);
    }

    private GridEntity getGridByName(String name) {
        LambdaQueryWrapper<GridEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GridEntity::getGname, name).last("limit 1");
        return gridMapper.selectOne(wrapper);
    }

    private GridEntity getGridByCode(String code) {
        LambdaQueryWrapper<GridEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GridEntity::getGcode, code).last("limit 1");
        return gridMapper.selectOne(wrapper);
    }


    public List<GridEntity> getGrids() {
        return gridMapper.selectList(null);
    }

    /**
     * ########################产线
     *
     * @return
     */
    private ProductionLineEntity getLineById(Integer id) {
        return productionLineService.getById(id);
    }

    private ProductionLineEntity getLineByName(String name) {
        LambdaQueryWrapper<ProductionLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductionLineEntity::getName, name).last("limit 1");
        return productionLineService.getOne(wrapper);
    }

    private ProductionLineEntity getLineByCode(String code) {
        LambdaQueryWrapper<ProductionLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductionLineEntity::getProductionLineCode, code).last("limit 1");
        return productionLineService.getOne(wrapper);
    }

    public List<ProductionLineEntity> getLines(Integer gid, String gname, String gcode) {
        if (StringUtils.isNotBlank(gname)) {
            GridEntity gridEntity = getGridByName(gname);
            gid = gridEntity.getGid();
        }
        if (StringUtils.isNotBlank(gcode)) {
            GridEntity gridEntity = getGridByCode(gcode);
            gid = gridEntity.getGid();
        }
        if (gid != null) {
            LambdaQueryWrapper<ProductionLineEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ProductionLineEntity::getGid, gid);
            return productionLineService.list(wrapper);
        }
        return productionLineService.list();
    }

    /**
     * ########################设备
     *
     * @return
     */
    private DeviceEntity getDeviceById(Integer id) {
        return deviceService.getById(id);
    }

    private DeviceEntity getDeviceByName(String name) {
        LambdaQueryWrapper<DeviceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceEntity::getDeviceName, name).last("limit 1");
        return deviceService.getOne(wrapper);
    }

    private DeviceEntity getDeviceByCode(String code) {
        LambdaQueryWrapper<DeviceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceEntity::getDeviceCode, code).last("limit 1");
        return deviceService.getOne(wrapper);
    }

    public List<DeviceEntity> getDevices(Integer lineId, String lineName, String lineCode) {
        if (StringUtils.isNotBlank(lineName)) {
            ProductionLineEntity lineEntity = getLineByName(lineName);
            lineId = lineEntity.getProductionLineId();
        }
        if (StringUtils.isNotBlank(lineCode)) {
            ProductionLineEntity lineEntity = getLineByCode(lineCode);
            lineId = lineEntity.getProductionLineId();
        }
        if (lineId != null) {
            LambdaQueryWrapper<FacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(FacilitiesEntity::getFid).eq(FacilitiesEntity::getProductionLineId, lineId);
            List<FacilitiesEntity> list = facilitiesMapper.selectList(wrapper);
            List<Integer> fids = list.stream().map(FacilitiesEntity::getFid).collect(Collectors.toList());
            LambdaQueryWrapper<DeviceEntity> deviceWrapper = new LambdaQueryWrapper<>();
            deviceWrapper.in(DeviceEntity::getFid, fids);
            return deviceService.list(deviceWrapper);
        }
        return deviceService.list();
    }

    /**
     * ########################工单
     *
     * @return
     */
    private WorkOrderEntity getWorkOrderById(Integer id) {
        WorkOrderEntity workOrderEntity = workOrderMapper.selectById(id);
        if (Objects.isNull(workOrderEntity)) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_ID_SELECT_FAIL.fmtDes(id));
        }
        return workOrderEntity;
    }

    private WorkOrderEntity getWorkOrderByName(String name) {
        LambdaQueryWrapper<WorkOrderEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrderEntity::getWorkOrderName, name).last("limit 1");
        WorkOrderEntity workOrderEntity = workOrderMapper.selectOne(wrapper);
        if (Objects.isNull(workOrderEntity)) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_NAME_DUPLICATE.fmtDes(name));
        }
        return workOrderEntity;
    }

    public List<WorkOrderEntity> getWorkOrders(Integer lineId, String lineName, String lineCode) {
        if (StringUtils.isNotBlank(lineName)) {
            ProductionLineEntity lineEntity = getLineByName(lineName);
            lineId = lineEntity.getProductionLineId();
        }
        if (StringUtils.isNotBlank(lineCode)) {
            ProductionLineEntity lineEntity = getLineByCode(lineCode);
            lineId = lineEntity.getProductionLineId();
        }
        LambdaQueryWrapper<WorkOrderEntity> wrapper = new LambdaQueryWrapper<>();
        if (lineId != null) {
            wrapper.in(WorkOrderEntity::getLineId, lineId);
        }
        wrapper.in(WorkOrderEntity::getState,
                WorkOrderStateEnum.INVESTMENT.getCode(),
                WorkOrderStateEnum.HANG_UP.getCode());
        return workOrderMapper.selectList(wrapper);
    }

    private MaterialEntity getMaterialByCode(String code) {
        LambdaQueryWrapper<MaterialEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialEntity::getCode, code).last("limit 1");
        return materialService.getOne(wrapper);
    }

    public MaterialEntity getMaterial(Integer workOrderId, String workOrderName, String workOrderCode) {
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        if (workOrderId != null) {
            WorkOrderEntity orderEntity = workOrderService.getById(workOrderId);
            if (Objects.isNull(orderEntity)) {
                throw new ResponseException(RespCodeEnum.WORK_ORDER_ID_SELECT_FAIL.fmtDes(workOrderId));
            }
            return getMaterialByCode(orderEntity.getMaterialCode());
        }
        if (StringUtils.isNotBlank(workOrderName)) {
            WorkOrderEntity orderEntity = getWorkOrderByName(workOrderName);
            return getMaterialByCode(orderEntity.getMaterialCode());
        }
        if (StringUtils.isNotBlank(workOrderCode)) {
            WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderCode);
            return getMaterialByCode(workOrderEntity.getMaterialCode());
        }
        return null;
    }

    /**
     * 通过上级内容获取当前字段的列表,给事件用的
     * 这方法跟上边告警处理的方法是一模一样的，但枚举不一样，所以分开写
     *
     * @param higherEname
     * @param higherValue
     * @param currentEname
     * @return
     */
    @Override
    public List<String> getCurrentListForEvent(String higherEname, String higherValue, String currentEname) {
        //按当前模型获取列表
        String model = EventClassifyDescEnum.getModelByEname(currentEname);
        if (EventClassifyDescEnum.GRID_ID.getModel().equals(model)) {
            List<GridEntity> entities = getGrids();
            HashMap<String, Function<List<GridEntity>, List<String>>> currentMap = new HashMap<>();
            currentMap.put(EventClassifyDescEnum.GRID_ID.getEname(), param -> entities.stream().map(o -> o.getGid().toString()).collect(Collectors.toList()));
            currentMap.put(EventClassifyDescEnum.GRID_NAME.getEname(), param -> entities.stream().map(GridEntity::getGname).collect(Collectors.toList()));
            currentMap.put(EventClassifyDescEnum.GRID_CODE.getEname(), param -> entities.stream().map(GridEntity::getGcode).collect(Collectors.toList()));
            Function<List<GridEntity>, List<String>> listFunction = currentMap.get(currentEname);
            return listFunction.apply(entities);
        }
        if (EventClassifyDescEnum.LINE_ID.getModel().equals(model)) {
            HashMap<String, Function<String, List<ProductionLineEntity>>> nextMap = new HashMap<>();
            nextMap.put(EventClassifyDescEnum.GRID_ID.getEname(), param -> getLines(Integer.valueOf(param), null, null));
            nextMap.put(EventClassifyDescEnum.GRID_NAME.getEname(), param -> getLines(null, param, null));
            nextMap.put(EventClassifyDescEnum.GRID_CODE.getEname(), param -> getLines(null, null, param));
            nextMap.put(null, param -> getLines(null, null, null));
            Function<String, List<ProductionLineEntity>> function = nextMap.get(higherEname);
            List<ProductionLineEntity> entities = function.apply(higherValue);

            HashMap<String, Function<List<ProductionLineEntity>, List<String>>> currentMap = new HashMap<>();
            currentMap.put(EventClassifyDescEnum.LINE_ID.getEname(), param -> entities.stream().map(o -> o.getProductionLineId().toString()).collect(Collectors.toList()));
            currentMap.put(EventClassifyDescEnum.LINE_NAME.getEname(), param -> entities.stream().map(ProductionLineEntity::getName).collect(Collectors.toList()));
            currentMap.put(EventClassifyDescEnum.LINE_CODE.getEname(), param -> entities.stream().map(ProductionLineEntity::getProductionLineCode).collect(Collectors.toList()));
            Function<List<ProductionLineEntity>, List<String>> listFunction = currentMap.get(currentEname);
            return listFunction.apply(entities);
        }
        if (EventClassifyDescEnum.DEVICE_ID.getModel().equals(model)) {
            HashMap<String, Function<String, List<DeviceEntity>>> nextMap = new HashMap<>();
            nextMap.put(EventClassifyDescEnum.LINE_ID.getEname(), param -> getDevices(Integer.valueOf(param), null, null));
            nextMap.put(EventClassifyDescEnum.LINE_NAME.getEname(), param -> getDevices(null, param, null));
            nextMap.put(EventClassifyDescEnum.LINE_CODE.getEname(), param -> getDevices(null, null, param));
            nextMap.put(null, param -> getDevices(null, null, null));
            Function<String, List<DeviceEntity>> function = nextMap.get(higherEname);
            List<DeviceEntity> entities = function.apply(higherValue);

            HashMap<String, Function<List<DeviceEntity>, List<String>>> currentMap = new HashMap<>();
            currentMap.put(EventClassifyDescEnum.DEVICE_ID.getEname(), param -> entities.stream().map(o -> o.getDeviceId().toString()).collect(Collectors.toList()));
            currentMap.put(EventClassifyDescEnum.DEVICE_NAME.getEname(), param -> entities.stream().map(DeviceEntity::getDeviceName).collect(Collectors.toList()));
            currentMap.put(EventClassifyDescEnum.DEVICE_CODE.getEname(), param -> entities.stream().map(DeviceEntity::getDeviceCode).collect(Collectors.toList()));
            Function<List<DeviceEntity>, List<String>> listFunction = currentMap.get(currentEname);
            return listFunction.apply(entities);
        }
        if (EventClassifyDescEnum.WORK_ORDER_ID.getModel().equals(model)) {
            HashMap<String, Function<String, List<WorkOrderEntity>>> nextMap = new HashMap<>();
            nextMap.put(EventClassifyDescEnum.LINE_ID.getEname(), param -> getWorkOrders(Integer.valueOf(param), null, null));
            nextMap.put(EventClassifyDescEnum.LINE_NAME.getEname(), param -> getWorkOrders(null, param, null));
            nextMap.put(EventClassifyDescEnum.LINE_CODE.getEname(), param -> getWorkOrders(null, null, param));
            nextMap.put(null, param -> getWorkOrders(null, null, null));
            Function<String, List<WorkOrderEntity>> function = nextMap.get(higherEname);
            List<WorkOrderEntity> entities = function.apply(higherValue);

            HashMap<String, Function<List<WorkOrderEntity>, List<String>>> currentMap = new HashMap<>();
            currentMap.put(EventClassifyDescEnum.WORK_ORDER_ID.getEname(), param -> entities.stream().map(o -> o.getWorkOrderId().toString()).collect(Collectors.toList()));
            currentMap.put(EventClassifyDescEnum.WORK_ORDER_NAME.getEname(), param -> entities.stream().map(WorkOrderEntity::getWorkOrderName).collect(Collectors.toList()));
            currentMap.put(EventClassifyDescEnum.WORK_ORDER_NUMBER.getEname(), param -> entities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList()));
            Function<List<WorkOrderEntity>, List<String>> listFunction = currentMap.get(currentEname);
            return listFunction.apply(entities);
        }
        if (EventClassifyDescEnum.MATERIAL_ID.getModel().equals(model)) {
            if (StringUtils.isAnyBlank(higherEname, higherValue)) {
                return new ArrayList<>();
            }
            HashMap<String, Function<String, MaterialEntity>> nextMap = new HashMap<>();
            nextMap.put(EventClassifyDescEnum.WORK_ORDER_ID.getEname(), param -> getMaterial(Integer.valueOf(param), null, null));
            nextMap.put(EventClassifyDescEnum.WORK_ORDER_NAME.getEname(), param -> getMaterial(null, param, null));
            nextMap.put(EventClassifyDescEnum.WORK_ORDER_NUMBER.getEname(), param -> getMaterial(null, null, param));
            Function<String, MaterialEntity> function = nextMap.get(higherEname);
            MaterialEntity apply = function.apply(higherValue);

            HashMap<String, Function<MaterialEntity, List<String>>> currentMap = new HashMap<>();
            currentMap.put(EventClassifyDescEnum.MATERIAL_ID.getEname(), param -> Collections.singletonList(param.getId().toString()));
            currentMap.put(EventClassifyDescEnum.MATERIAL_NAME.getEname(), param -> Collections.singletonList(param.getName()));
            currentMap.put(EventClassifyDescEnum.MATERIAL_CODE.getEname(), param -> Collections.singletonList(param.getCode()));
            currentMap.put(EventClassifyDescEnum.MATERIAL_STANDARD.getEname(), param -> Collections.singletonList(param.getStandard()));
            Function<MaterialEntity, List<String>> listFunction = currentMap.get(currentEname);
            return listFunction.apply(apply);
        }
        return new ArrayList<>();
    }

    /**
     * 获取快照实体
     *
     * @param dtos
     * @return
     */
    @Override
    public ModelSnapshot getSnapshot(List<AlarmDetailDTO> dtos) {
        ModelSnapshot build = ModelSnapshot.builder().build();
        if (CollectionUtils.isEmpty(dtos)) {
            return build;
        }
        Map<String, AlarmDetailDTO> map = dtos.stream().collect(Collectors.toMap(AlarmDetailDTO::getModel, o -> o,
                (o1, o2) -> o2));
        map.values().forEach(o -> setSnapshotValue(build, o.getModel(), o.getEname(), o.getValue()));
        return build;
    }

    /**
     * 根据ename和值查询entity
     */
    private void setSnapshotValue(ModelSnapshot snapshot, String model, String ename, String value) {
        //按当前模型获取列表
        if (AlarmClassifyDescEnum.GRID_ID.getModel().equals(model)) {
            HashMap<String, Function<String, GridEntity>> nextMap = new HashMap<>(3);
            nextMap.put(AlarmClassifyDescEnum.GRID_ID.getEname(), param -> getGridById(Integer.valueOf(param)));
            nextMap.put(AlarmClassifyDescEnum.GRID_NAME.getEname(), this::getGridByName);
            nextMap.put(AlarmClassifyDescEnum.GRID_CODE.getEname(), this::getGridByCode);
            Function<String, GridEntity> function = nextMap.get(ename);
            GridEntity entity = function.apply(value);
            if (entity != null) {
                snapshot.setGid(entity.getGid());
                snapshot.setGcode(entity.getGcode());
                snapshot.setGname(entity.getGname());
            }
            return;
        }
        if (AlarmClassifyDescEnum.LINE_ID.getModel().equals(model)) {
            HashMap<String, Function<String, ProductionLineEntity>> nextMap = new HashMap<>(3);
            nextMap.put(AlarmClassifyDescEnum.LINE_ID.getEname(), param -> getLineById(Integer.valueOf(param)));
            nextMap.put(AlarmClassifyDescEnum.LINE_NAME.getEname(), this::getLineByName);
            nextMap.put(AlarmClassifyDescEnum.LINE_CODE.getEname(), this::getLineByCode);
            Function<String, ProductionLineEntity> function = nextMap.get(ename);
            ProductionLineEntity entity = function.apply(value);
            if (entity != null) {
                snapshot.setProductionLineId(entity.getProductionLineId());
                snapshot.setProductionLineCode(entity.getProductionLineCode());
                snapshot.setProductionLineName(entity.getName());
            }
            return;
        }
        if (AlarmClassifyDescEnum.DEVICE_ID.getModel().equals(model)) {
            HashMap<String, Function<String, DeviceEntity>> nextMap = new HashMap<>(3);
            nextMap.put(AlarmClassifyDescEnum.DEVICE_ID.getEname(), param -> getDeviceById(Integer.valueOf(param)));
            nextMap.put(AlarmClassifyDescEnum.DEVICE_NAME.getEname(), this::getDeviceByName);
            nextMap.put(AlarmClassifyDescEnum.DEVICE_CODE.getEname(), this::getDeviceByCode);
            Function<String, DeviceEntity> function = nextMap.get(ename);
            DeviceEntity entity = function.apply(value);
            if (entity != null) {
                snapshot.setDeviceId(entity.getDeviceId());
                snapshot.setDeviceCode(entity.getDeviceCode());
                snapshot.setDeviceName(entity.getDeviceName());
            }
        }
        if (AlarmClassifyDescEnum.WORK_ORDER_NUMBER.getModel().equals(model) && ename.equals(AlarmClassifyDescEnum.WORK_ORDER_NUMBER.getEname())) {
            WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
            HashMap<String, Function<String, WorkOrderEntity>> nextMap = new HashMap<>(3);
//            nextMap.put(AlarmClassifyDescEnum.WORK_ORDER_ID.getEname(), param -> getWorkOrderById(Integer.valueOf(param)));
//            nextMap.put(AlarmClassifyDescEnum.WORK_ORDER_NAME.getEname(), this::getWorkOrderByName);
            nextMap.put(AlarmClassifyDescEnum.WORK_ORDER_NUMBER.getEname(), workOrderService::getSimpleWorkOrderByNumber);
            Function<String, WorkOrderEntity> function = nextMap.get(ename);
            WorkOrderEntity entity = function.apply(value);
            if (entity != null) {
                snapshot.setWorkOrderId(entity.getWorkOrderId());
                snapshot.setWorkOrderNumber(entity.getWorkOrderNumber());
                snapshot.setWorkOrderName(entity.getWorkOrderName());
                snapshot.setSaleOrderNumber(entity.getSaleOrderNumber());
                snapshot.setProductOrderNumber(entity.getProductOrderNumber());
            }
        }
    }


}
