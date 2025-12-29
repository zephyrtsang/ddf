package com.yelink.dfs.service.impl.device;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.DeviceGroupDeviceEntity;
import com.yelink.dfs.entity.device.DeviceGroupEntity;
import com.yelink.dfs.entity.device.dto.DeviceTypeAndDeviceDTO;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.target.dto.DeviceTypeOeeToYangzjDTO;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.mapper.device.DeviceGroupMapper;
import com.yelink.dfs.mapper.model.ModelMapper;
import com.yelink.dfs.service.device.DeviceGroupDeviceService;
import com.yelink.dfs.service.device.DeviceGroupService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceOeeService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-07-08 15:54
 */
@Service
@AllArgsConstructor
public class DeviceGroupServiceImpl extends ServiceImpl<DeviceGroupMapper, DeviceGroupEntity> implements DeviceGroupService {
    private static final String MODEL_TYPE = "device";
    private static final String OEE = "oee";
    private ModelMapper modelMapper;
    private DeviceService deviceService;
    private DeviceGroupMapper deviceGroupMapper;
    private DeviceGroupDeviceService deviceGroupDeviceService;
    private MetricsDeviceOeeService metricsDeviceOeeService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeviceGroupEntity saveEntity(DeviceGroupEntity entity) {
        //先保存设备组信息
        boolean save = this.save(entity);
        if (save) {
            //再新增关联表数据
            String[] split = entity.getDeviceId().split(",");
            for (String s : split) {
                int deviceId = Integer.parseInt(s);
                deviceGroupDeviceService.save(DeviceGroupDeviceEntity.builder().deviceId(deviceId).groudId(entity.getId()).build());
            }
        }
        return entity;
    }

    @Override
    public List<DeviceTypeAndDeviceDTO> getDeviceTypeList() {
        List<DeviceTypeAndDeviceDTO> list = new ArrayList<>();
        QueryWrapper<ModelEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(ModelEntity::getType, MODEL_TYPE);
        List<ModelEntity> modelEntities = modelMapper.selectList(wrapper);
        for (ModelEntity modelEntity : modelEntities) {
            List<DeviceEntity> deviceEntityList = deviceService.getListByModelId(modelEntity.getId());
            list.add(DeviceTypeAndDeviceDTO.builder().deviceType(modelEntity).device(deviceEntityList).build());
        }
        return list;
    }

    @Override
    public Page<DeviceGroupEntity> listByPage(Integer size, Integer current) {
        LambdaQueryWrapper<DeviceGroupEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(DeviceGroupEntity::getId);
        Page<DeviceGroupEntity> page = new Page<>();
        if (current == null || size == null) {
            List<DeviceGroupEntity> list = deviceGroupMapper.selectList(wrapper);
            //给前端展示设备组下面的设备名字集合
            list.forEach(this::showDeviceNameList);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = deviceGroupMapper.selectPage(new Page<>(current, size), wrapper);
            //给前端展示设备组下面的设备名字集合
            page.getRecords().forEach(this::showDeviceNameList);
        }
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeviceGroupEntity toUpdate(DeviceGroupEntity entity) {
        boolean update = this.updateById(entity);
        if (update) {
            String[] split = entity.getDeviceId().split(",");
            QueryWrapper<DeviceGroupDeviceEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().eq(DeviceGroupDeviceEntity::getGroudId, entity.getId());
            deviceGroupDeviceService.remove(wrapper);
            for (String s : split) {
                int deviceId = Integer.parseInt(s);
                deviceGroupDeviceService.save(DeviceGroupDeviceEntity.builder().deviceId(deviceId).groudId(entity.getId()).build());
            }
        }
        return entity;
    }

    @Override
    public List<DeviceTypeOeeToYangzjDTO> getDeviceTypeOee(String deviceId) {
        List<DeviceTypeOeeToYangzjDTO> list = new ArrayList<>();
        String[] split = deviceId.split(",");
        Date endDate = DateUtil.formatToDate(new Date(), DateUtil.DATE_FORMAT);
        Date startDate = DateUtil.addDate(endDate, -7);
        for (String s : split) {
            int id = Integer.parseInt(s);
            DeviceEntity deviceEntity = deviceService.getById(id);
            String deviceName = deviceEntity.getDeviceName();
            //特殊oee指标(获取近七天的数据)
            List<MetricsDeviceOeeEntity> oeeEntities = metricsDeviceOeeService.lambdaQuery()
                    .eq(MetricsDeviceOeeEntity::getDeviceId, id)
                    .between(MetricsDeviceOeeEntity::getRecordDate, startDate, endDate)
                    .orderByAsc(MetricsDeviceOeeEntity::getRecordDate).list();

            /*IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(OEE);
            String fieldName = dto.getFieldName();
            String tableName = dto.getTableName();
            List<IndicatorEntityDTO> records = indicatorService.getComparisonRecord(id, tableName, fieldName);*/
            List<IndicatorEntityDTO> records = oeeEntities.stream().map(o -> IndicatorEntityDTO.builder()
                    .deviceId(o.getDeviceId())
                    .dataVal(String.valueOf(o.getOee()))
                    .time(DateUtil.formatDateTime(o.getRecordDate()))
                    .build()).collect(Collectors.toList());
            list.add(DeviceTypeOeeToYangzjDTO.builder().deviceName(deviceName).oee(records).build());
        }
        return list;

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean delete(Integer id) {
        boolean delete = this.removeById(id);
        if (delete) {
            QueryWrapper<DeviceGroupDeviceEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().eq(DeviceGroupDeviceEntity::getGroudId, id);
            deviceGroupDeviceService.remove(wrapper);
            return true;
        }
        return false;
    }

    private void showDeviceNameList(DeviceGroupEntity entity) {
        QueryWrapper<DeviceGroupDeviceEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(DeviceGroupDeviceEntity::getGroudId, entity.getId());
        List<DeviceGroupDeviceEntity> list = deviceGroupDeviceService.list(wrapper);
        List<Integer> collect = list.stream().map(DeviceGroupDeviceEntity::getDeviceId).collect(Collectors.toList());
        List<DeviceEntity> deviceEntityList = deviceService.listByIds(collect);
        entity.setDeviceName(deviceEntityList);
    }

    @Override
    public List<DeviceGroupEntity> listByModelCode(String modelCode) {
        List<DeviceGroupEntity> list = deviceGroupMapper.listByModelCode(modelCode);
        list.forEach(this::showDeviceNameList);
        return list;
    }

}
