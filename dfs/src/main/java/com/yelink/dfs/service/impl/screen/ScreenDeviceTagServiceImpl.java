package com.yelink.dfs.service.impl.screen;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.screen.ScreenDeviceTagEntity;
import com.yelink.dfs.mapper.screen.ScreenDeviceTagMapper;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.screen.ScreenDeviceTagService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author yijunxiong
 * @Date 2021-09-25 14:17
 */
@Service
public class ScreenDeviceTagServiceImpl extends ServiceImpl<ScreenDeviceTagMapper, ScreenDeviceTagEntity> implements ScreenDeviceTagService {

    @Autowired
    DeviceService deviceService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTagDevice(List<ScreenDeviceTagEntity> tagEntityList, Integer screenId) throws Exception {
        for (ScreenDeviceTagEntity screenDeviceTagEntity : tagEntityList) {
            if (checkTagName(screenDeviceTagEntity.getTagName(), screenId)) {
                throw new ResponseException(RespCodeEnum.COMPONENT_TAG_NAME_IS_EXIST);
            }
            // 进行添加tag
            ScreenDeviceTagEntity screenDeviceTag = ScreenDeviceTagEntity.builder()
                    .createTime(new Date())
                    .tagName(screenDeviceTagEntity.getTagName())
                    .screenId(screenId)
                    .build();
            this.save(screenDeviceTag);
            if (!CollectionUtils.isEmpty(screenDeviceTagEntity.getDeviceIds())) {
                addDevice(screenDeviceTagEntity.getDeviceIds(), screenDeviceTag.getId());
            }
        }

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTagDevice(List<ScreenDeviceTagEntity> tagEntityList, Integer screenId) {
        // 根据screenId删除tag
        UpdateWrapper<ScreenDeviceTagEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(ScreenDeviceTagEntity::getScreenId, screenId);
        this.remove(updateWrapper);
        List<Integer> ids = tagEntityList.stream().map(ScreenDeviceTagEntity::getId).collect(Collectors.toList());
        // 先把之前设备关联的tagId清空
        UpdateWrapper<DeviceEntity> update = new UpdateWrapper<>();
        update.lambda().set(DeviceEntity::getTagId, null)
                .in(DeviceEntity::getTagId, ids);
        deviceService.update(update);
        // 更改
        for (ScreenDeviceTagEntity screenDeviceTagEntity : tagEntityList) {
            if (checkTagName(screenDeviceTagEntity.getTagName(), screenId)) {
                throw new ResponseException(RespCodeEnum.COMPONENT_TAG_NAME_IS_EXIST);
            }
            // 进行添加tag
            ScreenDeviceTagEntity screenDeviceTag = ScreenDeviceTagEntity.builder()
                    .createTime(new Date())
                    .screenId(screenId)
                    .tagName(screenDeviceTagEntity.getTagName())
                    .build();
            this.save(screenDeviceTag);
            if (!CollectionUtils.isEmpty(screenDeviceTagEntity.getDeviceIds())) {
                addDevice(screenDeviceTagEntity.getDeviceIds(), screenDeviceTag.getId());
            }
        }
    }

    @Override
    public void addRelationTagDevices(String tagName, List<Integer> deviceIds, Integer screenId) {
        // 进行添加tag
        ScreenDeviceTagEntity screenDeviceTag = ScreenDeviceTagEntity.builder()
                .createTime(new Date())
                .tagName(tagName)
                .screenId(screenId)
                .build();
        this.save(screenDeviceTag);
        if (!CollectionUtils.isEmpty(deviceIds)) {
            addDevice(deviceIds, screenDeviceTag.getId());
        }
    }

    @Override
    public void deleteRelationScreenTagDevices(Integer screenId) {
        List<ScreenDeviceTagEntity> screenDeviceTags = this.lambdaQuery()
                .eq(ScreenDeviceTagEntity::getScreenId, screenId)
                .list();
        if (!CollectionUtils.isEmpty(screenDeviceTags)) {
            List<Integer> tagIds = screenDeviceTags.stream().map(ScreenDeviceTagEntity::getId).collect(Collectors.toList());
            // 将设备绑定的tag置空
            UpdateWrapper<DeviceEntity> update = new UpdateWrapper<>();
            update.lambda().set(DeviceEntity::getTagId, null)
                    .in(DeviceEntity::getTagId, tagIds);
            deviceService.update(update);
            this.removeByIds(tagIds);
        }
    }

    /**
     * 添加设备与tag的关联
     *
     * @param deviceIds
     * @param tagId
     * @throws Exception
     */
    private void addDevice(List<Integer> deviceIds, Integer tagId) {
        // 添加tag下的设备
        try {
            UpdateWrapper<DeviceEntity> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda().set(DeviceEntity::getTagId, tagId)
                    .in(DeviceEntity::getDeviceId, deviceIds);
            deviceService.update(updateWrapper);
        } catch (Exception e) {
            throw new ResponseException(RespCodeEnum.DEVICE_UPDATE_ERROR);
        }
    }


    /**
     * 校验添加是否重名
     *
     * @param name
     * @return
     */
    private boolean checkTagName(String name, Integer screenId) {
        QueryWrapper<ScreenDeviceTagEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ScreenDeviceTagEntity::getTagName, name)
                .eq(ScreenDeviceTagEntity::getScreenId, screenId);
        ScreenDeviceTagEntity screenDeviceTagEntity = this.getOne(queryWrapper);
        return screenDeviceTagEntity != null;
    }


}
