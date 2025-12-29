package com.yelink.dfscommon.entity.ams.dto;

import com.yelink.dfscommon.constant.ams.ShowTypeEnum;
import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 销售订单查询条件
 *
 * @author sunwu
 * @Date 2022/8/24 15:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderSelectDTO extends CommSelectPageDTO {

    /**
     * 展示类型: 订单(order)、订单物料(material)
     * {@link ShowTypeEnum}
     */
    @Schema(description = "展示类型: 订单--order、订单物料--material", requiredMode = Schema.RequiredMode.REQUIRED)
    private String showType;
    /**
     * 订单编号
     */
    @Schema(description = "订单编号")
    private String orderNumber;
    /**
     * 订单类型（customerOrder--客户订单 forecastOrder--预测订单）
     */
    @Schema(description = "订单类型（customerOrder--客户订单 forecastOrder--预测订单）")
    private String saleOrderType;
    /**
     * 订单来源
     */
    @Schema(description = "订单来源")
    private String saleOrderSource;
    /**
     * 订单id
     */
    @Schema(description = "订单id")
    private List<Integer> orderId;
    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;
    /**
     * 状态(可选多个状态，逗号分割)
     */
    @Schema(description = "状态(可选多个状态，逗号分割)")
    private String states;
    /**
     * 发货状态(可选多个状态，逗号分割)
     */
    @Schema(description = "发货状态(可选多个状态，逗号分割)")
    private String shipmentStatus;
    /**
     * 销售员编号
     */
    @Schema(description = "销售员编号")
    private String salesmanCode;
    /**
     * 销售人员名称
     */
    @Schema(description = "销售人员名称")
    private String salesmanName;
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
     * 客户合同号
     */
    @Schema(description = "客户合同号")
    private String customerContractNo;

    /**
     * 优先级
     */
    @Schema(description = "优先级")
    private Integer priority;
    /**
     * 优先级(可选多个状态，逗号分割)
     */
    @Schema(description = "优先级(可选多个状态，逗号分割)")
    private String priorities;
    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;
    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;
    /**
     * 审批状态(可选多个状态,逗号分割)
     */
    @Schema(description = "审批状态(可选多个状态,逗号分割)")
    private String approvalStatus;

    /**
     * 下单日期开始时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "下单日期开始时间 yyyy-MM-dd HH:mm:ss")
    private String orderStartTime;
    /**
     * 下单日期结束时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "下单日期结束时间 yyyy-MM-dd HH:mm:ss")
    private String orderEndTime;

    /**
     * 要货开始日期
     */
    @Schema(description = "要货开始日期 yyyy-MM-dd HH:mm:ss")
    private String planDeliveryStartTime;
    /**
     * 要货结束日期
     */
    @Schema(description = "要货结束日期 yyyy-MM-dd HH:mm:ss")
    private String planDeliveryEndTime;

    /**
     * 实际交货时间 yyyy-MM-dd HH:mm:ss
     * 发货日期
     */
    @Schema(description = "实际交货时间 yyyy-MM-dd HH:mm:ss 发货日期")
    private String actualDeliveryStartTime;
    /**
     * 实际交货时间 yyyy-MM-dd HH:mm:ss
     * 发货日期
     */
    @Schema(description = "实际交货时间 yyyy-MM-dd HH:mm:ss 发货日期")
    private String actualDeliveryEndTime;

    /**
     * 审批时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "审批时间 yyyy-MM-dd HH:mm:ss")
    private String approvalStartTime;
    /**
     * 审批时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "审批时间 yyyy-MM-dd HH:mm:ss")
    private String approvalEndTime;
    /**
     * 导入时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "导入时间 yyyy-MM-dd HH:mm:ss")
    private String importStartTime;
    /**
     * 导入时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "导入时间 yyyy-MM-dd HH:mm:ss")
    private String importEndTime;
    /**
     * ERP同步时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "ERP同步时间 yyyy-MM-dd HH:mm:ss")
    private String erpSynchronizationStartTime;
    /**
     * ERP同步时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "ERP同步时间 yyyy-MM-dd HH:mm:ss")
    private String erpSynchronizationEndTime;
    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createName;
    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateName;

    /**
     * 客户订单编号
     */
    @Schema(description = "客户订单编号")
    private String customerOrderNumber;
    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称")
    private String customerMaterialName;
    /**
     * 客户物料规格
     */
    @Schema(description = "客户物料规格")
    private String customerSpecification;
    /**
     * 订单物料是否变更
     */
    @Schema(description = "订单物料是否变更")
    private Boolean materialIsChange;
    /**
     * 订单物料变更时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "订单物料变更时间 yyyy-MM-dd HH:mm:ss")
    private String materialChangeStartTime;
    /**
     * 订单物料变更时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "订单物料变更时间 yyyy-MM-dd HH:mm:ss")
    private String materialChangeEndTime;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private CommMaterialEntitySelectDTO materialFields;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    protected List<MaterialSkuSelectDTO> materialSkus;

}
