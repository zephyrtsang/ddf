package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.device.DeviceAddTypeEnum;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.entity.device.dto.DeviceRunDateVo;
import com.yelink.dfs.entity.device.dto.DeviceRunOrderVo;
import com.yelink.dfs.entity.target.record.RecordDeviceDayRunEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceDayUnionEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.target.record.RecordDeviceDayRunMapper;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.target.record.RecordDeviceDayRunService;
import com.yelink.dfs.service.target.record.RecordDeviceDayUnionService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 11:47
 */
@Service
@AllArgsConstructor
public class RecordDeviceDayRunServiceImpl extends ServiceImpl<RecordDeviceDayRunMapper, RecordDeviceDayRunEntity> implements RecordDeviceDayRunService {

    private RecordDeviceDayUnionService deviceDayUnionService;
    private DeviceService deviceService;
    private SysUserService userService;

    /**
     * 获取设备运行时间记录列表
     *
     * @param start
     * @param end
     * @param current
     * @param size
     * @return
     */
    @Override
    public Page<RecordDeviceDayRunEntity> getList(Integer deviceId, String start, String end, Integer current, Integer size) {
        LambdaQueryWrapper<RecordDeviceDayRunEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(RecordDeviceDayRunEntity::getDeviceId, deviceId);
        if (StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end)) {
            start = DateUtil.dateToDateTime(start, DateUtil.DATETIME_FORMAT);
            end = DateUtil.dateToDateTime(end, DateUtil.DATETIME_FORMAT);
            lambda.between(RecordDeviceDayRunEntity::getRecordDate, start, end);
        }
        Page<RecordDeviceDayRunEntity> page = new Page<>();
        if (current == null || size == null) {
            List<RecordDeviceDayRunEntity> list = this.list(lambda);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), lambda);
        }
        List<RecordDeviceDayRunEntity> records = page.getRecords();
        records.forEach(entity -> entity.setStateName(DevicesStateEnum.getNameByCode(entity.getState())));
        return page;
    }

    /**
     * 添加设备运行记录
     *
     * @param entity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRunRecord(RecordDeviceDayRunEntity entity) {
        Date date = DateUtil.getDayBegin(entity.getRecordDate());
        entity.setRecordDate(date);
        setState(entity);
        if (entity.getAddType().equals(DeviceAddTypeEnum.DEVICE_FINISH.getType())) {
            checkFinishType(entity);
        }
        double duration = DateUtil.getDurationDaySpan(entity.getStartTime(), entity.getEndTime());
        entity.setDuration(duration);
        this.save(entity);
        //计算设备的当天工单各项值
        String orderNumber = entity.getOrderNumber();
        if (StringUtils.isNotBlank(orderNumber)) {
            deviceDayUnionService.calculateRate(
                    RecordDeviceDayUnionEntity.builder()
                            .deviceId(entity.getDeviceId())
                            .orderNumber(orderNumber)
                            .recordDate(entity.getRecordDate())
                            .build());
        }
        //更新某个设备的所有指标记录的批次号
        deviceService.updateTargetBatch(entity);
    }

    private void checkFinishType(RecordDeviceDayRunEntity entity) {
        String orderNumber = entity.getOrderNumber();
        Integer deviceId = entity.getDeviceId();
        Date recordDate = entity.getRecordDate();
        LambdaQueryWrapper<RecordDeviceDayRunEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(RecordDeviceDayRunEntity::getDeviceId, deviceId)
                .eq(RecordDeviceDayRunEntity::getRecordDate, recordDate)
                .eq(RecordDeviceDayRunEntity::getOrderNumber, orderNumber)
                .eq(RecordDeviceDayRunEntity::getAddType, DeviceAddTypeEnum.DEVICE_FINISH.getType());
        if (count(lambda) > 0) {
            throw new ResponseException(RespCodeEnum.DEVICE_FINISH_REPORT_IS_EXIST);
        }
    }

    private void setState(RecordDeviceDayRunEntity entity) {
        String addType = entity.getAddType();
        if (addType.equals(DeviceAddTypeEnum.DEVICE_FINISH.getType())) {
            if (StringUtils.isBlank(entity.getOrderNumber()) || StringUtils.isBlank(entity.getOrderName())) {
                throw new ResponseException(RespCodeEnum.DEVICE_WORK_ORDER_IS_BLANK);
            }
        }
        if (addType.equals(DeviceAddTypeEnum.DEVICE_RUN.getType())) {
            entity.setState(DevicesStateEnum.RUNNING.getCode());
        }
        if (addType.equals(DeviceAddTypeEnum.DEVICE_STOP.getType())) {
            entity.setState(DevicesStateEnum.STOP.getCode());
        }
    }

    /**
     * 修改设备运行记录
     *
     * @param entity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRunRecord(RecordDeviceDayRunEntity entity) {
        setState(entity);
        double duration = DateUtil.getDurationDaySpan(entity.getStartTime(), entity.getEndTime());
        entity.setDuration(duration);
        LambdaUpdateWrapper<RecordDeviceDayRunEntity> lambda = new LambdaUpdateWrapper<>();
        lambda.eq(RecordDeviceDayRunEntity::getId, entity.getId())
                .set(RecordDeviceDayRunEntity::getStopType, entity.getStopType())
                .set(RecordDeviceDayRunEntity::getState, entity.getState())
                .set(RecordDeviceDayRunEntity::getStartTime, entity.getStartTime())
                .set(RecordDeviceDayRunEntity::getEndTime, entity.getEndTime())
                .set(RecordDeviceDayRunEntity::getDuration, entity.getDuration())
                .set(RecordDeviceDayRunEntity::getRemark, entity.getRemark())
                .set(RecordDeviceDayRunEntity::getUpdateBy, entity.getUpdateBy())
                .set(RecordDeviceDayRunEntity::getUpdateTime, entity.getUpdateTime());
        this.update(lambda);
        //计算设备的当天工单各项值
        String orderNumber = entity.getOrderNumber();
        if (StringUtils.isNotBlank(orderNumber)) {
            deviceDayUnionService.calculateRate(
                    RecordDeviceDayUnionEntity.builder()
                            .deviceId(entity.getDeviceId())
                            .orderNumber(orderNumber)
                            .recordDate(DateUtil.getDayBegin(entity.getRecordDate()))
                            .build());
        }
        //更新某个设备的所有指标记录的批次号
        deviceService.updateTargetBatch(entity);

    }

    /**
     * 删除设备运行记录
     *
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RecordDeviceDayRunEntity deleteRunRecord(Integer id) {
        RecordDeviceDayRunEntity entity = this.getById(id);
        if (entity != null) {
            this.removeById(id);
            //计算设备的当天工单各项值
            String orderNumber = entity.getOrderNumber();
            if (StringUtils.isNotBlank(orderNumber)) {
                deviceDayUnionService.calculateRate(
                        RecordDeviceDayUnionEntity.builder()
                                .deviceId(entity.getDeviceId())
                                .orderNumber(orderNumber)
                                .recordDate(DateUtil.getDayBegin(entity.getRecordDate()))
                                .build());
            }
            //删除某个设备的所有指标记录的批次号
            deviceService.deleteTargetBatch(entity);
        }
        return entity;
    }

    @Override
    public RecordDeviceDayRunEntity getDetail(Integer id) {
        return this.getById(id);
    }

    /**
     * 合并数据的列表
     *
     * @param deviceId
     * @param orderName
     * @param start
     * @param end
     * @param current
     * @param size
     * @return
     */
    @Override
    public Page<DeviceRunDateVo> getRunAndFinishList(Integer deviceId, String orderName, String start, String end, Integer current, Integer size) {
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        LambdaQueryWrapper<RecordDeviceDayRunEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(RecordDeviceDayRunEntity::getDeviceId, deviceId);
        //通过条件获取分页
        Page<RecordDeviceDayRunEntity> datePage = getPage(deviceId, orderName, start, end, current, size);
        List<Date> dates = datePage.getRecords().stream().map(RecordDeviceDayRunEntity::getRecordDate).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(dates)) {
            lambda.in(RecordDeviceDayRunEntity::getRecordDate, dates);
        }
        if (StringUtils.isNotBlank(orderName)) {
            lambda.like(RecordDeviceDayRunEntity::getOrderName, orderName);
        }
        lambda.orderByDesc(RecordDeviceDayRunEntity::getRecordDate);
        List<RecordDeviceDayRunEntity> list = this.list(lambda);
        setNickName(list);
        //所查询数据先按天分组
        Map<String, List<RecordDeviceDayRunEntity>> dateMap = list.stream().collect(Collectors.groupingBy(o -> format.format(o.getRecordDate()), LinkedHashMap::new, Collectors.toList()));
        List<DeviceRunDateVo> deviceRunDateVos = new ArrayList<>();
        for (Map.Entry<String, List<RecordDeviceDayRunEntity>> dateEntry : dateMap.entrySet()) {
            String dateStr = dateEntry.getKey();
            List<RecordDeviceDayRunEntity> dateList = dateEntry.getValue();
            List<RecordDeviceDayRunEntity> unclassified = dateList.stream().filter(o -> StringUtils.isBlank(o.getOrderNumber())).collect(Collectors.toList());
            //再按工单分组【按工单名称分组】
            Map<String, List<RecordDeviceDayRunEntity>> orderMap = dateList.stream().filter(o -> StringUtils.isNotBlank(o.getOrderName()) && o.getDuration() != null).collect(Collectors.groupingBy(RecordDeviceDayRunEntity::getOrderName));
            List<DeviceRunOrderVo> batchList = new ArrayList<>();
            for (Map.Entry<String, List<RecordDeviceDayRunEntity>> orderEntry : orderMap.entrySet()) {
                String workOrderName = orderEntry.getKey();
                List<RecordDeviceDayRunEntity> entities = orderEntry.getValue();
                double runDuration = entities.stream().filter(o -> o.getState() != null && o.getState().equals(DevicesStateEnum.RUNNING.getCode())).mapToDouble(RecordDeviceDayRunEntity::getDuration).sum();
                double downDuration = entities.stream().filter(o -> o.getState() != null && o.getState().equals(DevicesStateEnum.STOP.getCode())).mapToDouble(RecordDeviceDayRunEntity::getDuration).sum();
                DeviceRunOrderVo runOrderVo = DeviceRunOrderVo.builder().orderNumber(workOrderName).totalRunTime(runDuration).totalDowntime(downDuration).runRecordList(entities).build();
                batchList.add(runOrderVo);
            }
            DeviceRunDateVo build = DeviceRunDateVo.builder().dateTime(dateStr).batchList(batchList).unclassified(unclassified).build();
            deviceRunDateVos.add(build);
        }
        Page<DeviceRunDateVo> page = new Page<>(current, size, datePage.getTotal());
        page.setRecords(deviceRunDateVos);
        return page;
    }

    private void setNickName(List<RecordDeviceDayRunEntity> list) {
        Set<String> collect = list.stream().map(RecordDeviceDayRunEntity::getUpdateBy).collect(Collectors.toSet());
        String[] strings = collect.toArray(new String[]{});
        List<SysUserEntity> userEntities = userService.selectByUsernames(strings);
        Map<String, String> stringMap = userEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        for (RecordDeviceDayRunEntity entity : list) {
            String updateBy = entity.getUpdateBy();
            if (stringMap.containsKey(updateBy)) {
                entity.setUpdateByName(stringMap.get(updateBy));
            }
        }

    }

    private Page<RecordDeviceDayRunEntity> getPage(Integer deviceId, String orderName, String start, String end, Integer current, Integer size) {
        LambdaQueryWrapper<RecordDeviceDayRunEntity> lambda = new LambdaQueryWrapper<>();
        lambda.select(RecordDeviceDayRunEntity::getRecordDate)
                .eq(RecordDeviceDayRunEntity::getDeviceId, deviceId);
        if (StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end)) {
            start = DateUtil.dateToDateTime(start, DateUtil.DATETIME_FORMAT);
            end = DateUtil.dateToDateTime(end, DateUtil.DATETIME_FORMAT);
            lambda.between(RecordDeviceDayRunEntity::getRecordDate, start, end);
        }
        if (StringUtils.isNotBlank(orderName)) {
            lambda.like(RecordDeviceDayRunEntity::getOrderName, orderName);
        }
        lambda.orderByDesc(RecordDeviceDayRunEntity::getRecordDate)
                .orderByDesc(RecordDeviceDayRunEntity::getId);
        lambda.groupBy(RecordDeviceDayRunEntity::getRecordDate);
        return this.page(new Page<>(current, size), lambda);
    }

}
