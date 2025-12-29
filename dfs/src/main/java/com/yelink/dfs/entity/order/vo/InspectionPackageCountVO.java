package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2024/3/28 19:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class InspectionPackageCountVO {
    private Double planQuantity;

    private Double finishCount;

    private Double unqualified;

    private Integer passCount;

    private Integer packageBoxCount;

    private Integer packageCount;

}
