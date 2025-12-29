package com.yelink.dfscommon.entity.ams.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 销售订单实体
 * @author zhuangweiqin
 * @Date 2022-08-22 15:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderVO{

    /**
     * 销售订单id
     */
    @Schema(description = "销售订单id")
    @TableId(value = "sale_order_id", type = IdType.AUTO)
    private Integer saleOrderId;

    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号")
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    /**
     * 销售订单状态  1-创建，2-发放，3- 完成 4-关闭 5-取消
     */
    @Schema(description = "销售订单状态  1-创建，2-发放，3- 完成 4-关闭 5-取消")
    @TableField(value = "state")
    private Integer state;

    /**
     * 状态变更时间
     */
    @Schema(description = "状态变更时间")
    @TableField(value = "state_change_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date stateChangeTime;

    /**
     * 订单类型（customerOrder--客户订单 forecastOrder--预测订单）
     */
    @Schema(description = "订单类型（customerOrder--客户订单 forecastOrder--预测订单）")
    @TableField(value = "sale_order_type")
    private String saleOrderType;

    /**
     * 订单来源（国内、国外）
     */
    @Schema(description = "订单来源（国内、国外）")
    @TableField(value = "sale_order_source")
    private String saleOrderSource;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;
    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    @TableField(value = "customer_name")
    @LogTag(name = "客户名称", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String customerName;
    /**
     * 客户联系方式
     */
    @Schema(description = "客户联系方式")
    @TableField(value = "customer_mobile")
    private String customerMobile;
    /**
     * 客户地址
     */
    @Schema(description = "客户地址")
    @TableField(value = "customer_addr")
    private String customerAddr;
    /**
     * 客户合同号
     */
    @Schema(description = "客户合同号")
    @TableField(value = "customer_contract_no")
    private String customerContractNo;

    /**
     * 销售员编号
     */
    @Schema(description = "销售员编号")
    @TableField(value = "salesman_code")
    private String salesmanCode;

    /**
     * 销售人名称
     */
    @Schema(description = "销售人名称")
    @TableField(value = "salesman_name")
    @LogTag(name = "销售人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String salesmanName;

    /**
     * 销售人手机号
     */
    @Schema(description = "销售人手机号")
    @TableField(value = "salesman_mobile")
    private String salesmanMobile;


    /**
     * 针对整个销售订单的备注
     */
    @Schema(description = "针对整个销售订单的备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * ERP同步时间
     */
    @Schema(description = "ERP同步时间")
    @TableField(value = "synchronization_time")
    private Date synchronizationTime;

    /**
     * 贸易条款id
     */
    @Schema(description = "贸易条款id")
    @TableField(value = "trade_id")
    private Integer tradeId;

    /**
     * 运输条款
     */
    @Schema(description = "运输条款ID")
    @TableField(value = "collect_id")
    @LogTag(name = "运输条款")
    private Integer collectId;

    /**
     * 付款条款
     */
    @Schema(description = "付款条款ID")
    @TableField(value = "pay_id")
    private Integer payId;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 导入时间
     */
    @Schema(description = "导入时间")
    @TableField(value = "import_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date importTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    @LogTag(name = "创建人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String createBy;
    /**
     * 创建人名字
     */
    @Schema(description = "创建人名字")
    @TableField(exist = false)
    private String createName;
    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    @LogTag(name = "修改人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String updateBy;

    /**
     * 关联销售订单物料
     */
    @Schema(description = "关联销售订单物料")
    @TableField(exist = false)
    private List<SaleOrderMaterialEntity> saleOrderMaterials;

    /**
     * 按物料查询时的销售订单行物料
     */
    @Schema(description = "按物料查询时的销售订单行物料")
    @TableField(exist = false)
    private SaleOrderMaterialEntity saleOrderMaterial;

    /**
     * 物料行id
     */
    @TableField(exist = false)
    private Integer saleOrderMaterialId;

    /**
     * 销售订单拓展字段1
     */
    @Schema(description = "销售订单拓展字段1")
    @TableField(value = "sale_order_extend_field_one")
    private String saleOrderExtendFieldOne;
    /**
     * 销售订单拓展字段2
     */
    @Schema(description = "销售订单拓展字段2")
    @TableField(value = "sale_order_extend_field_two")
    private String saleOrderExtendFieldTwo;
    /**
     * 销售订单拓展字段3
     */
    @Schema(description = "销售订单拓展字段3")
    @TableField(value = "sale_order_extend_field_three")
    private String saleOrderExtendFieldThree;
    /**
     * 销售订单拓展字段4
     */
    @Schema(description = "销售订单拓展字段4")
    @TableField(value = "sale_order_extend_field_four")
    private String saleOrderExtendFieldFour;
    /**
     * 销售订单拓展字段5
     */
    @Schema(description = "销售订单拓展字段5")
    @TableField(value = "sale_order_extend_field_five")
    private String saleOrderExtendFieldFive;

    /**
     * 销售订单拓展字段6
     */
    @Schema(description = "销售订单拓展字段6")
    @TableField(value = "sale_order_extend_field_six")
    private String saleOrderExtendFieldSix;
    /**
     * 销售订单拓展字段7
     */
    @Schema(description = "销售订单拓展字段7")
    @TableField(value = "sale_order_extend_field_seven")
    private String saleOrderExtendFieldSeven;
    /**
     * 销售订单拓展字段8
     */
    @Schema(description = "销售订单拓展字段8")
    @TableField(value = "sale_order_extend_field_eight")
    private String saleOrderExtendFieldEight;
    /**
     * 销售订单拓展字段9
     */
    @Schema(description = "销售订单拓展字段9")
    @TableField(value = "sale_order_extend_field_nine")
    private String saleOrderExtendFieldNine;
    /**
     * 销售订单拓展字段10
     */
    @Schema(description = "销售订单拓展字段10")
    @TableField(value = "sale_order_extend_field_ten")
    private String saleOrderExtendFieldTen;


}
