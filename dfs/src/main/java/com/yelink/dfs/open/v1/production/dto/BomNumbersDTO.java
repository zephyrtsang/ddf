package com.yelink.dfs.open.v1.production.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-06 19:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomNumbersDTO {

    /**
     * 生产工单号
     */
    @Schema(description = "bom编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> bomNums;

}
