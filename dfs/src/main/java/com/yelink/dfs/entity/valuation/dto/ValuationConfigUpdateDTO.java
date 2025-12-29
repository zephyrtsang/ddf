package com.yelink.dfs.entity.valuation.dto;

import com.yelink.dfs.constant.valuation.ValuationConfigStateEnum;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author idea
 */
@Data
@ToString
public class ValuationConfigUpdateDTO {

    @NotNull
    @Schema(description = "配置id", requiredMode = Schema.RequiredMode.REQUIRED)
    @OpLogField(name = "配置id", isKey = true)
    private Integer id;

    @NotNull
    @Schema(description = "状态： 1-生效, 0-失效", requiredMode = Schema.RequiredMode.REQUIRED)
    @OpLogField(name = "状态", enumClass = ValuationConfigStateEnum.class)
    private Integer state;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 单价: 元/件  或 元/h
     */
    @Schema(description = "单价: 元/件  或 元/h")
    @OpLogField(name = "单价")
    private BigDecimal unitPrice;


    /**
     * 方案名称
     */
    @Schema(description = "方案名称")
    @OpLogField(name = "方案名称")
    private String customizeName;

    @Schema(description = "扩展字段1")
    @OpLogField(name = "扩展字段1")
    private String extendFieldOne;

    @Schema(description = "扩展字段2")
    @OpLogField(name = "扩展字段2")
    private String extendFieldTwo;

    @Schema(description = "扩展字段3")
    @OpLogField(name = "扩展字段3")
    private String extendFieldThree;
}
