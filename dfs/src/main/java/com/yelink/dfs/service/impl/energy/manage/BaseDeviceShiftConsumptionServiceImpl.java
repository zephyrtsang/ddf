package com.yelink.dfs.service.impl.energy.manage;


import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.energy.manage.BaseDeviceShiftConsumptionEntity;
import com.yelink.dfs.entity.shift.ShiftDTO;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.energy.manage.BaseDeviceShiftConsumptionService;
import com.yelink.dfs.service.shift.ShiftService;
import org.apache.commons.lang3.StringUtils;

import jakarta.annotation.Resource;
import java.lang.reflect.ParameterizedType;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 通用的 班次能耗类
 *
 * @author idea
 */
public abstract class BaseDeviceShiftConsumptionServiceImpl<M extends BaseMapper<T>, T extends BaseDeviceShiftConsumptionEntity<T>> extends ServiceImpl<M, T> implements BaseDeviceShiftConsumptionService<T> {

    @Resource
    private IndicatorService indicatorService;

    @Resource
    private ShiftService shiftService;

    public final Class<T> tClass;

    @SuppressWarnings("unchecked")
    public BaseDeviceShiftConsumptionServiceImpl() {
        ParameterizedType type = (ParameterizedType) this.getClass().getGenericSuperclass();
        tClass = (Class<T>) type.getActualTypeArguments()[1];
    }

    @Override
    public void dealShiftConsumption(Integer deviceId, String deviceCode, String deviceName, String targetName, Double currentGas, ShiftDTO shift) {
        IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(targetName);
        String fieldName = dto.getFieldName();
        String tableName = dto.getTableName();
        T one = this.getOne(
                Wrappers.lambdaQuery(tClass)
                        .eq(T::getDeviceId, deviceId)
                        .eq(T::getShiftStartTime, shift.getStartTime())
                        .eq(T::getShiftEndTime, shift.getEndTime())
                        .eq(T::getShiftId, shift.getId())
                        .last("limit 1")
        );

        if (one != null) {
            T updateOne = BeanUtil.copyProperties(new Object(), tClass);
            updateOne.setId(one.getId());
            updateOne.setShiftEndConsumption(currentGas);
            updateOne.setConsumption(currentGas - one.getShiftStartConsumption());
            this.updateById(updateOne);
            return;
        }

        //处理上一个班次的记录
        //查询出上一个班次结束前一条数据并更新shiftEndConsumption
        T lastShiftRecord = this.getOne(
                Wrappers.lambdaQuery(tClass)
                        .eq(T::getDeviceId, deviceId)
                        .eq(T::getShiftEndTime, shift.getEndTime())
                        .orderByDesc(T::getShiftEndTime)
                        .orderByDesc(T::getId)
                        .last("limit 1")
        );
        if (lastShiftRecord != null) {
            //时间段内查询，减少数据库扫描
            IndicatorEntityDTO latestValByTime = indicatorService.getLatestValByTimeEfficiently(tableName, fieldName, deviceId,
                    lastShiftRecord.getShiftStartTime(), lastShiftRecord.getShiftEndTime());

            if (latestValByTime != null) {
                Double shiftEndConsumption = Double.valueOf(latestValByTime.getDataVal());
                T updateOne = BeanUtil.copyProperties(new Object(), tClass);
                updateOne.setId(lastShiftRecord.getId());
                updateOne.setShiftEndConsumption(shiftEndConsumption);
                updateOne.setConsumption(shiftEndConsumption - lastShiftRecord.getShiftStartConsumption());
                this.updateById(updateOne);
            }
        }

        //查询出本班次开始前一条数据赋值shiftStartConsumption并插入
        Date previousShiftStartTime = lastShiftRecord == null ? null : lastShiftRecord.getShiftStartTime();
        IndicatorEntityDTO latestValByTime = indicatorService.getLatestValByTimeEfficiently(tableName, fieldName, deviceId, previousShiftStartTime, shift.getStartTime());

        if (latestValByTime == null || StringUtils.isBlank(latestValByTime.getDataVal())) {
            return;
        }

        Double shiftStartConsumption = Double.valueOf(latestValByTime.getDataVal());

        T saveOne = BeanUtil.copyProperties(new Object(), tClass);
        saveOne.setDeviceId(deviceId);
        saveOne.setDeviceCode(deviceCode);
        saveOne.setDeviceName(deviceName);
        saveOne.setShiftId(shift.getId());
        saveOne.setShiftStartTime(shift.getStartTime());
        saveOne.setShiftEndTime(shift.getEndTime());
        saveOne.setShiftStartConsumption(shiftStartConsumption);
        saveOne.setShiftEndConsumption(currentGas);
        saveOne.setConsumption(currentGas - shiftStartConsumption);
        saveOne.setRecordDate(shift.getRecordDate());

        this.save(saveOne);
    }

    @Override
    public Double getCurrentShiftConsumption(List<String> deviceCodeList) {
        ShiftDTO shift = shiftService.getShitByCurrentTime();
        List<T> list = this.list(
                Wrappers.lambdaQuery(tClass)
                        .in(T::getDeviceCode, deviceCodeList)
                        .eq(T::getRecordDate, shift.getRecordDate())
                        .eq(T::getShiftId, shift.getId())
                        .last("limit 1")
        );

        return list.stream().mapToDouble(T::getConsumption).filter(Objects::nonNull).sum();
    }
}
