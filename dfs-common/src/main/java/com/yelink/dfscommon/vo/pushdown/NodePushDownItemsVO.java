package com.yelink.dfscommon.vo.pushdown;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 节点下推配置项VO
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NodePushDownItemsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 上游节点编码（原单据类型）
     */
    @Schema(description = "上游节点编码（原单据类型）")
    private String upstreamOrderCategory;

    /**
     * 上游节点名称（原单据类型名称）
     */
    @Schema(description = "上游节点名称（原单据类型名称）")
    private String upstreamOrderName;

    /**
     * 下游节点编码（orderCategory）
     */
    @Schema(description = "下游节点编码")
    private String downstreamOrderCategory;

    /**
     * 下游节点名称
     */
    @Schema(description = "下游节点名称")
    private String downstreamOrderName;

    /**
     * 下推配置全路径编码
     */
    @Schema(description = "下推配置全路径编码")
    private String fullPathCode;

    /**
     * 下推规则列表
     */
    @Schema(description = "下推规则列表")
    private List<AbstractOrderPushDownItemVO> ruleItems;

    /**
     * 反写规则列表
     */
    @Schema(description = "反写规则列表")
    private List<AbstractOrderPushDownItemVO> writeBackItems;

    /**
     * 校验规则列表
     */
    @Schema(description = "校验规则列表")
    private List<AbstractOrderPushDownItemVO> verifyItems;
}

