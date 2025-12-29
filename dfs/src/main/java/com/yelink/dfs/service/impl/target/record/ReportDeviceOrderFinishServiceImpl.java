package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.record.RecordDeviceDayUnionEntity;
import com.yelink.dfs.entity.target.record.ReportDeviceOrderFinishEntity;
import com.yelink.dfs.mapper.target.record.ReportDeviceOrderFinishMapper;
import com.yelink.dfs.service.target.record.RecordDeviceDayUnionService;
import com.yelink.dfs.service.target.record.ReportDeviceOrderFinishService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 11:47
 */
@Service
@AllArgsConstructor
public class ReportDeviceOrderFinishServiceImpl extends ServiceImpl<ReportDeviceOrderFinishMapper, ReportDeviceOrderFinishEntity> implements ReportDeviceOrderFinishService {

    private RecordDeviceDayUnionService deviceDayUnionService;

    @Override
    public Page<ReportDeviceOrderFinishEntity> getList(Integer deviceId, String start, String end, Integer current, Integer size) {

        LambdaQueryWrapper<ReportDeviceOrderFinishEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(ReportDeviceOrderFinishEntity::getDeviceId, deviceId);
        if (StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end)) {
            lambda.between(ReportDeviceOrderFinishEntity::getRecordDate, start, end);
        }
        lambda.orderByDesc(ReportDeviceOrderFinishEntity::getCreateTime)
                .orderByDesc(ReportDeviceOrderFinishEntity::getId);
        Page<ReportDeviceOrderFinishEntity> page = new Page<>();
        if (current == null || size == null) {
            List<ReportDeviceOrderFinishEntity> list = this.list(lambda);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), lambda);
        }
        return page;
    }

    @Override
    public void addFinishRecord(ReportDeviceOrderFinishEntity entity) {
        String orderNumber = entity.getOrderNumber();
        Integer deviceId = entity.getDeviceId();
        Date recordDate = entity.getRecordDate();
        LambdaQueryWrapper<ReportDeviceOrderFinishEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(ReportDeviceOrderFinishEntity::getDeviceId, deviceId)
                .eq(ReportDeviceOrderFinishEntity::getOrderNumber, orderNumber)
                .eq(ReportDeviceOrderFinishEntity::getRecordDate, recordDate);
        List<ReportDeviceOrderFinishEntity> list = this.list(lambda);
        if (!CollectionUtils.isEmpty(list)) {
            throw new ResponseException("当天记录已存在，请勿再次新增");
        }
        double duration = DateUtil.getDuration(recordDate, entity.getStartTime(), entity.getEndTime());
        entity.setDuration(duration);
        this.save(entity);
        //计算设备的当天工单各项值
        deviceDayUnionService.calculateRate(
                RecordDeviceDayUnionEntity.builder()
                        .deviceId(deviceId)
                        .orderNumber(orderNumber)
                        .recordDate(DateUtil.getDayBegin(recordDate))
                        .build());
    }

    @Override
    public void updateFinishRecord(ReportDeviceOrderFinishEntity entity) {
        String orderNumber = entity.getOrderNumber();
        Integer deviceId = entity.getDeviceId();
        Date recordDate = entity.getRecordDate();
        double duration = DateUtil.getDuration(recordDate, entity.getStartTime(), entity.getEndTime());
        entity.setDuration(duration);
        UpdateWrapper<ReportDeviceOrderFinishEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(ReportDeviceOrderFinishEntity::getId, entity.getId())
                .set(ReportDeviceOrderFinishEntity::getStartTime, entity.getStartTime())
                .set(ReportDeviceOrderFinishEntity::getEndTime, entity.getEndTime())
                .set(ReportDeviceOrderFinishEntity::getDuration, entity.getDuration());
        this.update(updateWrapper);
        //计算设备的当天工单各项值
        deviceDayUnionService.calculateRate(
                RecordDeviceDayUnionEntity.builder()
                        .deviceId(deviceId)
                        .orderNumber(orderNumber)
                        .recordDate(DateUtil.getDayBegin(recordDate))
                        .build());
    }
}
