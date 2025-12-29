package com.yelink.dfs.inner;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.energy.manage.DeviceTimePeriodEnergyConsumptionEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.screen.dto.DeviceStopDTO;
import com.yelink.dfs.entity.screen.vo.DeviceScreenInfoVO;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.service.device.DeviceGroupService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.energy.manage.DeviceEnergyConsumptionConstantService;
import com.yelink.dfs.service.energy.manage.DeviceGasConsumptionConstantService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.work.calendar.WorkCalendarService;
import com.yelink.dfscommon.api.dfs.DeviceInterface;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.dto.DeviceReqDTO;
import com.yelink.dfscommon.dto.ElectronicRackDTO;
import com.yelink.dfscommon.dto.TimePeriodEnergyConsumptionDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.dfscommon.vo.DeviceVO;
import com.yelink.dfscommon.vo.ScreenTargetModelVo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author xiong
 * @Date 2022/1/7 12:01
 */
@AllArgsConstructor
@RestController
@Slf4j
public class InnerDeviceController extends BaseController implements DeviceInterface {

    private DeviceService deviceService;
    private ModelService modelService;
    private TargetModelService targetModelService;
    private WorkCalendarService workCalendarService;
    private DeviceEnergyConsumptionConstantService deviceEnergyConsumptionConstantService;
    private DeviceGasConsumptionConstantService deviceGasConsumptionConstantService;
    private DeviceGroupService groupService;

    private DeviceSensorMapper deviceSensorMapper;

    @Override
    public ResponseData getDeviceSimpleEntity(String deviceCode) {
        DeviceEntity entity = deviceService.getByDeviceCode(deviceCode);
        return ResponseData.success(entity);
    }

    @Override
    public ResponseData getDeviceSimpleEntityById(Integer deviceId) {
        DeviceEntity entity = deviceService.getById(deviceId);
        if (Objects.isNull(entity)) {
            return ResponseData.success();
        }
        String modelName = modelService.getModelNameById(entity.getModelId());
        entity.setModelName(modelName);
        return ResponseData.success(entity);
    }

