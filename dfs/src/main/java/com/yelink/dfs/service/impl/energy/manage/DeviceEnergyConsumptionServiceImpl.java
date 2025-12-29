package com.yelink.dfs.service.impl.energy.manage;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.energy.manage.EnergyTimeIntervalTypeEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.energy.manage.DeviceEnergyConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.DeviceTimePeriodEnergyConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.EnergyTimeIntervalEntity;
import com.yelink.dfs.entity.energy.manage.EnergyTimePeriodEntity;
import com.yelink.dfs.entity.energy.manage.dto.ConsumptionPageDTO;
import com.yelink.dfs.entity.energy.manage.dto.DeviceDTO;
import com.yelink.dfs.entity.energy.manage.dto.EnergyConsumptionPageDTO;
import com.yelink.dfs.mapper.energy.manage.DeviceEnergyConsumptionMapper;
import com.yelink.dfs.open.v1.device.dto.DeviceConsumptionDTO;
import com.yelink.dfs.open.v1.device.dto.DeviceConsumptionRangeDTO;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.energy.manage.DeviceEnergyConsumptionService;
import com.yelink.dfs.service.energy.manage.DeviceTimePeriodEnergyConsumptionService;
import com.yelink.dfs.service.energy.manage.EnergyTimeIntervalService;
import com.yelink.dfs.service.energy.manage.EnergyTimePeriodService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.dto.MyPage;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-26 21:44
 */
@Service
public class DeviceEnergyConsumptionServiceImpl extends BaseDeviceConsumptionServiceImpl<DeviceEnergyConsumptionMapper, DeviceEnergyConsumptionEntity> implements DeviceEnergyConsumptionService {
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private DeviceEnergyConsumptionMapper deviceEnergyConsumptionMapper;
    @Resource
    private EnergyTimeIntervalService energyTimeIntervalService;
    @Resource
    private EnergyTimePeriodService energyTimePeriodService;
    @Resource
    private DeviceTimePeriodEnergyConsumptionService deviceTimePeriodEnergyConsumptionService;

    @Override
    public Page<DeviceEnergyConsumptionEntity> getList(String deviceIds, String deviceNames, String deviceCodes, String start, String end, Integer current, Integer size) {
        QueryWrapper<DeviceEnergyConsumptionEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<DeviceEnergyConsumptionEntity> wrapper = queryWrapper.lambda();
        if (StringUtils.isNotBlank(deviceNames)) {
            List<String> list = Arrays.stream(deviceNames.split(Constant.SEP)).collect(Collectors.toList());
            wrapper.in(DeviceEnergyConsumptionEntity::getDeviceName, list);
        }
        if (StringUtils.isNotBlank(deviceCodes)) {
            List<String> list = Arrays.stream(deviceCodes.split(Constant.SEP)).collect(Collectors.toList());
            wrapper.in(DeviceEnergyConsumptionEntity::getDeviceCode, list);
        }
        if (StringUtils.isNotBlank(deviceIds)) {
            List<Integer> list = Arrays.stream(deviceIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            wrapper.in(DeviceEnergyConsumptionEntity::getDeviceId, list);
        }
        if (StringUtils.isBlank(start) && StringUtils.isBlank(end)) {
            Date endDate = new Date();
            Date startDate = DateUtil.addDate(endDate, -30);
            SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
            end = format.format(endDate);
            start = format.format(startDate);
        }
        WrapperUtil.between(wrapper, DeviceEnergyConsumptionEntity::getRecordDate, start, end);
        wrapper.orderByDesc(DeviceEnergyConsumptionEntity::getRecordDate)
                .orderByDesc(DeviceEnergyConsumptionEntity::getId);
        Page<DeviceEnergyConsumptionEntity> page = new Page<>();
        if (current == null || size == null) {
            List<DeviceEnergyConsumptionEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), wrapper);
        }
        // 预测电费
        setForecastElectricity(page.getRecords());

        MyPage<DeviceEnergyConsumptionEntity> myPage = new MyPage<>(page.getCurrent(), page.getSize());
        myPage.setRecords(page.getRecords()).setTotal(page.getTotal());

