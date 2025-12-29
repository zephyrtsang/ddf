package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 表单关系查询
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderRelationSelectDTO {

    @Schema(description = "上游单据编码")
    private String upstreamOrderCategory;

    /**
     * 下游单据编码
     */
    @Schema(description = "下游单据编码")
    private String downstreamOrderCategory;
}
