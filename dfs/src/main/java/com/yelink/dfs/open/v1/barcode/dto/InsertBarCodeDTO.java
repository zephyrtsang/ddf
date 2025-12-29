package com.yelink.dfs.open.v1.barcode.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.barcode.BarCodeTypeEnum;
import com.yelink.oplog.annotation.OpLogField;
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
public class InsertBarCodeDTO {

    @Schema(description = "批次号", requiredMode = Schema.RequiredMode.REQUIRED)
    @OpLogField(name = "批次号", isKey = true)
    private String barCode;

    /**
     * 新增批次时所属的模块
     * {@link BarCodeTypeEnum}
     */
    @Schema(description = """
            新增批次时所属的模块
            finished--生产批次
            purchase--采购收货批次
            productBarCode--订单批次
            subcontractingReceiptBatch--委外收货批次\
            inspectBarCode--检验单批次\
            otherInStockBatch--其他入库批次\
            packageBarCode--包装批次\
            saleReturnBarCode--销售退货批次
            """, requiredMode = Schema.RequiredMode.REQUIRED)
    @OpLogField(name = "所属模块", enumClass = BarCodeTypeEnum.class)
    private String moduleType;

    @Schema(description = "关联单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @OpLogField(name = "关联单号")
    private String relateNumber;

    @Schema(description = "物料编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @OpLogField(name = "物料编号")
    private String materialCode;

    @Schema(description = "关联物料行Id")
    private Integer relateMaterialId;

    @Schema(description = "批次默认数量（不填默认为0）")
    @OpLogField(name = "批次默认数量")
    private Double count = 0.0;

    @Schema(description = "生产数量（不填默认为0）")
    @OpLogField(name = "生产数量")
    private Double finishCount = 0.0;

    @Schema(description = "备注")
    @OpLogField(name = "备注")
    private String remarks;

    @Schema(description = "供应商批号，如果是采购收货批次，必填，其他类型的批次非必填")
    private String supplierCode;

    @Schema(description = "特征参数skuId")
    private Integer skuId;

    @Schema(description = "批次扩展字段1")
    private String barCodeExtendFieldOne;

    @Schema(description = "生产时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date productionTime;

    @Schema(description = "批次扩展属性")
    private Map<String, String> extendMap;
}
