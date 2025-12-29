package com.yelink.dfs.entity.valuation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 手动上报
 * @author idea
 */
@Data
@ToString
public class ValuationManualReportAddDTO {

    @NotNull
    @Schema(description = "工资配置id")
    private Integer valuationConfigId;

    @NotEmpty
    @Schema(description = "用户集合", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> usernames;

    @NotEmpty
    @Schema(description = "工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrderNumber;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Schema(description = "日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private Date recordDate;

    @Schema(description = "工作时长, 当配置为计时-必填")
    private BigDecimal duration;

    @Schema(description = "生产件数, 当配置为计件-必填")
    private BigDecimal count;

}
