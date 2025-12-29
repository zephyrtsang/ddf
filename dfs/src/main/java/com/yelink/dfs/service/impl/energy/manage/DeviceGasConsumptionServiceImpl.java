package com.yelink.dfs.service.impl.energy.manage;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.energy.manage.DeviceGasConsumptionEntity;
import com.yelink.dfs.mapper.energy.manage.DeviceGasConsumptionMapper;
import com.yelink.dfs.service.energy.manage.DeviceGasConsumptionService;
import com.yelink.dfscommon.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-26 21:44
 */
@Service
public class DeviceGasConsumptionServiceImpl extends BaseDeviceConsumptionServiceImpl<DeviceGasConsumptionMapper, DeviceGasConsumptionEntity> implements DeviceGasConsumptionService {


    /**
     * 获取全量列表
     *
     * @param deviceIds
     * @param startDate
     * @param endDate
     * @return
     */
    @Override
    public List<DeviceGasConsumptionEntity> listByDate(String deviceIds, String startDate, String endDate) {
        LambdaQueryWrapper<DeviceGasConsumptionEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(deviceIds)) {
            lambdaQueryWrapper.in(DeviceGasConsumptionEntity::getDeviceId, Arrays.asList(deviceIds.split(Constant.SEP)));
        }
        if (StringUtils.isNotBlank(startDate) && StringUtils.isNotBlank(endDate)) {
            lambdaQueryWrapper.between(DeviceGasConsumptionEntity::getRecordDate, startDate, endDate);
        }
        return this.list(lambdaQueryWrapper);
    }

    @Override
    public Page<IndicatorEntityDTO> getHistoryList(Integer deviceId, Date startDate, Date endDate, Integer current, Integer size) {
        LambdaQueryWrapper<DeviceGasConsumptionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceGasConsumptionEntity::getDeviceId, deviceId)
                .between(startDate != null && endDate != null, DeviceGasConsumptionEntity::getRecordDate, startDate, endDate)
                .orderByDesc(DeviceGasConsumptionEntity::getRecordDate)
                .orderByDesc(DeviceGasConsumptionEntity::getId);
        List<DeviceGasConsumptionEntity> list;
        Page<IndicatorEntityDTO> page = new Page<>();
        if (current == null || size == null) {
            list = this.list(wrapper);
            page.setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            Page<DeviceGasConsumptionEntity> entityPage = this.page(new Page<>(current, size), wrapper);
            list = entityPage.getRecords();
            page.setTotal(entityPage.getTotal()).setCurrent(current).setSize(size);
        }
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        List<IndicatorEntityDTO> dtoList = new ArrayList<>(list.size());
        for (DeviceGasConsumptionEntity entity : list) {
            IndicatorEntityDTO build = IndicatorEntityDTO.builder()
                    .deviceId(deviceId)
                    .dataVal(String.valueOf(entity.getConsumption()))
                    .time(format.format(entity.getRecordDate()))
                    .build();
            dtoList.add(build);
        }
        page.setRecords(dtoList);
        return page;
    }

    @Override
    public IndicatorEntityDTO getLatestValByTime(Integer deviceId, Date timeDate) {
        DeviceGasConsumptionEntity entity = this.lambdaQuery()
                .eq(DeviceGasConsumptionEntity::getDeviceId, deviceId)
                .le(DeviceGasConsumptionEntity::getRecordDate, timeDate)
                .orderByDesc(DeviceGasConsumptionEntity::getRecordDate)
                .orderByDesc(DeviceGasConsumptionEntity::getId)
                .last("limit 1")
                .one();
        IndicatorEntityDTO build = null;
        if (Objects.nonNull(entity)) {
            build = IndicatorEntityDTO.builder()
                    .deviceId(deviceId)
                    .dataVal(String.valueOf(entity.getConsumption()))
                    .time(DateUtil.format(entity.getRecordDate(), DateUtil.DATE_FORMAT))
                    .build();
        }
        return build;
    }
}
