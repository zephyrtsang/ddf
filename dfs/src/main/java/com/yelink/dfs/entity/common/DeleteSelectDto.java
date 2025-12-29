package com.yelink.dfs.entity.common;

import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zhuang
 * @description 删除单据的查询条件
 * @Date 2021/4/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeleteSelectDto {

    /**
     * 单据号
     */
    @Schema(description = "单据号")
    private String orderNumber;
    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    private String orderType;
    @Schema(description = "单据类型列表")
    private List<String> orderTypes;
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 当前页条数
     */
    @Schema(description = "当前页条数")
    private Integer size;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntitySelectDTO materialFields;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    private List<MaterialSkuSelectDTO> materialSkus;
}
