package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.CommonType;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigValueDictEntity;

import java.util.List;

/**
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface OrderPushDownConfigValueDictService extends IService<OrderPushDownConfigValueDictEntity> {

    /**
     * 查询下推规则里具体类型下的字典信息
     *
     * @param typeCode
     * @return
     */
    List<OrderPushDownConfigValueDictEntity> getPushDownRuleDictByTypeCode(String typeCode, String fullPathCode);

    /**
     * 查询下推规则里的类型字典信息
     *
     * @param
     * @return
     */
    List<CommonType> getPushDownRuleType(String typeCode);

}

