package com.yelink.dfs.entity.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 打印流水码的打印条件
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeRequestDTO {

    /**
     * 单品码
     */
    @Schema(description = "单品码",requiredMode = Schema.RequiredMode.REQUIRED)
    private String productFlowCode;
}
