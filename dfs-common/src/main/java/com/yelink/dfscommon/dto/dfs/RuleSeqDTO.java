package com.yelink.dfscommon.dto.dfs;

import com.yelink.dfscommon.constant.dfs.rule.NumberRuleTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;

/**
 * @description: 前端传递的编码规则实体类，后台根据传递的对象生成对应的编码
 * @author: zhuangwq
 * @create: 2022-09-22 16:34
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RuleSeqDTO {

    /**
     * 编码规则id
     */
    @Schema(description = "编码规则id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;

    /**
     * 关联单据对象
     * key为关联单号类型
     * value为关联单号（可以是生产工单号、销售订单号、采购订单。。。多种单号）
     * 举例说明：
     * 生成采购单品码
     * relatedMap 需传 relatedMap: {"purchase": "值为具体的采购订单号"}
     */
    @Schema(description = "(如果归一方式只是按天归一,该字段可以不传)\n" +
            "(关联单据对象)  key为关联单号类型 value为关联单号（可以是生产工单号、销售订单号、采购订单。。。多种单号）\n" +
            "举例说明：生成采购单品码  relatedMap 需传 relatedMap: {\"purchase\": \"值为具体的采购订单号\"} ")
    private Map<String, String> relatedMap;

    /**
     * 前端传递的编码（可以是生产工单号、销售订单号、制造单元类型编号、制造单元编号。。。多种单号），用于组成编码信息
     * key为编码规则类型
     * value为编码号
     * 举例说明：
     * 生成采购单品码
     * 需传 numberMap: {3: "值为具体的采购订单号"}
     */
    @Schema(description = "(如果不需要特殊的组成信息,该字段不可以不传) \n" +
            " 前端传递的编码（可以是生产工单号、销售订单号、制造单元类型编号、制造单元编号。。。多种单号），用于组成编码信息\n" +
            " key为编码规则类型 value为编码号\n" +
            " 举例说明：生成采购单品码需传 numberMap: {\"3\": \"值为具体的采购订单号\"}")
    private Map<String, String> numberMap;

    /**
     * 前端传递的模块类型编码
     * {@link NumberRuleTypeEnum}
     */
    @Schema(description = "模块类型, 用户可忽略此字段")
    private String ruleType;

    /**
     * 批量生成编码的个数
     */
    @Schema(description = "批量生成编码的个数")
    private Integer count;


}
