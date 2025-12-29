package com.yelink.dfs.service.impl.energy.manage;


import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.screen.TimeRangeEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.energy.manage.BaseDeviceConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.dto.ConsumptionPageDTO;
import com.yelink.dfs.entity.energy.manage.vo.ConsumptionVO;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.mapper.energy.manage.BaseDeviceConsumptionMapper;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.energy.manage.BaseDeviceConsumptionService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.apache.commons.lang3.StringUtils;

import jakarta.annotation.Resource;
import java.lang.reflect.ParameterizedType;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 通用的 能耗实时
 * @author idea
 */
public abstract class BaseDeviceConsumptionServiceImpl<M extends BaseMapper<T>, T extends BaseDeviceConsumptionEntity<T>> extends ServiceImpl<M, T> implements BaseDeviceConsumptionService<T> {

    public final Class<T> tClass;

    @Resource
    private GridService gridService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private BaseDeviceConsumptionMapper baseDeviceConsumptionMapper;

    @SuppressWarnings("unchecked")
    public BaseDeviceConsumptionServiceImpl() {
        ParameterizedType type = (ParameterizedType)this.getClass().getGenericSuperclass();
        tClass = (Class<T>) type.getActualTypeArguments()[1];
    }
    private String tableName() {
        TableName annotation = tClass.getAnnotation(TableName.class);
        return annotation.value();
    }

    @Override
    public Page<T> consumptionPage(ConsumptionPageDTO dto) {
        Page<T> page = dto.buildPage();
        // 格式化时间范围
        if(dto.getStart() == null && dto.getEnd() == null) {
            Date now = new Date();
            dto.setEnd(now);
            dto.setStart(DateUtil.addDate(now, -30));
        }
        // 设备id
        if (StringUtils.isNotBlank(dto.getGids()) || StringUtils.isNotBlank(dto.getDeviceNames()) || StringUtils.isNotBlank(dto.getDeviceCodes())) {
            LambdaQueryWrapper<DeviceEntity> deviceWrapper = Wrappers.lambdaQuery(DeviceEntity.class);
            // 车间 -> 找设备
            if(StringUtils.isNotBlank(dto.getGids())) {
                List<Integer> gids = Arrays.stream(dto.getGids().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
                deviceWrapper.in(DeviceEntity::getGid, gids);
            }
            if(StringUtils.isNotBlank(dto.getDeviceNames())) {
                List<String> deviceNames = Arrays.stream(dto.getDeviceNames().split(Constant.SEP)).collect(Collectors.toList());
                deviceWrapper.in(DeviceEntity::getDeviceName, deviceNames);
            }
            if(StringUtils.isNotBlank(dto.getDeviceCodes())) {
                List<String> deviceCodes = Arrays.stream(dto.getDeviceCodes().split(Constant.SEP)).collect(Collectors.toList());
                deviceWrapper.in(DeviceEntity::getDeviceCode, deviceCodes);
            }
            List<DeviceEntity> devices = deviceService.list(deviceWrapper);
            if(CollUtil.isEmpty(devices)) {
                return page;
            }
            dto.setDeviceIds(devices.stream().map(DeviceEntity::getDeviceId).collect(Collectors.toList()));
        }

        // 时间单位
        // 校验
        TimeRangeEnum timeUnit = TimeRangeEnum.getByCode(dto.getTimeUnit());
        if(timeUnit == null) {
            throw new ResponseException("时间单位格式有误");
        }
        // 按日 - 直接查
        if(timeUnit == TimeRangeEnum.DAY) {
            LambdaQueryWrapper<T> wrapper = Wrappers.lambdaQuery(tClass);
            if(CollUtil.isNotEmpty(dto.getDeviceIds())) {
                wrapper.in(T::getDeviceId, dto.getDeviceIds());
            }
            wrapper.between(T::getRecordDate, dto.getStart(), dto.getEnd());
            wrapper.orderByDesc(T::getId);
            this.page(page, wrapper);

            //按月, 走sql
        }else if(timeUnit == TimeRangeEnum.MONTH) {
            dto.setTableName(tableName());
            // 先转成 mapper 的格式
            Page<ConsumptionVO> page2 = JacksonUtil.convertPage(page, ConsumptionVO.class);
            baseDeviceConsumptionMapper.consumptionMonthPage(dto, page2);
            // 再转回来
            page = JacksonUtil.convertPage(page2, tClass);
            // 把日期赋予上去
            page.getRecords().forEach(e -> e.setRecordDate(DateUtil.parse(e.getRecordDateStr(), DateUtil.MONTH_FORMAT)));

        }else {
            throw new ResponseException("只能按日 或 按月");
        }
        // 车间信息
        List<T> records = page.getRecords();
        if(CollUtil.isNotEmpty(records)) {
            List<Integer> deviceIds = records.stream().map(T::getDeviceId).distinct().collect(Collectors.toList());
            List<DeviceEntity> devices = deviceService.listByIds(deviceIds);
            List<Integer> gids = devices.stream().map(DeviceEntity::getGid).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            if(CollUtil.isNotEmpty(gids)) {
                List<GridEntity> grids = gridService.listByIds(gids);
                Map<Integer, String> gridIdNameMap = grids.stream().collect(Collectors.toMap(GridEntity::getGid, GridEntity::getGname));
                // 设备id -> 车间名称 Map
                Map<Integer, String> deviceIdGridNameMap = devices.stream().collect(Collectors.toMap(DeviceEntity::getDeviceId, e -> gridIdNameMap.get(e.getGid())));
                for (T record : records) {
                    record.setGridName(deviceIdGridNameMap.get(record.getDeviceId()));
                }
            }
        }

        return page;
    }
}