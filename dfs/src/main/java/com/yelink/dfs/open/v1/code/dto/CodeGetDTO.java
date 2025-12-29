package com.yelink.dfs.open.v1.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 生产流水码打印
 * @Date 2021-04-07 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeGetDTO {
    @Schema(description = "条码编号")
    private String code;

    @Schema(description = "是否展示条码属性信息")
    private Boolean isShowTarget;

    @Schema(description = "是否展示条码属性添加记录")
    private Boolean isShowRecord;

    @Schema(description = "是否展示条码关联信息")
    private Boolean isShowRelevance;

    @Schema(description = "是否展示条码日志信息")
    private Boolean isShowLog;
}

