package com.yelink.dfs.entity.valuation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author idea
 */
@Data
@ToString
public class ValuationCalManualDTO {


    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "开始日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private Date startTime;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "结束日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private Date endTime;
}
