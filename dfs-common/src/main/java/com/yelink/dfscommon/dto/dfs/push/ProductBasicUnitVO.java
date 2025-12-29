package com.yelink.dfscommon.dto.dfs.push;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 按工艺路线下推工单的工作中心对象
 *
 * @author sunwu
 * @Date 2024/9/10 9:22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductBasicUnitVO {

    /**
     * 生产基本单元id
     */
    @Schema(description = "生产基本单元id")
    private Integer productBasicUnitId;
    /**
     * 生产基本单元编码
     */
    @Schema(description = "生产基本单元编码")
    private String productBasicUnitCode;
    /**
     * 生产基本单元名称
     */
    @Schema(description = "生产基本单元名称")
    private String productBasicUnitName;

}