        //统计汇总
        EnergyConsumptionPageDTO pageDTO = getSumForList(queryWrapper);
        myPage.setDto(pageDTO);
        return myPage;
    }

    /**
     * 设置‘预测电费’字段数据
     */
    private void setForecastElectricity(List<DeviceEnergyConsumptionEntity> deviceEnergyConsumptions) {
        // 按时间分组
        Map<Date, List<DeviceEnergyConsumptionEntity>> dateDeviceEnergyConsumptionsMap = deviceEnergyConsumptions.stream().collect(Collectors.groupingBy(DeviceEnergyConsumptionEntity::getRecordDate));

        for (Map.Entry<Date, List<DeviceEnergyConsumptionEntity>> entry : dateDeviceEnergyConsumptionsMap.entrySet()) {
            // yyyy-MM-dd
            Date curDate = entry.getKey();
            List<DeviceEnergyConsumptionEntity> curDateDeviceEnergyConsumptions = entry.getValue();

            // 查询当前时间属于那个失效时间段内
            EnergyTimeIntervalEntity effectiveTime = energyTimeIntervalService.lambdaQuery()
                    .eq(EnergyTimeIntervalEntity::getRelateType, EnergyTimeIntervalTypeEnum.EFFECTIVE_TIME.getCode())
                    .le(EnergyTimeIntervalEntity::getStartTime, curDate)
                    .ge(EnergyTimeIntervalEntity::getEndTime, curDate)
                    .one();
            if (Objects.isNull(effectiveTime)) {
                continue;
            }
            // 查询对应尖峰平谷的电费价
            List<EnergyTimePeriodEntity> timePeriods = energyTimePeriodService.lambdaQuery()
                    .eq(EnergyTimePeriodEntity::getConfigId, effectiveTime.getRelateId())
                    .list();
            // 尖峰平谷对应的电费价
            Map<Integer, Double> nameTypeElectricityMap = timePeriods.stream().collect(Collectors.toMap(EnergyTimePeriodEntity::getNameType, v -> {
                double electricity = Objects.isNull(v.getElectricity()) ? 0 : v.getElectricity();
                double transmissionElectricity = Objects.isNull(v.getTransmissionElectricity()) ? 0 : v.getTransmissionElectricity();
                return MathUtil.add(electricity, transmissionElectricity);
            }));
            List<Integer> deviceIds = curDateDeviceEnergyConsumptions.stream().map(DeviceEnergyConsumptionEntity::getDeviceId).collect(Collectors.toList());
            // 查询各个设备在当天时间尖峰平谷的耗电量
            List<DeviceTimePeriodEnergyConsumptionEntity> deviceTimePeriodEnergyConsumption = deviceTimePeriodEnergyConsumptionService.lambdaQuery()
                    .in(DeviceTimePeriodEnergyConsumptionEntity::getDeviceId, deviceIds)
                    .eq(DeviceTimePeriodEnergyConsumptionEntity::getRecordDate, curDate)
                    .list();
            Map<Integer, List<DeviceTimePeriodEnergyConsumptionEntity>> deviceIdRecordsMap = deviceTimePeriodEnergyConsumption.stream().collect(Collectors.groupingBy(DeviceTimePeriodEnergyConsumptionEntity::getDeviceId));

            for (DeviceEnergyConsumptionEntity deviceConsumption : curDateDeviceEnergyConsumptions) {
                List<DeviceTimePeriodEnergyConsumptionEntity> timePeriodConsumptions = deviceIdRecordsMap.getOrDefault(deviceConsumption.getDeviceId(), new ArrayList<>());
                double sum = timePeriodConsumptions.stream().mapToDouble(res -> MathUtil.mul(res.getConsumption(), nameTypeElectricityMap.getOrDefault(res.getNameType(), 0.0))).sum();
                // 银行家舍入法进行舍入，最后展示的值精确的到小数点后两位
                sum = BigDecimal.valueOf(sum).setScale(2, RoundingMode.HALF_EVEN).doubleValue();
                // 预测电费
                deviceConsumption.setForecastElectricity(sum);
            }
        }
    }

    /**
     * 统计汇总
     *
     * @param queryWrapper
     * @return
     */
    private EnergyConsumptionPageDTO getSumForList(QueryWrapper<DeviceEnergyConsumptionEntity> queryWrapper) {
        queryWrapper.select("IFNULL(sum(consumption),0) AS consumption");
        DeviceEnergyConsumptionEntity entity = this.getOne(queryWrapper);
        EnergyConsumptionPageDTO build = EnergyConsumptionPageDTO.builder().build();
        if (entity == null) {
            return build;
        }
        //已检查数量
        build.setConsumption(entity.getConsumption());
        return build;

    }


    /**
     * 构造合适的数据给前台，返回map
     *
     * @param deviceEnergyConsumptionEntityList
     * @param start
     * @param end
     * @return
     */
    private Map<String, List<DeviceEnergyConsumptionEntity>> getStringListMap(List<DeviceEnergyConsumptionEntity> deviceEnergyConsumptionEntityList, String start, String end) {
        deviceEnergyConsumptionEntityList.sort((Comparator.comparing(DeviceEnergyConsumptionEntity::getRecordDate)));
        Map<String, List<DeviceEnergyConsumptionEntity>> map = new HashMap<>(12);
        if (!CollectionUtils.isEmpty(deviceEnergyConsumptionEntityList)) {
            SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
            //按天，按设备
            map = deviceEnergyConsumptionEntityList.stream().collect(Collectors
                    .groupingBy(o -> format.format(o.getRecordDate()), LinkedHashMap::new, Collectors.toList()));
        }
        //补全日期
        Date endDate;
        int interval;
        DeviceEnergyConsumptionEntity deviceEnergyConsumptionEntity;
        if (StringUtils.isBlank(start) && StringUtils.isBlank(end)) {
            endDate = new Date();
            //获取最新的一条数据
            deviceEnergyConsumptionEntity = getDeviceEnergyConsumptionEntity();
        } else {
            Date startDate = DateUtil.parse(start, DateUtil.DATE_FORMAT);
            endDate = DateUtil.parse(end, DateUtil.DATE_FORMAT);
            interval = DateUtil.getDaysBetweenDays(endDate, startDate).intValue() + 1;
            //获取最新的一条数据
            deviceEnergyConsumptionEntity = getEntityByStartAndEnd(start, end);
        }
        if (deviceEnergyConsumptionEntity == null) {
            return map;
        }
        Date recordDate = deviceEnergyConsumptionEntity.getRecordDate();
        interval = DateUtil.getDaysBetweenDays(recordDate, endDate).intValue() + 1;
        for (int i = 0; i < interval; i++) {
            Date date = DateUtil.addDate(recordDate, i);
            String dateStr = DateUtil.format(date, DateUtil.DATE_FORMAT);
            if (!map.containsKey(dateStr)) {
                map.put(dateStr, new ArrayList<>());
            }
        }
        //曲线要造合适的数据结构给前台
        Map<Integer, String> collect = deviceEnergyConsumptionEntityList.stream().collect(Collectors
                .toMap(DeviceEnergyConsumptionEntity::getDeviceId, DeviceEnergyConsumptionEntity::getDeviceName, (o1, o2) -> o1));
        for (Map.Entry<String, List<DeviceEnergyConsumptionEntity>> entry : map.entrySet()) {
            List<DeviceEnergyConsumptionEntity> lists = entry.getValue();
            List<Integer> ids = lists.stream().map(DeviceEnergyConsumptionEntity::getDeviceId).collect(Collectors.toList());
            for (Map.Entry<Integer, String> stringEntry : collect.entrySet()) {
                Integer id = stringEntry.getKey();
                if (!ids.contains(id)) {
                    DeviceEnergyConsumptionEntity energyConsumption = new DeviceEnergyConsumptionEntity();
                    energyConsumption.setDeviceId(id);
                    energyConsumption.setDeviceName(stringEntry.getValue());
                    energyConsumption.setConsumption(0.0);
                    lists.add(energyConsumption);
                }
            }
        }
        return map;
    }

    private DeviceEnergyConsumptionEntity getEntityByStartAndEnd(String start, String end) {
        LambdaQueryWrapper<DeviceEnergyConsumptionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(DeviceEnergyConsumptionEntity::getRecordDate, start, end)
                .orderByDesc(DeviceEnergyConsumptionEntity::getRecordDate)
                .orderByDesc(DeviceEnergyConsumptionEntity::getId)
                .last("limit 1");
        return this.getOne(wrapper);
    }

    private DeviceEnergyConsumptionEntity getDeviceEnergyConsumptionEntity() {
        LambdaQueryWrapper<DeviceEnergyConsumptionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(DeviceEnergyConsumptionEntity::getRecordDate)
                .orderByDesc(DeviceEnergyConsumptionEntity::getId)
                .last("limit 1");
        return this.getOne(wrapper);
    }

    @Override
    public List<DeviceDTO> getDevices() {
        LambdaQueryWrapper<DeviceEnergyConsumptionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(DeviceEnergyConsumptionEntity::getDeviceCode, DeviceEnergyConsumptionEntity::getDeviceName)
                .groupBy(Arrays.asList(DeviceEnergyConsumptionEntity::getDeviceCode, DeviceEnergyConsumptionEntity::getDeviceName));
        List<DeviceEnergyConsumptionEntity> list = this.list(wrapper);
        Map<String, String> map = list.stream().collect(Collectors
                .toMap(DeviceEnergyConsumptionEntity::getDeviceCode, DeviceEnergyConsumptionEntity::getDeviceName, (o1, o2) -> o2));
        ArrayList<DeviceDTO> dtos = new ArrayList<>();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            dtos.add(DeviceDTO.builder().code(entry.getKey()).name(entry.getValue()).build());
        }
        return dtos;
    }

    @Override
    public Page<IndicatorEntityDTO> getHistoryList(Integer deviceId, Date startDate, Date endDate, Integer current, Integer size) {
        LambdaQueryWrapper<DeviceEnergyConsumptionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceEnergyConsumptionEntity::getDeviceId, deviceId)
                .between(startDate == null && endDate != null, DeviceEnergyConsumptionEntity::getRecordDate, startDate, endDate)
                .orderByDesc(DeviceEnergyConsumptionEntity::getRecordDate)
                .orderByDesc(DeviceEnergyConsumptionEntity::getId);
        List<DeviceEnergyConsumptionEntity> list;
        Page<IndicatorEntityDTO> page = new Page<>();
        if (current == null || size == null) {
            list = this.list(wrapper);
            page.setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            Page<DeviceEnergyConsumptionEntity> entityPage = this.page(new Page<>(current, size), wrapper);
            list = entityPage.getRecords();
            page.setTotal(entityPage.getTotal()).setCurrent(current).setSize(size);
        }
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        List<IndicatorEntityDTO> dtoList = new ArrayList<>(list.size());
        for (DeviceEnergyConsumptionEntity entity : list) {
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
    public Map<String, List<DeviceDTO>> getListDeviceByType() {
        //获取能耗表中的设备编号名称
        LambdaQueryWrapper<DeviceEnergyConsumptionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(DeviceEnergyConsumptionEntity::getDeviceId)
                .groupBy(DeviceEnergyConsumptionEntity::getDeviceId);
        List<DeviceEnergyConsumptionEntity> entities = this.list(wrapper);
        if (CollectionUtils.isEmpty(entities)) {
            return new HashMap<>();
        }
        List<Integer> deviceIds = entities.stream().map(DeviceEnergyConsumptionEntity::getDeviceId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<DeviceEntity> deviceEntities = deviceService.listByIds(deviceIds);
        Map<String, List<DeviceEntity>> listMap = deviceEntities.stream().filter(o -> StringUtils.isNotBlank(o.getTypeName())).collect(Collectors.groupingBy(DeviceEntity::getTypeName));
        HashMap<String, List<DeviceDTO>> hashMap = new HashMap<>();
        for (Map.Entry<String, List<DeviceEntity>> entry : listMap.entrySet()) {
            List<DeviceEntity> value = entry.getValue();
            List<DeviceDTO> dtos = value.stream().map(o -> DeviceDTO.builder().code(o.getDeviceCode()).name(o.getDeviceName()).build()).collect(Collectors.toList());
            hashMap.put(entry.getKey(), dtos);
        }
        return hashMap;

    }

    @Override
    public Map<String, List<DeviceEnergyConsumptionEntity>> getLines(String deviceNames, String deviceCodes, String start, String end) {
        Page<DeviceEnergyConsumptionEntity> page = getList(null, deviceNames, deviceCodes, start, end, null, null);
        List<DeviceEnergyConsumptionEntity> records = page.getRecords();
        return getStringListMap(records, start, end);
    }

    @Override
    public DeviceEnergyConsumptionEntity getByDeviceCodeAndName(DeviceConsumptionDTO dto) {
        LambdaQueryWrapper<DeviceEnergyConsumptionEntity> wrapper = new LambdaQueryWrapper<>();

        DeviceEntity one;
        if (StringUtils.isNotBlank(dto.getDeviceCode())) {
            wrapper.eq(DeviceEnergyConsumptionEntity::getDeviceCode, dto.getDeviceCode());
        } else if (StringUtils.isNotBlank(dto.getDeviceName())) {
            one = deviceService.lambdaQuery().eq(DeviceEntity::getDeviceName, dto.getDeviceName()).one();
            if (one == null) {
                return null;
            }
            wrapper.eq(DeviceEnergyConsumptionEntity::getDeviceCode, one.getDeviceCode());
        }
        wrapper.eq(DeviceEnergyConsumptionEntity::getRecordDate, dto.getTime());
        return this.getOne(wrapper);
    }

    @Override
    public DeviceEnergyConsumptionEntity getByDeviceCodeByTimeRange(DeviceConsumptionRangeDTO dto) {

        String deviceCode = null;
        if (StringUtils.isNotBlank(dto.getDeviceCode())) {
            deviceCode = dto.getDeviceCode();
        } else if (StringUtils.isNotBlank(dto.getDeviceName())) {
            DeviceEntity one = deviceService.lambdaQuery().eq(DeviceEntity::getDeviceName, dto.getDeviceName()).one();
            if (one == null) {
                return null;
            }
            deviceCode = one.getDeviceCode();
        }

        return deviceEnergyConsumptionMapper.getByDeviceCodeByTimeRange(deviceCode, dto.getStartTime(), dto.getEndTime());
    }

    @Override
    public Page<DeviceEnergyConsumptionEntity> consumptionPage(ConsumptionPageDTO dto) {
        Page<DeviceEnergyConsumptionEntity> result = super.consumptionPage(dto);
        // 电费
        setForecastElectricity(result.getRecords());
        return result;
    }

}
