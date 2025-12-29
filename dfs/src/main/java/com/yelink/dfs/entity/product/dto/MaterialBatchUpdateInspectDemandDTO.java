package com.yelink.dfs.entity.product.dto;

import com.yelink.dfscommon.entity.dfs.material.MaterialInspectMethodEntity;
import com.yelink.dfscommon.entity.dfs.material.MaterialInspectTriggerConditionEntity;
import com.yelink.dfscommon.entity.qms.QualityInspectionSchemeEntity;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Description: 物料批量更新检验要求DTO
 * @Author: zwq
 * @Date: 2024/4/09
 */
@Data
public class MaterialBatchUpdateInspectDemandDTO {

    /**
     * 批量更新人
     */
    private String username;

    /**
     * 检验类型名称
     */
    private String inspectTypeName;

    /**
     * 需要更新的物料id
     */
    private List<Integer> materialIds;

    /**
     * 检验方式控制配置
     */
    protected Map<String, List<MaterialInspectMethodEntity>> inspectMethodMap;

    /**
     * 检验触发条件配置
     */
    protected Map<String, List<MaterialInspectTriggerConditionEntity>> inspectTriggerConditionMap;

    /**
     * 检验方案
     */
    private QualityInspectionSchemeEntity qualityInspectionSchemeEntity;


}
