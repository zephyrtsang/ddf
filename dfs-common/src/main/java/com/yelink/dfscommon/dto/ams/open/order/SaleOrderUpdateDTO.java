package com.yelink.dfscommon.dto.ams.open.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.dfs.order.OrderStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 销售订单新增实体
 * @author zhuangweiqin
 * @Date 2022-08-22 15:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderUpdateDTO {

    /**
     * 销售订单id
     */
    @Schema(description = "销售订单id", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableId(value = "sale_order_id", type = IdType.AUTO)
    @NotBlank(message = "销售订单id不能为空")
    private Integer saleOrderId;

    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "sale_order_number")
    @NotBlank(message = "销售订单编号不能为空")
    private String saleOrderNumber;

    /**
     * 销售订单状态  1-创建，2-发放，3- 完成 4-关闭 5-取消
     * {@link OrderStateEnum}
     */
    @Schema(description = "销售订单状态  1-创建，2-发放，3- 完成 4-关闭 5-取消", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "state")
    @NotBlank(message = "销售订单状态不能为空")
    private Integer state;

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
    @Schema(description = "客户编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "客户编码不能为空")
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
    @Schema(description = "客户联系方式", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "customer_mobile")
    @NotBlank(message = "客户联系方式不能为空")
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
    @Schema(description = "销售员编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "salesman_code")
    @NotBlank(message = "销售员编号不能为空")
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
    @Schema(description = "销售人手机号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "salesman_mobile")
    @NotBlank(message = "销售人手机号不能为空")
    private String salesmanMobile;

    /**
     * 针对整个销售订单的备注
     */
    @Schema(description = "针对整个销售订单的备注")
    @TableField(value = "remark")
    private String remark;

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
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    @LogTag(name = "创建人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    @LogTag(name = "修改人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String updateBy;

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
     * 关联销售订单物料
     */
    @Schema(description = "关联销售订单物料", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(exist = false)
    @NotBlank(message = "关联销售订单物料不能为空")
    private List<SaleOrderMaterialUpdateDTO> saleOrderMaterials;

    public interface Update {
    }

}
