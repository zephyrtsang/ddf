package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigOrderTypeEntity;

import java.util.List;

/**
 * 下推配置与单据类型关联表Service
 *
 * @author idea
 */
public interface OrderPushDownConfigOrderTypeService extends IService<OrderPushDownConfigOrderTypeEntity> {

    /**
     * 根据配置全路径编码获取关联的单据类型列表
     *
     * @param configFullPathCode 配置全路径编码
     * @return 关联的单据类型列表
     */
    List<OrderPushDownConfigOrderTypeEntity> getByConfigFullPathCode(String configFullPathCode);

    /**
     * 根据配置全路径编码列表获取关联的单据类型列表
     *
     * @param configFullPathCodes 配置全路径编码列表
     * @return 关联的单据类型列表
     */
    List<OrderPushDownConfigOrderTypeEntity> getByConfigFullPathCodes(List<String> configFullPathCodes);

    /**
     * 同步单据类型数据到关联表
     *
     * @param configFullPathCode 配置全路径编码
     * @param businessTypeCode 业务类型编码
     * @param orderTypeCode 单据类型编码
     */
    void syncOrderType(String configFullPathCode, String businessTypeCode, String orderTypeCode);

    /**
     * 删除指定业务类型和单据类型的关联数据
     *
     * @param businessTypeCode 业务类型编码
     * @param orderTypeCode 单据类型编码
     */
    void deleteByOrderType(String businessTypeCode, String orderTypeCode);
}

