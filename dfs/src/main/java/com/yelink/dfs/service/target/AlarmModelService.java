package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.AlarmModelEntity;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-09-16 16:39
 */
public interface AlarmModelService extends IService<AlarmModelEntity> {
    /**
     * 通过设备模型以及告警定义找到绑定的信息
     * @param modelId
     * @param alarmDefinitionCode
     * @return
     */
    AlarmModelEntity getListByModelAndByAlarmDefinitionCode(Integer modelId, String alarmDefinitionCode);

    /**
     * 通过设备分类id获取告警定义
     * @param modelIds
     * @return
     */
    List<AlarmModelEntity> getListByModelIds(List<Integer> modelIds);

    /**
     * 通过设备分类id删除绑定告警定义
     * @param modelId
     */
    void removeByModelId(Integer modelId);
}
