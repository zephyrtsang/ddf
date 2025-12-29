package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfs.entity.target.dto.UpdateTargetThresholdDTO;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-24 12:14
 */
public interface TargetThresholdService extends IService<TargetThresholdEntity> {

    /**
     * 设置指标阈值
     *
     * @param updateTargetThresholdDTO
     * @return
     */
    void saveOrUpdateEntity(UpdateTargetThresholdDTO updateTargetThresholdDTO);

    /**
     *获取产线某个指标的参考值
     *
     * @param lineIds
     * @param targetName
     * @return
     */
    double getLineReferenceValue(List<Integer> lineIds, String targetName);

    TargetThresholdEntity getModelThreshold(Integer modelId, String targetName, Integer instanceId);

}
