package com.yelink.dfscommon.dto.ams.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 获取工单工序关联的用料清单
 *
 * @author zhuang
 * @Date 2023/2/16 12:30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CraftProcedureMaterialListDTO {

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * skuId
     */
    private Integer skuId;

    /**
     * 工艺工序id
     */
    private String craftProcedureId;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 下推配置项id
     * 字段可以为空，为空则走默认的以下逻辑：
     * 1、该工艺工序存在工序用料，如果不存在走2逻辑，存在则取工序用料
     * 2、获取工单物料的一级BOM
     * 字段不为空，则根据配置项判断获取工序用料还是BOM数据
     */
    private Integer itemId;


}
