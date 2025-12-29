package com.yelink.dfs.open.v2.order.dto;

import com.yelink.dfs.constant.product.BomItemTypeEnum;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author AI Assistant
 * @description 生产工单用料清单物料DTO
 * @Date 2025-08-29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListMaterialDTO {

    /**
     * 用料清单关联物料id
     */
    @Schema(description = """
            用料清单物料id，用于区分更新和新增操作：
            - 有值：对现有子物料进行更新，保留未传入的字段值
            - 为空：作为新增子物料处理，生成新的物料行
            - 支持混合操作：同一个用料清单可以同时包含有ID和无ID的子物料
            - 重要：生产工单用料清单允许子物料编码重复，更新时必须通过ID精确匹配
            """)
    private Integer id;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @UnitColumn
    @NotBlank(message = "物料编码不能为空")
    private String materialCode;

    /**
     * ERP关联物料行id
     */
    @Schema(description = "ERP关联物料行id")
    private String externalMaterialId;

    /**
     * bom分子
     */
    @Schema(description = "bom分子")
    @UnitFormatColumn
    private BigDecimal bomNumerator;

    /**
     * bom分母
     */
    @Schema(description = "bom分母")
    @UnitFormatColumn
    private BigDecimal bomDenominator;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @UnitFormatColumn
    @NotNull(message = "计划数量不能为空")
    private BigDecimal planQuantity;

    /**
     * 子项类型
     */
    @Schema(description = "子项类型 1001-普通件 1002-替代件  1003-返还件  1004-联产品  1005-副产品(不填默认为普通件)")
    private Integer subType;

    /**
     * 特征参数名称（推荐使用）
     */
    @Schema(description = "特征参数名称，通过skuName找到对应的特征参数skuId进行赋值")
    private String skuName;

    /**
     * 特征参数skuId（兼容性保留，建议使用skuName）
     */
    @Schema(description = "特征参数skuId（兼容性保留，建议使用skuName）")
    private Integer skuId;

    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    private BigDecimal actualQuantity;

    /**
     * 参考数量
     */
    @Schema(description = "参考数量")
    private BigDecimal referenceQuantity;

    /**
     * 累计补料出库数
     */
    @Schema(description = "累计补料出库数")
    private BigDecimal totalMaterialIssued;

    /**
     * 退料数量
     */
    @Schema(description = "退料数量")
    private BigDecimal returnQuantity;

    /**
     * 已下推数量
     */
    @Schema(description = "已下推数量")
    private BigDecimal pushDownQuantity;

    /**
     * BOM子物料id
     */
    @Schema(description = "BOM子物料id")
    private Integer bomRawMaterialId;

    /**
     * 生产工单用料清单物料扩展字段1
     */
    @Schema(description = "生产工单用料清单物料扩展字段1")
    private String materialListMaterialExtendFieldOne;

    /**
     * 生产工单用料清单物料扩展字段2
     */
    @Schema(description = "生产工单用料清单物料扩展字段2")
    private String materialListMaterialExtendFieldTwo;

    /**
     * 生产工单用料清单物料扩展字段3
     */
    @Schema(description = "生产工单用料清单物料扩展字段3")
    private String materialListMaterialExtendFieldThree;

    /**
     * 生产工单用料清单物料扩展字段4
     */
    @Schema(description = "生产工单用料清单物料扩展字段4")
    private String materialListMaterialExtendFieldFour;

    /**
     * 生产工单用料清单物料扩展字段5
     */
    @Schema(description = "生产工单用料清单物料扩展字段5")
    private String materialListMaterialExtendFieldFive;

    /**
     * 生产工单用料清单物料扩展字段6
     */
    @Schema(description = "生产工单用料清单物料扩展字段6")
    private String materialListMaterialExtendFieldSix;

    /**
     * 生产工单用料清单物料扩展字段7
     */
    @Schema(description = "生产工单用料清单物料扩展字段7")
    private String materialListMaterialExtendFieldSeven;

    /**
     * 生产工单用料清单物料扩展字段8
     */
    @Schema(description = "生产工单用料清单物料扩展字段8")
    private String materialListMaterialExtendFieldEight;

    /**
     * 生产工单用料清单物料扩展字段9
     */
    @Schema(description = "生产工单用料清单物料扩展字段9")
    private String materialListMaterialExtendFieldNine;

    /**
     * 生产工单用料清单物料扩展字段10
     */
    @Schema(description = "生产工单用料清单物料扩展字段10")
    private String materialListMaterialExtendFieldTen;

}
