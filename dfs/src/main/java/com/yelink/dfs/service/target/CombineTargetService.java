package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.CombineTargetEntity;

import java.text.ParseException;
import java.util.List;

/**
 * @Description: 组合指标相关接口
 * @Author: zhuangwq
 * @Date: 2022/5/9
 */
public interface CombineTargetService extends IService<CombineTargetEntity> {

    /**
     * 获取组合指标列表
     *
     * @param modelId
     * @return
     */
    List<CombineTargetEntity> getList(Integer modelId);

    /**
     * 处理组合指标
     *
     * @param mainTargetId 主指标Id
     * @return
     */
    void dealCombineTarget(String mainTargetId) throws ParseException;

    /**
     * 绑定关联指标
     *
     * @param keyTimeValue        主指标采集时间
     * @param keyTargetValue      主指标采集值
     * @param combineTargetEntity 主指标对象
     * @return
     */
    void bindRelatedTarget(long keyTimeValue, String keyTargetValue, CombineTargetEntity combineTargetEntity, Integer deviceId) throws ParseException;

    /**
     * 组合指标编辑
     *
     * @param entity
     * @param username
     * @return
     */
    CombineTargetEntity edit(CombineTargetEntity entity, String username);
}
