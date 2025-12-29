package com.yelink.dfs.open.v1.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScannerFlowCodeDTO {

    @Schema(description = "单品码")
    @NotNull(message = "单品码不能为空")
    private String productFlowCode;

    @Schema(description = "工位code")
    String fcode;

    @Schema(description = "工位id")
    Integer fid;

    @Schema(description = "工艺工序id")
    Integer craftProcedureId;

    @Schema(description = "工艺工序id")
    Integer teamId;

    @Schema(description = "工艺工序id")
    Integer deviceId;

    @Schema(description = "工单编号")
    String workOrderNumber;

    @Schema(description = "用户名")
    String userName;

    @Schema(description = "0-创建 1-完成 2-失效 3-失败")
    Integer state;

    @Schema(description = "备注")
    String remark;
}

