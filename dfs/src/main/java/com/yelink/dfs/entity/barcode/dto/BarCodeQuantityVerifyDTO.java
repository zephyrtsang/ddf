package com.yelink.dfs.entity.barcode.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 批次数量校验dto
 * @author sunwu
 * @Date 2022/11/4 14:59
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BarCodeQuantityVerifyDTO {

    /**
     * 关联单据类型
     */
    private String relateType;

    /**
     * 关联单据编号
     */
    private String relateNumber;

    /**
     * 单据计划数量
     * (因有些单据生效时能够修改计划数量，此时不点击保存，后台是无法通过单据号获取修改后的计划数量的，所以需要前端传递)
     */
    private Double planQuantity;

    /**
     * 本次单据新增的物料数量
     */
    private Double addQuantity;


}
