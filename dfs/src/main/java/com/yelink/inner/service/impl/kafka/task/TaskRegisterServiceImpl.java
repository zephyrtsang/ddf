package com.yelink.inner.service.impl.kafka.task;

import com.yelink.dfs.entity.task.dto.TaskDeleteDTO;
import com.yelink.dfs.entity.task.dto.TaskRelationDeleteDTO;
import com.yelink.dfs.entity.task.dto.TaskRelationUpsertDTO;
import com.yelink.dfs.entity.task.dto.TaskUpsertDTO;
import com.yelink.dfs.service.task.TaskRelationService;
import com.yelink.dfs.service.task.TaskService;
import com.yelink.dfscommon.constant.dfs.DfsEventTypeEnum;
import com.yelink.dfscommon.entity.DfsStandardMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.service.TaskDataByKafkaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;


/**
 * @Description: 任务注册
 * @Author: zengzhengfu
 * @Date: 2024/12/13
 */
@Slf4j
@Service
public class TaskRegisterServiceImpl implements TaskDataByKafkaService {

    @Autowired
    private TaskService taskService;
    @Autowired
    private TaskRelationService taskRelationService;

    @Override
    public void converterData(DfsStandardMessageEntity kafkaCommandEntity) {
        if (DfsEventTypeEnum.TASK_REGISTER.getTypeCode().equals(kafkaCommandEntity.getMessageType())) {
            TaskUpsertDTO entity = JacksonUtil.convertObject(kafkaCommandEntity.getChangeAfterContent(), TaskUpsertDTO.class);
            upsertTask(entity);
        } else if (DfsEventTypeEnum.TASK_DELETE.getTypeCode().equals(kafkaCommandEntity.getMessageType())) {
            TaskDeleteDTO entity = JacksonUtil.convertObject(kafkaCommandEntity.getChangeAfterContent(), TaskDeleteDTO.class);
            deleteTask(entity);
        } else if (DfsEventTypeEnum.TASK_RELATION_REGISTER.getTypeCode().equals(kafkaCommandEntity.getMessageType())) {
            TaskRelationUpsertDTO entity = JacksonUtil.convertObject(kafkaCommandEntity.getChangeAfterContent(), TaskRelationUpsertDTO.class);
            upsertTaskRelation(entity);
        } else if (DfsEventTypeEnum.TASK_RELATION_DELETE.getTypeCode().equals(kafkaCommandEntity.getMessageType())) {
            TaskRelationDeleteDTO entity = JacksonUtil.convertObject(kafkaCommandEntity.getChangeAfterContent(), TaskRelationDeleteDTO.class);
            deleteTaskRelation(entity);
        }
    }

    @Async
    public void upsertTask(TaskUpsertDTO entity) {
        try {
            taskService.upsert(entity);
        } catch (Exception e) {
            log.error("任务插入处理失败", e);
        }
    }
    @Async
    public void deleteTask(TaskDeleteDTO entity) {
        try {
            taskService.delete(entity);
        } catch (Exception e) {
            log.error("任务删除消息处理失败", e);
        }
    }
    @Async
    public void upsertTaskRelation(TaskRelationUpsertDTO entity) {
        try {
            taskRelationService.upsert(entity);
        } catch (Exception e) {
            log.error("任务关联插入处理失败", e);
        }
    }
    @Async
    public void deleteTaskRelation(TaskRelationDeleteDTO entity) {
        try {
            taskRelationService.delete(entity);
        } catch (Exception e) {
            log.error("任务关联删除消息处理失败", e);
        }
    }
}

