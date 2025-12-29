package com.yelink.dfs.open.v1.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/14
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CraftMaterialDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String materialCode;

    /**
     * 工艺id
     */
    @Schema(description = "工艺id")
    private Integer craftId;

    /**
     * 颜色对象
     */
    @Schema(description = "颜色对象")
    private ColorDto colorDto;

    @Data
    @Builder
    public static class ColorDto {
        /**
         * 是否查询颜色
         *
         * @param
         * @return
         */
        @Schema(description = "是否查询颜色（true，则查出）")
        private Boolean isShowColorInfo;

        /**
         * 生产订单号
         * @param
         * @return
         */
        @Schema(description = "生产订单号")
        private String productOrderNumber;

        /**
         * 生产订单计划数量
         * @param
         * @return
         */
        @Schema(description = "生产订单计划数量")
        private Double productOrderPlanQuantity;
    }


}
