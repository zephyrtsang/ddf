package com.yelink.dfs.service.impl.work.calendar;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.work.calendar.WeekEnum;
import com.yelink.dfs.entity.work.calendar.WorkCalendarDownEntity;
import com.yelink.dfs.mapper.work.calendar.WorkCalendarDownMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.work.calendar.WorkCalendarDownService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-09-24 10:49
 */
@Service
@AllArgsConstructor
public class WorkCalendarDownServiceImpl extends ServiceImpl<WorkCalendarDownMapper, WorkCalendarDownEntity> implements WorkCalendarDownService {
    private MessagePushToKafkaService messagePushToKafkaService;

    @Override
    public Page<WorkCalendarDownEntity> getList(String modelType, Integer instanceId, Integer current, Integer size) {
        LambdaQueryWrapper<WorkCalendarDownEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkCalendarDownEntity::getModelType, modelType)
                .eq(WorkCalendarDownEntity::getInstanceId, instanceId);
        Page<WorkCalendarDownEntity> page = new Page<>();
        if (current == null || size == null) {
            List<WorkCalendarDownEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), wrapper);
        }
        return page;
    }

    @Override
    public Page<WorkCalendarDownEntity> getListByTypeAndCode(String modelType, String instanceCode, Integer current, Integer size) {
        LambdaQueryWrapper<WorkCalendarDownEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkCalendarDownEntity::getInstanceCode, instanceCode)
                .eq(WorkCalendarDownEntity::getModelType, modelType);
        Page<WorkCalendarDownEntity> page = new Page<>();
        if (current != null && size != null) {
            page = this.page(new Page<>(current, size), wrapper);
        } else {
            List<WorkCalendarDownEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());

        }
        return page;
    }

    @Override
    public WorkCalendarDownEntity getDetailById(Integer downId) {
        WorkCalendarDownEntity entity = this.getById(downId);
        Integer week = entity.getWeek();
        if (week != null) {
            entity.setWeekName(WeekEnum.getNameByCode(week));
        }
        return entity;
    }

    @Override
    public void addCalendarDown(WorkCalendarDownEntity entity) {
        if (StringUtils.isBlank(entity.getStart()) || StringUtils.isBlank(entity.getEnd())) {
            throw new ResponseException(RespCodeEnum.CALENDAR_TIME_IS_BLANK);
        }
        double duration = DateUtil.getDuration(entity.getStart(), entity.getEnd());
        entity.setDuration(duration);
        this.save(entity);
        //推送到doc模块
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.WORK_CALENDAR_DOWN_ADD_MESSAGE);

    }

    @Override
    public void updateCalendarDown(WorkCalendarDownEntity entity) {
        if (StringUtils.isBlank(entity.getStart()) || StringUtils.isBlank(entity.getEnd())) {
            throw new ResponseException(RespCodeEnum.CALENDAR_TIME_IS_BLANK);
        }
        double duration = DateUtil.getDuration(entity.getStart(), entity.getEnd());
        entity.setDuration(duration);
        LambdaUpdateWrapper<WorkCalendarDownEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(WorkCalendarDownEntity::getDownId, entity.getDownId())
                .set(WorkCalendarDownEntity::getName, entity.getName())
                .set(WorkCalendarDownEntity::getStart, entity.getStart())
                .set(WorkCalendarDownEntity::getEnd, entity.getEnd())
                .set(WorkCalendarDownEntity::getDuration, entity.getDuration())
                .set(WorkCalendarDownEntity::getValidityStart, entity.getValidityStart())
                .set(WorkCalendarDownEntity::getValidityEnd, entity.getValidityEnd())
                .set(WorkCalendarDownEntity::getWeek, entity.getWeek())
                .set(WorkCalendarDownEntity::getDescription, entity.getDescription())
                .set(WorkCalendarDownEntity::getUpdateBy, entity.getUpdateBy())
                .set(WorkCalendarDownEntity::getUpdateTime, entity.getUpdateTime());
        this.update(updateWrapper);
        //推送到doc模块
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.WORK_CALENDAR_DOWN_UPDATE_MESSAGE);

    }

    @Override
    public void remove(Integer downId) {
        WorkCalendarDownEntity entity = this.getById(downId);
        if (this.removeById(downId)) {
            //推送到doc模块
            messagePushToKafkaService.pushOldMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.WORK_CALENDAR_DOWN_DELETE_MESSAGE);
        }
    }
}
