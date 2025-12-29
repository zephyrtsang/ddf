package com.yelink.dfs.entity.datax;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "v_ams_product_order_material", schema = "dfs_metrics")
public class DataxProductOrderMaterialEntity extends Model<DataxProductOrderMaterialEntity> {



    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "生产订单id")
    @TableField(value = "product_order_id")
    private Integer productOrderId;

    /**
     * 生产订单编号
     */
    @Schema(description = "生产订单编号")
    @TableField(value = "product_order_number")
    private String productOrderNumber;


    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    @TableField(value = "plan_quantity")
    private Double planQuantity;

    /**
     * 生产数量 （完成数量（关联的生产工单回填的完成数量））
     */
    @Schema(description = "生产数量")
    @TableField(value = "finish_count")
    private Double finishCount;

    /**
     * 不合格数
     */
    @Schema(description = "不合格数")
    @TableField(value = "unqualified_count")
    private Double unqualifiedCount;

    /**
     * 计划生产开始时间
     */
    @Schema(description = "计划生产开始时间")
    @TableField(value = "plan_product_start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planProductStartTime;

    /**
     * 计划生产完成时间
     */
    @Schema(description = "计划生产完成时间")
    @TableField(value = "plan_product_end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planProductEndTime;

    /**
     * 实际开始时间
     */
    @Schema(description = "实际开始时间")
    @TableField(value = "actual_product_start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualProductStartTime;

    /**
     * 实际结束时间
     */
    @Schema(description = "实际结束时间")
    @TableField(value = "actual_product_end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualProductEndTime;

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
     * 生产订单物料行号
     */
    @Schema(description = "生产订单物料行号")
    @TableField(value = "line_number")
    private Integer lineNumber;

    /**
     * 关联的销售订单物料行号
     */
    @Schema(description = "关联的销售订单物料行号")
    @TableField(value = "related_sale_order_material_line_number")
    private Integer relatedSaleOrderMaterialLineNumber;


    /**
     * 物料 id
     */
    @Schema(description = "物料 id")
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;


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
     * 销售订单编码
     */
    @Schema(description = "销售订单编码")
    @TableField(value = "sale_order_code")
    private String saleOrderCode;


    /**
     * 关联销售订单的物料行ID
     */
    @Schema(description = "关联销售订单的物料行ID")
    @TableField(value = "relate_sale_order_material_id")
    private Integer relateSaleOrderMaterialId;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 排程状态（unScheduled-不排程 toBeScheduled-待排程 scheduled-已排程）
     */
    @Schema(description = "排程状态（unScheduled-不排程 toBeScheduled-待排程 scheduled-已排程）")
    @TableField(value = "scheduling_status")
    private String schedulingStatus;


    /**
     * 排程方式（produceOnFirst-优先生产   stockOnFirst-优先库存）
     */
    @Schema(description = "排程方式（produceOnFirst-优先生产   stockOnFirst-优先库存）")
    @TableField(value = "schedule_mode")
    private String scheduleMode;


    /**
     * 进度（完成率）
     */
    @Schema(description = "进度（完成率）")
    @TableField(value = "progress")
    private Double progress;

    /**
     * 生产订单工序进度
     */
    @Schema(description = "生产订单工序进度")
    @TableField(value = "procedure_process")
    private Double procedureProcess;

    /**
     * 生产订单工序进度详情
     */
    @Schema(description = "生产订单工序进度详情")
    @TableField(value = "procedure_process_detail")
    private String procedureProcessDetail;


    /**
     * 合单状态(0-否 1-被合 2-合)
     */
    @Schema(description = "合单状态(0-否 1-被合 2-合)")
    @TableField(value = "merged_state")
    private Integer mergedState;


    /**
     * 关联的合单号
     */
    @Schema(description = "关联的合单号")
    @TableField(value = "merge_order_number")
    private String mergeOrderNumber;

    /**
     * 优先级（1-正常、2-优先、3-加急、4-特急）
     */
    @Schema(description = "优先级（1-正常、2-优先、3-加急、4-特急）")
    @TableField(value = "priority")
    // @LogTag(name = "优先级")
    @OpLogField(name = "优先级")
    private String priority;

    /**
     * 车间编码
     */
    @Schema(description = "车间编码")
    @TableField(value = "grid_code")
    private String gridCode;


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
    // @LogTag(name = "创建人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "创建人")
    private String createBy;


    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    // @LogTag(name = "修改人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "修改人")
    private String updateBy;

    /**
     * 同步时间
     */
    @Schema(description = "同步时间")
    @TableField(value = "synchronization_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date synchronizationTime;

    /**
     * BOM编码
     */
    @Schema(description = "BOM编码")
    @TableField(value = "bom_number")
    private String bomNumber;

    /**
     * BOM版本
     */
    @Schema(description = "BOM版本")
    @TableField(value = "bom_version")
    private String bomVersion;


    /**
     * 根据Bom拆分后的层级数，辅助计划的齐备性算法需要使用到
     */
    @Schema(description = "根据Bom拆分后的层级数，辅助计划的齐备性算法需要使用到")
    @TableField(value = "bom_layer_num")
    private Integer bomLayerNum;

    /**
     * bom系数，辅助计划的齐备性算法需要使用到
     */
    @Schema(description = "bom系数，辅助计划的齐备性算法需要使用到")
    @TableField(value = "bom_ratio")
    private Double bomRatio;


    /**
     * 物料是否齐套(1-是 0-否) 用于工单排程时按齐套情况导入生产订单
     */
    @Schema(description = "物料是否齐套(1-是 0-否) 用于工单排程时按齐套情况导入生产订单")
    @TableField(value = "material_is_complete")
    private Boolean materialIsComplete;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 过程状态
     */
    @Schema(description = "过程状态")
    @TableField(value = "process_status")
    private Integer processStatus;


    /**
     * 要货日期
     * 计划交货时间  --> 要货日期
     * 关联的销售订单带出
     */
    @Schema(description = "要货日期 计划交货时间  --> 要货日期 关联的销售订单带出")
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date requireGoodsDate;

    /**
     * 发货日期
     * 实际交货时间  -- > 发货日期
     * 关联的销售订单带出
     */
    @Schema(description = "发货日期 实际交货时间  -- > 发货日期 关联的销售订单带出")
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date deliveryDate;

    /**
     * 业务单元名称
     */
    @Schema(description = "业务单元名称")
    @TableField(value = "business_unit_name")
    private String businessUnitName;


}
