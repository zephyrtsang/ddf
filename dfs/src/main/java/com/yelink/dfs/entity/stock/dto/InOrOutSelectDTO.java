package com.yelink.dfs.entity.stock.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @date 2022/4/8 17:28
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class InOrOutSelectDTO {
    /**
     * 库房编码
     */
    private String warehouseCode;
    /**
     * 关联单号
     */
    private String relateOrder;
    /**
     * 出入库单号
     */
    private String orderNumber;
    /**
     * 状态
     */
    private Integer state;
    /**
     * 出入库类型
     */
    private String typeCode;
    /**
     * 是否为入库类型（false-出库  true-入库）
     */
    private Boolean isInputType;


    /**
     * 计划出库时间 --开始
     */
    private String planStartTime;
    /**
     * 计划出库时间 --结束
     */
    private String planEndTime;
    /**
     * 库房名称
     */
    private String warehouseName;


    private Integer current;

    private Integer size;
}
