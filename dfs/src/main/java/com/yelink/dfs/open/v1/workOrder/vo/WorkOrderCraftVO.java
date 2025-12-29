package com.yelink.dfs.open.v1.workOrder.vo;

import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderCraftVO {

    /**
     * 单据id
     */
    private Integer orderId;
    /**
     * 单据号
     */
    private String orderNumber;

    /**
     * 是否为工艺模板
     */
    private Boolean isTemplate;

    /**
     * 工艺id
     */
    private Integer craftId;

    /**
     * 工艺编码
     */
    private String craftCode;

    /**
     * 工艺名称
     */
    private String craftName;

    /**
     * 工艺版本
     */
    private String version;

    /**
     * 物料字段
     */
    private MaterialFieldVO materialFields;

}
