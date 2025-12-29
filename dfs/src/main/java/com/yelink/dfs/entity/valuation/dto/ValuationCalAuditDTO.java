package com.yelink.dfs.entity.valuation.dto;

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
public class ValuationCalAuditDTO {

    @NotNull
    @Schema(description = "工资计算id", requiredMode = Schema.RequiredMode.REQUIRED)
    @OpLogField(name = "工资计算id", isKey = true)
    private Integer id;

    /**
     * 审核的数量
     */
    @Schema(description = "审核数量")
    @OpLogField(name = "审核数量")
    private BigDecimal auditCount;

    /**
     * 审核的时长: h
     */
    @Schema(description = "审核时长")
    @OpLogField(name = "审核时长")
    private BigDecimal auditDurationH;
}
