package com.yelink.dfscommon.dto.dfs;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.barcode.LabelInfoConfigEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeInfoSelectDTO {

    /**
     * 规则类型
     */
    private String ruleType;

    /**
     * 占位符
     */
    private String placeholder;

    /**
     * 关联类型
     */
    private String relateType;

    /**
     * 关联单号（批次 or 流水码的关联单据号）
     */
    private String relateNumber;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 生产批次号
     */
    private String productBatch;

    /**
     * 采购收货批次号
     */
    private String purchaseReceiptBatch;

    /**
     * 生产流水码
     */
    private String productFlowCode;

    /**
     * 采购单品码
     */
    private String purchaseSingleProductCode;

    /**
     * 生产成品码
     */
    private String finishedProductCode;

    /**
     * 订单流水码
     */
    private String orderProductCode;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 截取位数
     * sliceDigits 按 - 字符截取位数，例如 批次号：123456 ， sliceDigits：2-4，截取后字符串为：234
     */
    private String sliceDigits;

    /**
     * 用户名
     */
    private String username;

    /**
     * bomId
     */
    private Integer bomId;

    /**
     * 设备编码
     */
    private String deviceCode;

    /**
     * 生产报工id
     */
    private Integer workOrderReportId;

    /**
     * 批次号
     */
    private String batch;


    /**
     * 物料名称
     */
    private String materialName;
    /**
     * 客户物料编码
     */
    private String customerMaterialCode;
    /**
     * 数量
     */
    private String number;
    /**
     * 重量
     */
    private String weight;
    private String productBatchCode;

    /**
     * 生产时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date productTime;

    /**
     * 操作员
     */
    private String operatorName;

    /**
     * 检验员
     */
    private String checkName;

    /**
     * 箱号
     */
    private String boxNumber;

    /**
     * 箱号
     */
    private String baggingBatch;

    /**
     * 客户编码
     */
    private String customerCode;

    /**
     * 客户名称
     */
    private String customerNames;
    /**
     * 客户物料规格
     */
    private String customerMaterialStandard;
    /**
     * 客户物料名称
     */
    private String customerMaterialNme;


    /**
     * 包装码
     */
    private String packageCode;

    /**
     * 包装工单编号
     */
    private String packageOrderNumber;

    /**
     * 包装工单名称
     */
    private String packageOrderName;

    /**
     * 关联检验单号：采购收料单批次物料存在批次回写在批次上，非批次物料写在物料上
     */
    @Schema(description = "关联检验单号")
    private String relateInspectOrder;

    /**
     * 打印信息
     */
    private PrintInfoDTO printInfoDto;

    /**
     * 字段标签信息
     */
    private LabelInfoConfigEntity labelInfoConfigEntity;
}
