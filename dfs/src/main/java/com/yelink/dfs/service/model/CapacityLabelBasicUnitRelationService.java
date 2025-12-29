package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.CapacityLabelBasicUnitRelationEntity;

import java.util.List;

/**
 * 能力标签关联的生产基本单元Service接口
 */
public interface CapacityLabelBasicUnitRelationService extends IService<CapacityLabelBasicUnitRelationEntity> {

    /**
     * 根据标签编码查询关联的生产基本单元
     * @param labelCode 标签编码
     * @return 关联的生产基本单元列表
     */
    List<CapacityLabelBasicUnitRelationEntity> getByLabelCode(String labelCode);

    /**
     * 批量新增关联关系
     * @param entities 关联关系列表
     * @return 是否成功
     */
    boolean batchAdd(List<CapacityLabelBasicUnitRelationEntity> entities);

    /**
     * 根据标签编码删除关联关系
     * @param labelCode 标签编码
     * @return 是否成功
     */
    boolean deleteByLabelCode(String labelCode);

    /**
     * 根据生产基本单元信息查询关联关系
     * @param type 生产资源类型
     * @param id 生产基本单元id
     * @return 关联关系列表
     */
    List<CapacityLabelBasicUnitRelationEntity> getByBasicUnit(String type, Integer id);
}