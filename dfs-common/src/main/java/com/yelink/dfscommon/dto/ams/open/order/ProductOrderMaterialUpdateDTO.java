package com.yelink.dfscommon.dto.ams.open.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 生产订单关联表实体
 *
 * @author zhuangweiqin
 * @Date 2022-08-22 15:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderMaterialUpdateDTO {

    /**
     * id
     */
    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 生产订单id
     */
    @Schema(description = "生产订单id", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "product_order_id")
    private Integer productOrderId;

    /**
     * 生产订单编号
     */
    @Schema(description = "生产订单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    /**
     * 物料 id
     */
    @Schema(description = "物料 id", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "plan_quantity")
    private Double planQuantity;

    /**
     * 排产数量(关联的非取消状态的生产工单的计划数量之和)
     */
    @Schema(description = "排产数量(关联的非取消状态的生产工单的计划数量之和)")
    @TableField(value = "scheduled_production_quantity")
    private Double scheduledProductionQuantity;

    /**
     * 需生产数量/下发数量
     */
    @Schema(description = "需生产数量/下发数量")
    @TableField(value = "need_produce_quantity")
    private Double needProduceQuantity;

    /**
     * 完成数量(关联的非取消状态的生产工单的完成数量之和)
     */
    @Schema(description = "完成数量(关联的非取消状态的生产工单的完成数量之和)")
    @TableField(value = "finish_count")
    private Double finishCount;

    /**
     * 不合格数
     */
    @Schema(description = "不合格数")
    @TableField(value = "unqualified_count")
    private Double unqualifiedCount;

    /**
     * 计划开始生产时间
     */
    @Schema(description = "计划开始生产时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "plan_product_start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planProductStartTime;

    /**
     * 计划生产完成时间
     */
    @Schema(description = "计划生产完成时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "plan_product_end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planProductEndTime;

    /**
     * 销售订单编码
     */
    @Schema(description = "销售订单编码( 如果需要关联销售订单则必传,否则非必填 )")
    @TableField(value = "sale_order_code")
    private String saleOrderCode;

    /**
     * 关联销售订单的物料行ID
     */
    @Schema(description = "关联销售订单的物料行ID( 如果需要关联销售订单则必传,否则非必填 )")
    @TableField(value = "relate_sale_order_material_id")
    private Integer relateSaleOrderMaterialId;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 进度（完成率）
     */
    @Schema(description = "进度（完成率）")
    @TableField(value = "progress")
    private Double progress;

    /**
     * 优先级（1-正常、2-优先、3-加急、4-特急）
     */
    @Schema(description = "优先级（1-正常、2-优先、3-加急、4-特急）")
    @TableField(value = "priority")
    @LogTag(name = "优先级")
    private String priority;

    /**
     * 车间编码
     */
    @Schema(description = "车间编码")
    @TableField(value = "grid_code")
    private String gridCode;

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

    public interface Insert {
    }

    public interface Update {
    }

}
