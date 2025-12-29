package com.yelink.dfs.open.v2.code.dto;

import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.Map;

/**
 *
 * @author zhuangweiqin
 * @Date 2024-09-06 10:34
 */
@Data
@SuperBuilder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class GenerateAndInsertCodeV2DTO {

    /**
     * 条码类型
     * {@link ProductFlowCodeTypeEnum}
     */
    @Schema(description = """
            条码类型
            1--生产流水码
            2--生产成品码
            4--订单流水码
            6--包装成品码
            15--不良追溯码
            """
            , requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer type;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String relationNumber;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String materialCode;

    /**
     * 编码规则id
     */
    @Schema(description = "编码规则id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer numberRuleId;

    /**
     * 条码新增个数
     */
    @Schema(description = "条码新增个数，不填默认为1")
    private Integer num = 1;

    /**
     * 编码规则json
     */
    @Schema(description = "编码规则json，需要通过调用编码规则信息，将返回值组转成json转递到该参数中", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String ruleDetail;

    /**
     * 关联单据对象
     * 第一个string为关联单号类型
     * 第二个string为关联单号（可以是生产工单号、销售订单号、采购订单。。。多种单号）
     * 举例说明：
     * 生成订单流水码
     * relatedMap 需传 relatedMap: {"productOrder": "值为具体的生产订单号"}
     */
    @Schema(description = """
            归一方式对象，
            生产订单-订单流水码: "relatedMap": {"productOrder": "生产订单号"}}
            生产工单-生产流水码: "relatedMap": {"workOrder": "生产工单号","lineModel": "制造单元类型编号","line": "制造单元编号"}}
            生产工单-生产成品码: "relatedMap": {"workOrder": "生产工单号","lineModel": "制造单元类型编号","line": "制造单元编号"}}
            生产工单-包装成品码: "relatedMap": {"workOrder": "生产工单号","workOrderPackage": "生产工单号+包装层级"}}
            生产工单-不良追溯码: "relatedMap": {}
            """
    )
    private Map<String, String> relatedMap;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 人工输入的编码
     */
    @Schema(description = "人工输入的编码", hidden = true)
    private String artificialCode;

}
