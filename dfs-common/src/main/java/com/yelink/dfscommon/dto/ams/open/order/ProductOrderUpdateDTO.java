package com.yelink.dfscommon.dto.ams.open.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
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
 * 生产订单实体
 * @author zhuangweiqin
 * @Date 2022-08-22 15:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderUpdateDTO {

    /**
     * 生产订单id
     */
    @Schema(description = "生产订单id", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableId(value = "product_order_id", type = IdType.AUTO)
    @NotBlank(message = "生产订单id不能为空")
    private Integer productOrderId;

    /**
     * 生产订单编号
     */
    @Schema(description = "生产订单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "product_order_number")
    @NotBlank(message = "生产订单编号不能为空")
    private String productOrderNumber;

    /**
     * 生产订单状态  1-创建，2-发放，3- 完成 4-关闭 5-取消
     * {@link com.yelink.dfscommon.constant.dfs.order.OrderStateEnum}
     */
    @Schema(description = "生产订单状态  1-创建，2-发放，3- 完成 4-关闭 5-取消", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "状态不能为空")
    @TableField(value = "state")
    private Integer state;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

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
     * 生产订单关联的物料
     */
    @Schema(description = "生产订单关联的物料", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(exist = false)
    @NotBlank(message = "关联的物料不能为空")
    private List<ProductOrderMaterialUpdateDTO> productOrderMaterials;

    /**
     * 新增生产订单时关联的销售订单
     */
    @Schema(description = "新增生产订单时关联的销售订单")
    @TableField(exist = false)
    private String saleOrderCode;

    public interface Insert {
    }

    public interface Update {
    }

}
