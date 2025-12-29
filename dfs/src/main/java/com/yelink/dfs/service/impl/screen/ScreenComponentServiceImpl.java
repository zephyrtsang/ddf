package com.yelink.dfs.service.impl.screen;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.screen.ScreenConstant;
import com.yelink.dfs.entity.screen.ComponentEntity;
import com.yelink.dfs.entity.screen.ScreenComponentEntity;
import com.yelink.dfs.entity.screen.ScreenDeviceTagEntity;
import com.yelink.dfs.entity.screen.ScreenSensorEntity;
import com.yelink.dfs.entity.screen.dto.ScreenComponentDTO;
import com.yelink.dfs.entity.terminal.SysPadEntity;
import com.yelink.dfs.mapper.screen.ScreenComponentMapper;
import com.yelink.dfs.service.screen.ComponentService;
import com.yelink.dfs.service.screen.ScreenComponentService;
import com.yelink.dfs.service.screen.ScreenDeviceTagService;
import com.yelink.dfs.service.screen.ScreenSensorService;
import com.yelink.dfs.service.terminal.SysPadService;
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
 * @author yijx
 * @Date 2021-10-19 20:43
 */
@Service
public class ScreenComponentServiceImpl extends ServiceImpl<ScreenComponentMapper, ScreenComponentEntity> implements ScreenComponentService {
    @Autowired
    private ScreenSensorService screenSensorService;
    @Autowired
    private ComponentService componentService;
    @Autowired
    private ScreenDeviceTagService screenDeviceTagService;
    @Autowired
    private SysPadService sysPadMapper;

    @Override
    public Page<ScreenComponentEntity> getList(Integer current, Integer size) {
        LambdaQueryWrapper<ScreenComponentEntity> screenWrapper = new LambdaQueryWrapper<>();
        //排序
        screenWrapper.orderByDesc(ScreenComponentEntity::getTopSort)
                .orderByAsc(ScreenComponentEntity::getCreateTime)
                .orderByAsc(ScreenComponentEntity::getId);
        Page<ScreenComponentEntity> page = page(new Page<>(current, size), screenWrapper);
        List<ScreenComponentEntity> records = page.getRecords();
        for (ScreenComponentEntity record : records) {
            LambdaQueryWrapper<ScreenSensorEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ScreenSensorEntity::getScreenId, record.getId());
            List<ScreenSensorEntity> list = screenSensorService.list(wrapper);
            List<String> collect = list.stream().map(ScreenSensorEntity::getMac).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(collect)) {
                continue;
            }
            QueryWrapper<SysPadEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(SysPadEntity::getMac, collect);
            List<SysPadEntity> padList = sysPadMapper.list(queryWrapper);
            List<String> macList = padList.stream().map(o -> o.getName() != null ? o.getName() : o.getMac()).collect(Collectors.toList());
            record.setConnectTvList(macList);
        }

        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(ScreenComponentDTO screenComponentDTO) throws Exception {
        //获取大屏
        ScreenComponentEntity screenComponentEntity = screenComponentDTO.getScreenComponentEntity();
        screenComponentEntity.setCreateTime(new Date());
        this.save(screenComponentEntity);
        Integer screenId = screenComponentEntity.getId();
        //获取设备id并放入桥表
        List<String> macs = screenComponentDTO.getMacs();
        if (!CollectionUtils.isEmpty(macs)) {
            for (String mac : macs) {
                ScreenSensorEntity screenSensorEntity = new ScreenSensorEntity();
                screenSensorEntity.setScreenId(screenId);
                screenSensorEntity.setMac(mac);
                screenSensorService.save(screenSensorEntity);
            }
        }
        List<ComponentEntity> list = dealComponent(screenComponentDTO, screenId);
        List<ScreenDeviceTagEntity> deviceTagEntities = screenComponentDTO.getDeviceTagEntities();
        // 设备大屏添加处理tag
        if (ScreenConstant.DEVICE.equals(list.get(0).getType())) {
            screenDeviceTagService.addTagDevice(deviceTagEntities, screenId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBy(ScreenComponentDTO screenComponentDTO) throws Exception {
        ScreenComponentEntity screenComponentEntity = screenComponentDTO.getScreenComponentEntity();
        screenComponentEntity.setUpdateTime(new Date());
        Integer screenId = screenComponentEntity.getId();
        this.updateById(screenComponentEntity);
        // 删除桥表
        UpdateWrapper<ScreenSensorEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(ScreenSensorEntity::getScreenId, screenId);
        screenSensorService.remove(updateWrapper);
        //获取设备id并放入桥表
        List<String> macs = screenComponentDTO.getMacs();
        if (!CollectionUtils.isEmpty(macs)) {
            for (String mac : macs) {
                screenSensorService.save(ScreenSensorEntity.builder().screenId(screenId).mac(mac).build());
            }
        }
        // 删除大屏下边的组件然后新增
        UpdateWrapper<ComponentEntity> update = new UpdateWrapper<>();
        update.lambda().eq(ComponentEntity::getScreenId, screenId);
        componentService.remove(update);
        // 组件处理
        List<ComponentEntity> list = dealComponent(screenComponentDTO, screenId);
        List<ScreenDeviceTagEntity> deviceTagEntities = screenComponentDTO.getDeviceTagEntities();
        // 修改大屏添加处理tag
        if (ScreenConstant.DEVICE.equals(list.get(0).getType())) {
            screenDeviceTagService.updateTagDevice(deviceTagEntities, screenId);
        }
    }

    /**
     * 处理组件
     *
     * @param screenComponentDTO
     * @param screenId
     */
    public List<ComponentEntity> dealComponent(ScreenComponentDTO screenComponentDTO, Integer screenId) {
        List<ComponentEntity> list = screenComponentDTO.getList();
        if (!CollectionUtils.isEmpty(list)) {
            for (ComponentEntity componentEntity : list) {
                componentEntity.setCreateTime(new Date());
                componentEntity.setScreenId(screenId);
                componentService.save(componentEntity);
            }
        }
        return list;
    }

    /**
     * 大屏数据置顶操作
     *
     * @param id
     */
    @Override
    public void topScreen(Integer id) {
        ScreenComponentEntity entity = this.getById(id);
        if (entity == null) {
            return;
        }
        //找出最大值
        LambdaQueryWrapper<ScreenComponentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(ScreenComponentEntity::getTopSort)
                .orderByDesc(ScreenComponentEntity::getTopSort)
                .orderByDesc(ScreenComponentEntity::getId)
                .last("limit 0,1");
        ScreenComponentEntity one = this.getOne(wrapper);
        //最大值+1
        int topSort = one == null ? 0 : one.getTopSort() + 1;
        LambdaUpdateWrapper<ScreenComponentEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ScreenComponentEntity::getId, id)
                .set(ScreenComponentEntity::getTopSort, topSort)
                .set(ScreenComponentEntity::getUpdateTime, new Date());
        this.update(updateWrapper);
    }
}
