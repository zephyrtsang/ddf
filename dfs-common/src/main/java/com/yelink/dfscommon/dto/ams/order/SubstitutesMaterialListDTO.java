package com.yelink.dfscommon.dto.ams.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用料清单的替代物料dto
 *
 * @author zhuang
 * @Date 2023/2/16 12:30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubstitutesMaterialListDTO {

    /**
     * 替代物料id
     */
    private Integer id;

    /**
     * 替代物料编码
     */
    private String materialCode;

    /**
     * 替代计划数量
     */
    private Double planQuantity;

    /**
     * 分子
     */
    private Double numerator;

    /**
     * 分母
     */
    private Double denominator;

    /**
     * 库存数量
     */
    private Double stockQuantity;

    /**
     * 替代数量
     */
    private Double replaceQuantity;

}
