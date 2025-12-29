package com.yelink.dfs.entity.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description 物料关联的数据对象
 * @Date 2021/4/23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialRelateDataDTO {
    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;
    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String stateName;
    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String number;
    /**
     *类型
     */
    @Schema(description = "类型")
    private String type;
    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;
}
