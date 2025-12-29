package com.yelink.dfs.service.common.impl;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.ShiftUserDeviceDTO;
import com.yelink.dfs.entity.device.vo.ShiftUserDeviceVO;
import com.yelink.dfs.entity.device.vo.ShiftUserVO;
import com.yelink.dfs.entity.shift.ShiftEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.shift.ShiftService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 字典扩展
 * @author idea
 */
@Slf4j
@Service
public class DictServiceExtend {

    @Resource
    private DictService dictService;
    @Resource
    private SysUserService userService;
    @Resource
    private ShiftService shiftService;
    @Resource
    private DeviceService deviceService;

    private void shiftUserDeviceCheck(ShiftUserDeviceDTO dto) {
        SysUserEntity user = userService.selectByUsername(dto.getUsername());
        if(user == null) {
            throw new ResponseException("未找到该人员:" + dto.getUsername());
        }
        ShiftEntity shift = shiftService.selectById(dto.getShiftId());
        if(shift == null) {
            throw new ResponseException("未找到该班次id: " + dto.getShiftId());
        }
        List<DeviceEntity> exitsDevices = deviceService.listByIds(dto.getDeviceIds());
        Set<Integer> exitsDeviceIdSet = exitsDevices.stream().map(DeviceEntity::getDeviceId).collect(Collectors.toSet());
        for (Integer deviceId : dto.getDeviceIds()) {
            if(!exitsDeviceIdSet.contains(deviceId)) {
                throw new ResponseException("未找到设备id: " + deviceId);
            }
        }
    }
    @Transactional(rollbackFor = Exception.class)
    public void shiftUserDeviceAdd(ShiftUserDeviceDTO dto) {
        shiftUserDeviceCheck(dto);
        ShiftUserVO shiftUser = dto.toShiftUser();
        boolean existsGroup = dictService.lambdaQuery()
                // shiftId + username 为 code
                .eq(DictEntity::getCode, shiftUser.group())
                .eq(DictEntity::getType, ShiftUserVO.TYPE)
                .exists();
        if(existsGroup) {
            throw new ResponseException("已存在该班次人员分组");
        }
        dictService.save(shiftUser.covertDict());
        refreshShiftUserDevice(shiftUser, dto.toShiftUserDevice());
    }


    private void refreshShiftUserDevice(ShiftUserVO shiftUser, List<ShiftUserDeviceVO> shiftUserDevices) {
        // 清空一波，避免脏数据
        dictService.lambdaUpdate()
                .eq(DictEntity::getType, ShiftUserDeviceVO.TYPE)
                .eq(DictEntity::getCode, shiftUser.group())
                .remove();
        List<DictEntity> elements = shiftUserDevices.stream().map(ShiftUserDeviceVO::covertDict).collect(Collectors.toList());
        dictService.saveBatch(elements);
    }

    @Transactional(rollbackFor = Exception.class)
    public void shiftUserDeviceEdit(ShiftUserDeviceDTO dto) {
        shiftUserDeviceCheck(dto);
        ShiftUserVO shiftUser = dto.toShiftUser();
        boolean existsGroup = dictService.lambdaQuery()
                // shiftId + username 为 code
                .eq(DictEntity::getCode, shiftUser.group())
                .eq(DictEntity::getType, ShiftUserVO.TYPE)
                .exists();
        if(!existsGroup) {
            throw new ResponseException("该班次人员分组不存在");
        }
        refreshShiftUserDevice(shiftUser, dto.toShiftUserDevice());
    }

    public List<ShiftUserVO> shiftUserDeviceList() {
        List<DictEntity> dictGroups = dictService.lambdaQuery().eq(DictEntity::getType, ShiftUserVO.TYPE).list();
        List<ShiftUserVO> groups = dictGroups.stream()
                .sorted(Comparator.comparing(DictEntity::getId).reversed())
                .map(ShiftUserVO::covertFromDict)
                .collect(Collectors.toList());
        if(CollUtil.isNotEmpty(groups)) {
            // 查班次名称
            List<Integer> shiftIds = groups.stream().map(ShiftUserVO::getShiftId).collect(Collectors.toList());
            List<ShiftEntity> shifts = shiftService.listByIds(shiftIds);
            Map<Integer, String> shiftIdTypeMap = shifts.stream().collect(Collectors.toMap(ShiftEntity::getId, ShiftEntity::getShiftType));
            // 查人员名称
            List<String> usernames = groups.stream().map(ShiftUserVO::getUsername).collect(Collectors.toList());
            Map<String, String> userNameNickMap = userService.getUserNameNickMap(usernames);

            // 子元素
            List<DictEntity> dictElements = dictService.lambdaQuery().eq(DictEntity::getType, ShiftUserDeviceVO.TYPE).list();
            List<ShiftUserDeviceVO> elements = dictElements.stream().map(ShiftUserDeviceVO::covertFromDict).collect(Collectors.toList());
            Map<String, List<ShiftUserDeviceVO>> groupElements = elements.stream().collect(Collectors.groupingBy(ShiftUserDeviceVO::group));
            // 设备名称
            List<Integer> deviceIds = elements.stream().map(ShiftUserDeviceVO::getDeviceId).collect(Collectors.toList());
            if(CollUtil.isNotEmpty(deviceIds)) {
                List<DeviceEntity> devices = deviceService.listByIds(deviceIds);
                Map<Integer, DeviceEntity> deviceIdMap = devices.stream().collect(Collectors.toMap(DeviceEntity::getDeviceId, Function.identity()));
                for (ShiftUserDeviceVO element : elements) {
                    DeviceEntity device = deviceIdMap.get(element.getDeviceId());
                    if(device != null) {
                        element.setDeviceCode(device.getDeviceCode());
                        element.setDeviceName(device.getDeviceName());
                    }
                }
            }

            for (ShiftUserVO group : groups) {
                // 名称
                group.setShiftType(shiftIdTypeMap.get(group.getShiftId()));
                group.setNickname(userNameNickMap.get(group.getUsername()));
                // 子元素
                group.setShiftUserDevices(groupElements.get(group.group()));
            }
        }
        return groups;
    }

    public SysUserEntity getUsernameByShiftDevice(Integer shiftId, Integer deviceId) {
        DictEntity one = dictService.lambdaQuery()
                .eq(DictEntity::getType, ShiftUserDeviceVO.TYPE)
                .eq(DictEntity::getUnit, shiftId)
                .eq(DictEntity::getValue, deviceId)
                .last("limit 1")
                .one();
        if(one == null) {
            return null;
        }
        return userService.selectByUsername(one.getDes());
    }
}
