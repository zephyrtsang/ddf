package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 单据物料行列表查询DTO,
 *
 * @author zwq
 * @Date 2024/7/8 11:32
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderMaterialListDTO {

    /**
     * 已选择的单据号
     */
    private List<String> orderNumbers;

    /**
     * 已选择的单据行物料id
     */
    private List<Integer> orderMaterialIds;

    /**
     * 源单据类型
     */
    private String sourceOrderType;

    /**
     * 下游单据类型
     */
    private String targetOrderType;

    /**
     * 下推规则id
     */
    private Integer itemId;

    /**
     * 是否支持物料行反选下推
     * 如果为true，则回显该物料或者该订单关联的所有物料信息
     * 如果为false，则不回显物料信息
     */
    private Boolean isSupportMaterialLineReversePushDown = false;

}
