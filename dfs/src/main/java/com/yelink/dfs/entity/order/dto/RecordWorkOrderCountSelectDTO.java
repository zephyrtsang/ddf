package com.yelink.dfs.entity.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/9/4
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RecordWorkOrderCountSelectDTO {
    @Schema(description = "工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty
    private String workOrderNumber;

    @Schema(description = "工位id")
    private Integer fid;

    @Schema(description = "记录日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Date recordDate;
}
