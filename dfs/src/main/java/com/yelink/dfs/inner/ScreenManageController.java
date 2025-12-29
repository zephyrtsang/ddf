package com.yelink.dfs.inner;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.screen.ScreenDeviceTagEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.screen.ScreenDeviceTagService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfscommon.api.dfs.ScreenManageInterface;
import com.yelink.dfscommon.dto.ScreenTagDeviceDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 大屏管理涉及相关接口
 *
 * @author sunwu
 * @Date 2022/5/26 18:46
 */
@AllArgsConstructor
@RestController
public class ScreenManageController implements ScreenManageInterface {
    private final DeviceService deviceService;
    private final ModelService modelService;
    private final TargetDictService targetDictService;
    private final IndicatorService indicatorService;

    private final ScreenDeviceTagService screenDeviceTagService;

    @Override
    public ResponseData addRelationScreenTagDevices(ScreenTagDeviceDTO screenTagDeviceDTO) {
        // 注意：这里原来的设计表的时候,就是一个设备只能关联一个 screenId
        screenDeviceTagService.addRelationTagDevices(screenTagDeviceDTO.getTagName(), screenTagDeviceDTO.getDeviceIds(), screenTagDeviceDTO.getScreenId());
        return ResponseData.success(true);
    }

    @Override
    public ResponseData deleteRelationScreenTagDevices(Integer screenId) {
        screenDeviceTagService.deleteRelationScreenTagDevices(screenId);
        return ResponseData.success(true);
    }

    @Override
    public ResponseData selectRelationScreenTagDevices(Integer screenId) {
        List<ScreenDeviceTagEntity> screenDeviceTags = screenDeviceTagService.lambdaQuery()
                .eq(ScreenDeviceTagEntity::getScreenId, screenId)
                .list();
        if (!CollectionUtils.isEmpty(screenDeviceTags)) {
            List<Integer> tagIds = screenDeviceTags.stream().map(ScreenDeviceTagEntity::getId).collect(Collectors.toList());
            Map<Integer, List<DeviceEntity>> tagIdDevicesMap = deviceService.lambdaQuery()
                    .in(DeviceEntity::getTagId, tagIds)
                    .list()
                    .stream()
                    .collect(Collectors.groupingBy(DeviceEntity::getTagId));
            screenDeviceTags.forEach(screenDeviceTag -> {
                List<DeviceEntity> devices = tagIdDevicesMap.getOrDefault(screenDeviceTag.getId(), new ArrayList<>());
                screenDeviceTag.setDeviceIds(devices.stream().map(DeviceEntity::getDeviceId).collect(Collectors.toList()));
            });
        }
        return ResponseData.success(screenDeviceTags);
    }

    @Override
    public ResponseData deviceList(Integer current, Integer size, String deviceName) {
        Page<DeviceEntity> page = deviceService.lambdaQuery()
                .select(DeviceEntity::getDeviceId, DeviceEntity::getDeviceName, DeviceEntity::getDeviceCode, DeviceEntity::getModelId)
                .like(!ObjectUtils.isEmpty(deviceName), DeviceEntity::getDeviceName, deviceName)
                .page(new Page<>(current, size));
        return ResponseData.success(page);
    }

    @Override
    public ResponseData deviceTargetList(Integer modelId, String targetName) {
        ModelEntity modelEntity = modelService.getById(modelId);
        List<TargetDictEntity> list = new ArrayList<>();
        if (modelEntity != null) {
            // 查询相关全部指标
            list = targetDictService.lambdaQuery()
                    .eq(TargetDictEntity::getModelType, modelEntity.getType())
                    .like(!ObjectUtils.isEmpty(targetName), TargetDictEntity::getTargetCnname, targetName)
                    .list();
        }
        return ResponseData.success(list);
    }

    @Override
    public ResponseData deviceTarget(Integer deviceId, List<String> targetNames) {
        List<IndicatorEntityDTO> targetNameVals = new ArrayList<>();
        List<TargetDictEntity> targetDictEntities = targetDictService.lambdaQuery()
                .select(TargetDictEntity::getTargetName, TargetDictEntity::getTargetCnname)
                .in(TargetDictEntity::getTargetName, targetNames)
                .list();
        Map<String, String> targetNameMap = targetDictEntities.stream().collect(Collectors.toMap(TargetDictEntity::getTargetName, TargetDictEntity::getTargetCnname));

        // 自动指标值
        for (String targetName : targetNames) {
            IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(targetName);
            String fieldName = dto.getFieldName();
            String tableName = dto.getTableName();
            IndicatorEntityDTO newVal = indicatorService.getNewVal(tableName, fieldName, deviceId);
            if (newVal != null) {
                newVal.setTargetName(targetName);
                newVal.setTargetCname(targetNameMap.get(targetName));
                targetNameVals.add(newVal);
            }
        }
        return ResponseData.success(targetNameVals);
    }

}
