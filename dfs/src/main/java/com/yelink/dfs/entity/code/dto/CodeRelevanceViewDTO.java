package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.UUID;

/**
 * @author yangyang
 * @Description 条码关联关系
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeRelevanceViewDTO {

    /**
     * 条码
     */
    @Schema(description = "条码")
    private String code;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    private Integer skuId;

    /**
     * 关联条码子节点
     */
    @Schema(description = "关联条码子节点")
    private List<CodeRelevanceViewDTO> children;

    /**
     * 条码列表
     */
    @Schema(description = "条码列表")
    private List<ProductFlowCodeEntity> codeEntities;

    /**
     * 是否属于物料bom
     */
    @Schema(description = "是否属于物料bom")
    private Boolean isBomCode;

    /**
     * 物料相关信息
     */
    @Schema(description = "物料相关信息")
    private MaterialEntity materialFields;

    public String getUuid() {
        return UUID.randomUUID().toString();
    }

}
