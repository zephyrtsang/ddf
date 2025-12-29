package com.yelink.dfs.entity.valuation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 手动上报
 * @author idea
 */
@Data
@ToString
public class ValuationManualReportEditDTO {

    @NotNull
    @Schema(description = "工资计算id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;

    @Schema(description = "用户")
    private String username;

    @Schema(description = "工单号")
    private String workOrderNumber;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Schema(description = "日期")
    private Date recordDate;

    @Schema(description = "工作时长, 当配置为计时-可填")
    private BigDecimal duration;

    @Schema(description = "生产件数, 当配置为计件-可填")
    private BigDecimal count;

}