    @Override
    public ResponseData getDevicesByCodes(List<String> deviceCodes) {
        LambdaUpdateWrapper<DeviceEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(DeviceEntity::getDeviceCode, deviceCodes);
        List<DeviceEntity> list = deviceService.list(wrapper);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getDevicesTypeById(Integer id) {
        ModelEntity entity = modelService.getEntityById(id);
        return ResponseData.success(entity);
    }

    @Override
    public ResponseData getDeviceModels() {
        LambdaQueryWrapper<ModelEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelEntity::getType, ModelEnum.DEVICE.getType());
        List<ModelEntity> list = modelService.list(wrapper);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getListByModelId(Integer modelId) {
        LambdaQueryWrapper<DeviceEntity> wrapper = new LambdaQueryWrapper<>();
        if (modelId != null) {
            wrapper.eq(DeviceEntity::getModelId, modelId);
        }
        List<DeviceEntity> list = deviceService.list(wrapper);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getListByModelIds(List<Integer> modelIds) {
        List<DeviceEntity> list = CollectionUtils.isEmpty(modelIds)?
                Collections.emptyList(): deviceService.lambdaQuery().in(DeviceEntity::getModelId, modelIds).list();
        return ResponseData.success(list);
    }

    @Override
    public ResponseData innerGetListByModelId(Integer modelId) {
        LambdaQueryWrapper<DeviceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceEntity::getModelId, modelId);
        List<DeviceEntity> list = deviceService.list(wrapper);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getTodayDeviceStopList(Integer lineId) {
        List<DeviceStopDTO> dtos = deviceService.getDevicesStopAndTimes(lineId);
        return ResponseData.success(dtos);
    }

    @Override
    public ResponseData getDeviceOeeInfo(Integer gid, String startDate, String endDate) throws ParseException {
        List<DeviceScreenInfoVO> vos = deviceService.getDeviceOeeByGid(gid, startDate, endDate);
        return ResponseData.success(vos);
    }

    @Override
    public ResponseData getDeviceTimeEfficiencyInfo(Integer gid, String startDate, String endDate) throws ParseException {
        List<DeviceScreenInfoVO> vos = deviceService.getDeviceTimeEfficiencyByGid(gid, startDate, endDate);
        return ResponseData.success(vos);
    }

    @Override
    public ResponseData getDeviceYieldInfo(Integer gid, String startDate, String endDate) throws ParseException {
        List<DeviceScreenInfoVO> vos = deviceService.getDeviceYieldByGid(gid, startDate, endDate);
        return ResponseData.success(vos);
    }

    @Override
    public ResponseData getPerformanceEfficiency(Integer gid, String startDate, String endDate) throws ParseException {
        List<DeviceScreenInfoVO> vos = deviceService.getPerformanceEfficiency(gid, startDate, endDate);
        return ResponseData.success(vos);
    }

    @Override
    public ResponseData getEnergyConsumption(Integer gid, String startDate, String endDate) {
        return ResponseData.success(deviceService.getEnergyConsumptionByGid(gid, startDate, endDate));
    }

    @Override
    public ResponseData getDeviceByCode(String deviceCode) {
        return ResponseData.success(deviceService.getByDeviceCode(deviceCode));
    }

    @Override
    public ResponseData updateMaintenanceState(String deviceCode, Boolean maintenanceState) {
        return ResponseData.success(deviceService.updateMaintenanceState(deviceCode, maintenanceState));
    }

    @Override
    public ResponseData getDeviceStateCount(DeviceReqDTO dto) {
        return ResponseData.success(deviceService.getDeviceStateCount(dto));
    }

    @Override
    public ResponseData deviceStateAnalysis(Integer gridId) {
        return ResponseData.success(deviceService.todayDataAnalysis(gridId));
    }

    @Override
    public ResponseData getDevicePage(DeviceReqDTO dto) {
        LambdaQueryWrapper<DeviceEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, DeviceEntity::getGid, dto.getGridId());
        WrapperUtil.eq(wrapper, DeviceEntity::getProductionLineId, dto.getLineId());
        WrapperUtil.eq(wrapper, DeviceEntity::getModelId, dto.getModelId());
        WrapperUtil.eq(wrapper, DeviceEntity::getDeviceId, dto.getDeviceId());
        Integer current = dto.getCurrent();
        Integer size = dto.getSize();
        Page<DeviceEntity> page = new Page<>();
        if (current == null || size == null) {
            List<DeviceEntity> list = deviceService.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = deviceService.page(new Page<>(current, size), wrapper);
        }
        return ResponseData.success(page);
    }

    @Override
    public ResponseData getDeviceOeeList(DeviceReqDTO dto) {
        List<MetricsDeviceOeeEntity> vos = deviceService.getDeviceOeeList(dto.getDeviceIds(), dto.getTargetParams());
        return ResponseData.success(vos);
    }

    @Override
    public ResponseData getTodayDeviceStateTime(DeviceReqDTO dto) {
        return ResponseData.success(deviceService.getTodayDeviceStateTime(dto.getDeviceId(), dto.getTargetParams()));
    }

    @Override
    public ResponseData getDeviceTargetList(DeviceReqDTO dto) {
        DeviceEntity deviceEntity = deviceService.lambdaQuery()
                .eq(dto.getDeviceId() != null, DeviceEntity::getDeviceId, dto.getDeviceId())
                .eq(dto.getDeviceCode() != null, DeviceEntity::getDeviceCode, dto.getDeviceCode())
                .one();
        List<ScreenTargetModelVo> targetList = targetModelService.getTargetModelList(deviceEntity);
        return ResponseData.success(targetList);
    }

    @Override
    public ResponseData listDeviceTimePeriodEnergyConsumption(TimePeriodEnergyConsumptionDTO dto) {
        List<Integer> deviceIds = deviceService.lambdaQuery()
                .select(DeviceEntity::getDeviceId)
                .eq(dto.getGridId() != null, DeviceEntity::getGid, dto.getGridId())
                .in(!CollectionUtils.isEmpty(dto.getDeviceCodeList()), DeviceEntity::getDeviceCode, dto.getDeviceCodeList())
                .list()
                .stream()
                .map(DeviceEntity::getDeviceId)
                .collect(Collectors.toList());
        String targetParams = "";
        List<DeviceTimePeriodEnergyConsumptionEntity> list = deviceService.listDeviceTimePeriodEnergyConsumption(deviceIds, DateUtil.parse(dto.getStartDate(), DateUtil.DATE_FORMAT), DateUtil.parse(dto.getEndDate(), DateUtil.DATE_FORMAT), targetParams);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getDeviceStateTimeList(DeviceReqDTO dto) {
        return ResponseData.success(deviceService.getDeviceStateTimeList(dto.getDeviceId(), dto.getTargetParams(),
                dto.getStartDate(), dto.getEndDate()));
    }

    @Override
    public ResponseData getDeviceWorkDuration(DeviceReqDTO dto) {
        Double workDuration = workCalendarService.getWorkDurationUpToNow(dto.getDeviceId(), ModelEnum.DEVICE.getType(), new Date());
        //转成分钟
        workDuration = workDuration * 60;
        return ResponseData.success(workDuration);
    }

    @Override
    public ResponseData getShiftEnergyConsumption(List<Long> dateList, List<Integer> deviceIdList) {
        return success(deviceEnergyConsumptionConstantService.getShiftConsumption(dateList, deviceIdList));
    }

    @Override
    public ResponseData getShiftGasConsumption(List<Long> dateList, List<Integer> deviceIdList) {
        return success(deviceGasConsumptionConstantService.getShiftConsumption(dateList, deviceIdList));
    }


    @Override
    public ResponseData sendCommand(ElectronicRackDTO electronicRackDTO) {
        Boolean b = deviceService.sendCommand(electronicRackDTO);
        if (!b) {
            return fail();
        }
        return success();
    }

    @Override
    public ResponseData listByIds(List<Integer> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return success(new ArrayList<>());
        }
        return success(deviceService.listByIds(ids));
    }

    @Override
    public ResponseData getInnerDevicesByCodes(List<String> deviceCodes) {
        return getDevicesByCodes(deviceCodes);
    }

    @Override
    public ResponseData getDeviceWorkState(Integer deviceId) {
        return deviceService.getDeviceWorkState(deviceId);

    }


    @Override
    public ResponseData getDevicesByEui(String eui) {
        List<DeviceEntity> devices = deviceSensorMapper.getDevicesByEui(eui);
        List<DeviceVO> result = BeanUtil.copyToList(devices, DeviceVO.class);
        return ResponseData.success(result);
    }

    @Override
    public ResponseData listByModelCode(String modelCode) {
        return ResponseData.success(groupService.listByModelCode(modelCode));
    }

    @Override
    public ResponseData listByPlace(String place) {
        List<DeviceEntity> r = deviceService.lambdaQuery().like(DeviceEntity::getPlace, place).list();
        return ResponseData.success(r);
    }
}
