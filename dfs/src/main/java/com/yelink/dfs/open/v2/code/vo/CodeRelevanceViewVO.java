package com.yelink.dfs.open.v2.code.vo;

import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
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
public class CodeRelevanceViewVO {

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
    private List<CodeRelevanceViewVO> children;

    /**
     * 条码列表
     */
    @Schema(description = "条码列表")
    private List<ProductFlowCodeVO> codeEntities;

    /**
     * 是否属于物料bom
     */
    @Schema(description = "是否属于物料bom")
    private Boolean isBomCode;

    /**
     * 物料相关信息
     */
    @Schema(description = "物料相关信息")
    private MaterialFieldVO materialFields;

    public String getUuid() {
        return UUID.randomUUID().toString();
    }

}
