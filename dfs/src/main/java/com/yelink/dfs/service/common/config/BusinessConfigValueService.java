package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.BusinessConfigValueEntity;

import java.util.List;

/**
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface BusinessConfigValueService extends IService<BusinessConfigValueEntity> {

    /**
     * 根据配置全路径编码查询配置值列表，只查询该节点的配置值
     *
     * @param fullPathCode
     * @return
     */
    List<BusinessConfigValueEntity> getValueList(String fullPathCode);

    /**
     * 查询所有配置值列表，包含该节点和该节点下的所有子节点的配置值
     *
     * @param fullPathCode
     * @return
     */
    List<BusinessConfigValueEntity> getAllValueList(String fullPathCode);

    /**
     * 查询单个配置值
     *
     * @param valueFullPathCode
     * @return
     */
    String getValue(String valueFullPathCode);

    /**
     * 查询单个配置值(缓存)
     *
     * @param valueFullPathCode
     * @return
     */
    String getValueByRedis(String valueFullPathCode);
}

