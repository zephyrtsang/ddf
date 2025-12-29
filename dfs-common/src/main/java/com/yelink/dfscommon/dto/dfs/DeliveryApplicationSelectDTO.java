package com.yelink.dfscommon.dto.dfs;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.common.sort.SortField;
import com.yelink.dfscommon.dto.MaterialEntitySelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zhuang
 * 发货申请查询dto
 * @Date 2022/8/17 17:45
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryApplicationSelectDTO extends BaseSortPageDTO {
    /**
     * 展示类型（按单据：order  按物料：material）
     */
    @Schema(description = "展示类型（按单据查询：order  按物料查询：material）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String showType;
    /**
     * 创建时间
     */
    @SortField(column = "create_time")
    @Schema(description = "创建时间，可对该字段排序（create_time）")
    private Date createTime;

    /**
     * 更新时间
     */
    @SortField(column = "update_time")
    @Schema(description = "更新时间，可对该字段排序（update_time）")
    private Date updateTime;

    /**
     * 出货申请号
     */
    @Schema(description = "出货申请号")
    private String applicationNum;
    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    private String saleOrderNumber;
    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    private List<String> saleOrderNumbers;

    @Schema(description = "单据类型")
    private String orderType;

    @Schema(description = "业务类型")
    private String businessType;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    private String customerCode;
    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    private String customerName;

    /**
     * 计划出货时间
     */
    @Schema(description = "计划出货开始时间")
    private String startTime;
    /**
     * 计划出货时间
     */
    @Schema(description = "计划出货结束时间")
    private String endTime;

    /**
     * 要货日期
     */
    @Schema(description = "要货日期开始时间")
    private String requireGoodsStartDate;
    /**
     * 要货日期
     */
    @Schema(description = "要货日期结束时间")
    private String requireGoodsStartEndDate;

    @Schema(description = "客户物料编码")
    private String customerMaterialCode;

    @Schema(description = "客户物料名称")
    private String customerMaterialName;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;
    /**
     * 状态(多个)
     */
    @Schema(description = "状态(多个，按逗号分隔)")
    private String states;
    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;
    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntitySelectDTO materialFields;

    @Schema(description = "物料特征参数")
    private List<MaterialSkuSelectDTO> materialSkus;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    private String materialCode;
    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 业务主体编码
     */
    @Schema(description = "业务主体编码")
    private String businessUnitCode;

    /**
     * 业务主体编码:
     */
    @Schema(description = "业务主体编码")
    private List<String> businessUnitCodeList;
    /**
     * 业务主体名称
     */
    @Schema(description = "业务主体名称")
    private String businessUnitName;
    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String materialStandard;

    /**
     * 单据内出货数量大于(已出库数-已退货数), 传true
     */
    @Schema(hidden = true)
    private Boolean enableSaleOut;

    /**
     * 导出模板的id
     */
    @Schema(hidden = true)
    private Integer templateId;
    /**
     * 导出模板要填充数据的sheetName
     */
    @Schema(hidden = true)
    private String templateSheetName;

    /**
     * 关联物料单据id
     */
    @Schema(description = "关联物料单据id")
    private List<Integer> relatedMaterialIds;

    /**
     * 销售出货单单扩展字段1
     */
    @Schema(description = "销售出货单单扩展字段1")
    private String deliveryApplicationExtendFieldOne;
    /**
     * 销售出货单单扩展字段2
     */
    @Schema(description = "销售出货单单扩展字段2")
    private String deliveryApplicationExtendFieldTwo;
    /**
     * 销售出货单单扩展字段3
     */
    @Schema(description = "销售出货单单扩展字段3")
    private String deliveryApplicationExtendFieldThree;
    /**
     * 销售出货单单扩展字段4
     */
    @Schema(description = "销售出货单单扩展字段4")
    private String deliveryApplicationExtendFieldFour;
    /**
     * 销售出货单单扩展字段5
     */
    @Schema(description = "销售出货单单扩展字段5")
    private String deliveryApplicationExtendFieldFive;
    /**
     * 销售出货单单扩展字段6
     */
    @Schema(description = "销售出货单单扩展字段6")
    private String deliveryApplicationExtendFieldSix;
    /**
     * 销售出货单单扩展字段7
     */
    @Schema(description = "销售出货单单扩展字段7")
    private String deliveryApplicationExtendFieldSeven;
    /**
     * 销售出货单单扩展字段8
     */
    @Schema(description = "销售出货单单扩展字段8")
    private String deliveryApplicationExtendFieldEight;
    /**
     * 销售出货单单扩展字段9
     */
    @Schema(description = "销售出货单单扩展字段9")
    private String deliveryApplicationExtendFieldNine;
    /**
     * 销售出货单单扩展字段10
     */
    @Schema(description = "销售出货单单扩展字段10")
    private String deliveryApplicationExtendFieldTen;

    /**
     * 销售出货单物料扩展字段1
     */
    @Schema(description = "销售出货单物料扩展字段1")
    private String deliveryApplicationMaterialExtendFieldOne;
    /**
     * 销售出货单物料扩展字段2
     */
    @Schema(description = "销售出货单物料扩展字段2")
    private String deliveryApplicationMaterialExtendFieldTwo;
    /**
     * 销售出货单物料扩展字段3
     */
    @Schema(description = "销售出货单物料扩展字段3")
    private String deliveryApplicationMaterialExtendFieldThree;
    /**
     * 销售出货单物料扩展字段4
     */
    @Schema(description = "销售出货单物料扩展字段4")
    private String deliveryApplicationMaterialExtendFieldFour;
    /**
     * 销售出货单物料扩展字段5
     */
    @Schema(description = "销售出货单物料扩展字段5")
    private String deliveryApplicationMaterialExtendFieldFive;
    /**
     * 销售出货单物料扩展字段6
     */
    @Schema(description = "销售出货单物料扩展字段6")
    private String deliveryApplicationMaterialExtendFieldSix;
    /**
     * 销售出货单物料扩展字段7
     */
    @Schema(description = "销售出货单物料扩展字段7")
    private String deliveryApplicationMaterialExtendFieldSeven;
    /**
     * 销售出货单物料扩展字段8
     */
    @Schema(description = "销售出货单物料扩展字段8")
    private String deliveryApplicationMaterialExtendFieldEight;
    /**
     * 销售出货单物料扩展字段9
     */
    @Schema(description = "销售出货单物料扩展字段9")
    private String deliveryApplicationMaterialExtendFieldNine;
    /**
     * 销售出货单物料扩展字段10
     */
    @Schema(description = "销售出货单物料扩展字段10")
    private String deliveryApplicationMaterialExtendFieldTen;

}
