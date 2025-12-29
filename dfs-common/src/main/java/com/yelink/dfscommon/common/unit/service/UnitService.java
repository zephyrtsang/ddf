package com.yelink.dfscommon.common.unit.service;

import com.yelink.dfscommon.common.unit.entity.UnitEntity;



/**
 * 单位 服务
 * @author idea
 */
public interface UnitService  {
    /**
     * 获取 单位
     * @param materialCode 物料编码
     * @return 转换后：单位
     */
    UnitEntity queryUnitByMaterialCode(String materialCode);

    /**
     * 获取 单位
     * @param unitCode 单位编码
     * @return 转换后：单位
     */
    UnitEntity queryUnitByUnitCode(String unitCode);
}
