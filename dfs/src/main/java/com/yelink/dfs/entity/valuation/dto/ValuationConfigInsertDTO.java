package com.yelink.dfs.entity.valuation.dto;

import com.yelink.dfs.constant.valuation.ValuationCalMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author idea
 */
@Data
@ToString
public class ValuationConfigInsertDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    private Integer craftProcedureId;

    /**
     * @see ValuationConfigTypeEnum
     * 计价类型
     */
    @NotEmpty
    @Schema(description = "计价类型：material-物料, procedure-工序", requiredMode = Schema.RequiredMode.REQUIRED)
    private String valuationType;

    /**
     * @see ValuationConfigMethodEnum
     * 计价方式
     */
    @Schema(description = "计价方式：duration-计时, count-计件")
    private String valuationMethod;

    /**
     * 计算方式
     */
    @Schema(description = "计算方式： AUTO-自动计算, MANUAL-接口导入")
    private ValuationCalMethodEnum calMethod;

    /**
     * 单价: 元/件  或 元/h
     */
    @NotNull
    @Schema(description = "单价: 元/件  或 元/h", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal unitPrice;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "方案名称")
    private String customizeName;

    @Schema(description = "扩展字段1")
    private String extendFieldOne;

    @Schema(description = "扩展字段2")
    private String extendFieldTwo;

    @Schema(description = "扩展字段3")
    private String extendFieldThree;
}
