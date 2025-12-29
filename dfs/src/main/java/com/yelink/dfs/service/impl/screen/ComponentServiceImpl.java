package com.yelink.dfs.service.impl.screen;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.screen.ScreenConstant;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.screen.ComponentEntity;
import com.yelink.dfs.entity.screen.ScreenComponentEntity;
import com.yelink.dfs.entity.screen.ScreenDeviceTagEntity;
import com.yelink.dfs.entity.screen.ScreenSensorEntity;
import com.yelink.dfs.entity.screen.dto.ScreenComponentDTO;
import com.yelink.dfs.mapper.screen.ComponentMapper;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.screen.ComponentService;
import com.yelink.dfs.service.screen.ScreenComponentService;
import com.yelink.dfs.service.screen.ScreenDeviceTagService;
import com.yelink.dfs.service.screen.ScreenSensorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author yijx
 * @Date 2021-10-25 12:44
 */
@Service
public class ComponentServiceImpl extends ServiceImpl<ComponentMapper, ComponentEntity> implements ComponentService {

    @Autowired
    ScreenComponentService screenComponentService;

    @Autowired
    ScreenDeviceTagService screenDeviceTagService;

    @Autowired
    DeviceService deviceService;
    @Autowired
    ScreenSensorService screenSensorService;

    @Override
    public ScreenComponentDTO detail(Integer id) {
        // 查询电视组件
        ScreenComponentEntity screenEntity = screenComponentService.getById(id);
        // 查询该电视下边的组件，设备大屏下边是tag组成
        QueryWrapper<ComponentEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ComponentEntity::getScreenId, id);
        List<ComponentEntity> componentEntitys = this.list(queryWrapper);
        QueryWrapper<ScreenSensorEntity> query=new QueryWrapper<>();
        query.lambda().eq(ScreenSensorEntity::getScreenId,id);
        List<String> macs=screenSensorService.list(query).stream().map(ScreenSensorEntity::getMac).collect(Collectors.toList());
        ScreenComponentDTO screenComponentDTO = ScreenComponentDTO.builder().screenComponentEntity(screenEntity).build();
        if (!CollectionUtils.isEmpty(componentEntitys)){
            if (ScreenConstant.DEVICE.equals(componentEntitys.get(0).getType())) {
                // 设备大屏
                List<ScreenDeviceTagEntity> list = getDeviceTags(id);
                screenComponentDTO.setDeviceTagEntities(list);
                screenComponentDTO.setList(componentEntitys);
                return screenComponentDTO;
            }
            screenComponentDTO.setList(componentEntitys);

        }
        screenComponentDTO.setMacs(macs);
        return screenComponentDTO;
    }

    /**
     * 获取设备大屏下的tag和设备
     *
     * @param id
     * @return
     */
    private List<ScreenDeviceTagEntity> getDeviceTags(Integer id) {
        QueryWrapper<ScreenDeviceTagEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ScreenDeviceTagEntity::getScreenId, id);
        List<ScreenDeviceTagEntity> list = screenDeviceTagService.list(queryWrapper);
        // 查询该tag下的设备数据
        for (ScreenDeviceTagEntity screenDeviceTagEntity : list) {
            QueryWrapper<DeviceEntity> query = new QueryWrapper<>();
            query.lambda().eq(DeviceEntity::getTagId, screenDeviceTagEntity.getId());
            List<DeviceEntity> deviceEntityList = deviceService.list(query);
            screenDeviceTagEntity.setDeviceEntities(deviceEntityList);
        }
        return list;
    }
}
