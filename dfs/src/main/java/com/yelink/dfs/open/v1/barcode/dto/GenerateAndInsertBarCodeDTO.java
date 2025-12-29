package com.yelink.dfs.open.v1.barcode.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.barcode.BarCodeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.Map;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class GenerateAndInsertBarCodeDTO {

    /**
     * 条码号/标签号
     */
    @Schema(description = "条码号/标签号，如果仅新增一条数据，即num字段参数为1，该字段必填，否则非必填")
    private String barCode;

    /**
     * 关联单据类型
     * {@link BarCodeTypeEnum}
     */
    @Schema(description = "关联单据类型\n" +
            "finished--生产批次号\n" +
            "purchase--采购批次号\n" +
            "productBarCode--订单批次号\n" +
            "subcontractingReceiptBatch--委外收货批次号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String moduleType;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String relateNumber;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String materialCode;

    /**
     * 批次默认数量
     */
    @Schema(description = "批次计划数量，不填默认为0")
    private Double count = 0.0;

    /**
     * 批量新增个数
     */
    @Schema(description = "批量新增个数，不填默认为1")
    private Integer num = 1;

    /**
     * 批号规则id
     */
    @Schema(description = "批号规则id, 如果num字段参数大于1时必填")
    private Integer numberRuleId;

    /**
     * 生成规则json
     */
    @Schema(description = "生成规则json, 如果num字段参数为1大于1时必填")
    private String ruleDetail;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 供应商批号
     */
    @Schema(description = "供应商批号，如果是采购收货批次，必填，其他类型的批次非必填")
    private String supplierCode;

    /**
     * 关联单据对象
     * 第一个string为关联单号类型
     * 第二个string为关联单号（可以是生产工单号、销售订单号、采购订单。。。多种单号）
     * 举例说明：
     * 生成采购单品码
     * relatedMap 需传 relatedMap: {"purchase": "值为具体的采购订单号"}
     */
    @Schema(description = """
            归一方式对象
            生产订单-订单批次号: "relatedMap": {"productOrder": "生产订单号"}}
            生产工单-生产批次号: "relatedMap": {"workOrder": "生产工单号","lineModel": "制造单元类型编号","line": "制造单元编号","workOrderNumberLineCode": "生产工单号+制造单元编号"}}
            采购订单-采购批次号: "relatedMap": {"purchase": "采购订单号","supplier": "供应商编码"}}
            采购收料-采购批次号: "relatedMap": {"supplier": "供应商编码","purchase": "采购订单号","purchaseReceipt": "采购收货号"}}
            """
    )
    private Map<String, String> relatedMap;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 总数量:一次提交新增多个批次时总批次数量
     */
    @Schema(description = "总数量:一次提交新增多个批次时总批次数量")
    private Double batchCount;

    /**
     * 批次扩展字段1
     */
    @Schema(description = "批次扩展字段1")
    private String barCodeExtendFieldOne;

    /**
     * 生产数量
     */
    @Schema(description = "生产数量")
    private Double finishCount;


    /**
     * 生产时间
     */
    @Schema(description = "生产时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date productionTime;

}
