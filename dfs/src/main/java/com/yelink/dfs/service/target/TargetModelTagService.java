package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetModelTagEntity;

import java.util.List;


/**
 * 指标标签
 * @author shiqidi
 */
public interface TargetModelTagService extends IService<TargetModelTagEntity> {
    /**
     * 删除 通过指标模型id
     * @param targetModelId 指标模型id
     */
    void removeByTargetModelId(Integer targetModelId);

    /**
     * 设置指标标签
     * @param targetModels 指标模型列表
     */
    void setTargetTags(List<TargetModelEntity> targetModels);
}
