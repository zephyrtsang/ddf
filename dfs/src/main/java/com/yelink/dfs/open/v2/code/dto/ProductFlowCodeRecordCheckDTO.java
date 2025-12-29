package com.yelink.dfs.open.v2.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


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
public class ProductFlowCodeRecordCheckDTO {
    @Schema(description = "条码号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "工艺工序id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer craftProcedureId;

    @Schema(description = "关联单号(如果需要投产检查则必填)")
    private String relationNumber;

    @Schema(description = "条码号列表（工艺路线有分叉情况下，可传多个条码校验）")
    private List<String> codes;

    @Schema(description = "状态")
    private  Integer state;
}

