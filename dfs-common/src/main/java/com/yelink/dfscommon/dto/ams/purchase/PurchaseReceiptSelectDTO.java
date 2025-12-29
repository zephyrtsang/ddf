package com.yelink.dfscommon.dto.ams.purchase;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import com.yelink.dfscommon.dto.MaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * 采购收货查询dti
 * @Date 2022/8/17 17:45
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseReceiptSelectDTO extends CommSelectPageDTO {
    /**
     * ShowTypeEnum
     * 展示类型（按单据：order  按物料：material）
     */
    @Schema(description = "展示类型（按单据：order  按物料：material）")
    private String showType;

    /**
     *发货单号
     */
    @Schema(description = "发货单号（支持模糊查询）")
    private String receiptCode;
    @Schema(description = "发货单号（精确查询）")
    private String fullReceiptCode;

    /**
     *关联退料单
     */
    @Schema(description = "关联退料单")
    private String returnCodes;

    /**
     *采购单号
     */
    @Schema(description = "采购单号")
    private String purchaseCode;

    /**
     *收货开始时间
     */
    @Schema(description = "计划收料时间开始时间")
    private String receiptStartTime;

    /**
     *收货结束时间
     */
    @Schema(description = "计划收料时间结束时间")
    private String receiptEndTime;

    /**
     *收货单状态
     */
    @Schema(description = "收货单状态")
    private Integer state;

    /**
     *收货单状态，逗号拼接
     */
    @Schema(description = "收货单状态，逗号拼接")
    private String states;

    /**
     *收货单状态，逗号拼接
     */
    @Schema(description = "检验状态，逗号拼接")
    private String inspectStates;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型，逗号拼接")
    private String receiptTypes;
    /**
     * 业务类型
     */
    @Schema(description = "业务类型，逗号拼接")
    private String businessTypes;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    private String supplierName;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createByNickName;

    /**
     * 采购单号s
     */
    @Schema(description = "采购单号")
    private List<String> receiptCodes;

    @Schema(description = "物料字段")
    private MaterialEntitySelectDTO materialFields;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    protected List<MaterialSkuSelectDTO> materialSkus;

    /**
     * 是否仅查询简单的信息（不包含关联的数据）
     * @param
     * @return
     */
    @Schema(description = "是否仅查询简单的信息（不包含关联的数据）")
    private Boolean isShowSimpleInfo;

    /**
     *采购编辑详情查询
     */
    @Schema(description = "采购编辑详情查询")
    private Boolean purchaseTraceSearch;

    /**
     *关联采购收货单单号（精准查询）
     */
    @Schema(description = "关联采购收货单单号（精准查询）")
    private List<String> receiptCodeList;

    /**
     * 关联物料单据id
     */
    @Schema(description = "关联物料单据id")
    private List<Integer> relatedMaterialIds;

    /**
     * 单据标识
     */
    @Schema(description = "单据标识")
    private String documentIdentification;

    /**
     * 客户编码
     */
    private String customerCode;

    /**
     * 业务单元编码
     */
    private List<String> businessUnitCodes;

    private String businessUnitCode;


    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;



    /**
     * 采购收料单拓展字段1
     */
    @Schema(description = "采购收料单拓展字段1")
    private String purchaseReceiptExtendFieldOne;
    /**
     * 采购收料单拓展字段2
     */
    @Schema(description = "采购收料单拓展字段2")
    private String purchaseReceiptExtendFieldTwo;
    /**
     * 采购收料单拓展字段3
     */
    @Schema(description = "采购收料单拓展字段3")
    private String purchaseReceiptExtendFieldThree;
    /**
     * 采购收料单拓展字段4
     */
    @Schema(description = "采购收料单拓展字段4")
    private String purchaseReceiptExtendFieldFour;
    /**
     * 采购收料单拓展字段5
     */
    @Schema(description = "采购收料单拓展字段5")
    private String purchaseReceiptExtendFieldFive;

    /**
     * 采购收料单拓展字段6
     */
    @Schema(description = "采购收料单拓展字段6")
    private String purchaseReceiptExtendFieldSix;
    /**
     * 采购收料单拓展字段7
     */
    @Schema(description = "采购收料单拓展字段7")
    private String purchaseReceiptExtendFieldSeven;
    /**
     * 采购收料单拓展字段8
     */
    @Schema(description = "采购收料单拓展字段8")
    private String purchaseReceiptExtendFieldEight;
    /**
     * 采购收料单拓展字段9
     */
    @Schema(description = "采购收料单拓展字段9")
    private String purchaseReceiptExtendFieldNine;
    /**
     * 采购收料单拓展字段10
     */
    @Schema(description = "采购收料单拓展字段10")
    private String purchaseReceiptExtendFieldTen;


    /**
     * 采购收料单物料拓展字段1
     */
    @Schema(description = "采购收料单物料拓展字段1")
    private String receiptMaterialExtendFieldOne;
    /**
     * 采购收料单物料拓展字段2
     */
    @Schema(description = "采购收料单物料拓展字段2")
    private String receiptMaterialExtendFieldTwo;
    /**
     * 采购收料单物料拓展字段3
     */
    @Schema(description = "采购收料单物料拓展字段3")
    private String receiptMaterialExtendFieldThree;
    /**
     * 采购收料单物料拓展字段4
     */
    @Schema(description = "采购收料单物料拓展字段4")
    private String receiptMaterialExtendFieldFour;
    /**
     * 采购收料单物料拓展字段5
     */
    @Schema(description = "采购收料单物料拓展字段5")
    private String receiptMaterialExtendFieldFive;

    /**
     * 采购收料单物料拓展字段6
     */
    @Schema(description = "采购收料单物料拓展字段6")
    private String receiptMaterialExtendFieldSix;
    /**
     * 采购收料单物料拓展字段7
     */
    @Schema(description = "采购收料单物料拓展字段7")
    private String receiptMaterialExtendFieldSeven;
    /**
     * 采购收料单物料拓展字段8
     */
    @Schema(description = "采购收料单物料拓展字段8")
    private String receiptMaterialExtendFieldEight;
    /**
     * 采购收料单物料拓展字段9
     */
    @Schema(description = "采购收料单物料拓展字段9")
    private String receiptMaterialExtendFieldNine;
    /**
     * 采购收料单物料拓展字段10
     */
    @Schema(description = "采购收料单物料拓展字段10")
    private String receiptMaterialExtendFieldTen;


}
