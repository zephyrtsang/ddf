package com.yelink.dfscommon.dto.ams.open.purchase;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-04-10 19:05
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierBomPageDTO {
    /**
     * 物料编号
     */
    @Schema(description = "物料编号（支持模糊查询）")
    private String code;
    /**
     * 合格类型
     */
    @Schema(description = "合格类型")
    private String type;
    /**
     *供应商名称
     */
    @Schema(description = "供应商名称（支持模糊查询）")
    private String supplierName;
    /**
     *采购单号
     */
    @Schema(description = "采购单号（支持模糊查询）")
    private String purchaseCode;
    /**
     *物料名称
     */
    @Schema(description = "物料名称（支持模糊查询）")
    private String name;
    /**
     *当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     *每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer size;
    /**
     *物料规格
     */
    @Schema(description = "物料规格（支持模糊查询）")
    private String standard;
}
