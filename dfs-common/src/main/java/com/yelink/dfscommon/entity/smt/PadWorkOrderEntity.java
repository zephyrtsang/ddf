package com.yelink.dfscommon.entity.smt;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2022-01-06 15:24
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_pad_work_order")
public class PadWorkOrderEntity extends Model<PadWorkOrderEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @LogTag(name = "工单编号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @TableField(value = "work_order_name")
    private String workOrderName;

    /**
     * 状态:0未生效、1生效
     */
    @TableField(value = "status")
    private Boolean status;
    /**
     * 是否按单生产:0否、1是 默认是
     */
    @TableField(value = "is_order_production")
    private Boolean isOrderProduction;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * SimCode的乘数
     */
    @TableField(value = "sim_code_multiplier")
    private Integer simCodeMultiplier;

    /**
     * 工单类型：1-正常工单 2-返回工单
     */
    @TableField(value = "work_order_type")
    private Integer workOrderType;


    /**
     * 关联生产订单
     */
    @TableField("product_order_number")
    private String productOrderNumber;

    /**
     * 关联销售订单
     */
    @TableField("sale_order_number")
    private String saleOrderNumber;

    /**
     * ERP同步单号
     */
    @TableField("erp_document_code")
    private String erpDocumentCode;

    /**
     * 工单状态：2-生效、3-投入、4-挂起、5-完成、6-关闭、7-取消
     */
    @TableField("work_order_status")
    private Integer workOrderStatus;

    /**
     * 工单备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 物料名称
     */
    @TableField(exist = false)
    private String materialName;


    /**
     * 物料规格
     */
    @TableField(exist = false)
    private String materialStandard;



    /**
     * 单位
     */
    @TableField(exist = false)
    private String unit;

    /**
     * 已入库数量
     */
    @TableField(exist = false)
    private Double receivedQuality;


    /**
     * 计划数量
     */
    @TableField(value = "plan_quantity")
    private Double planQuantity;

    /**
     * 已发货数量
     */
    @TableField(value = "shipment_quantity")
    private Double shipmentQuantity;


    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 产线id
     */
    @TableField("line_id")
    private Integer lineId;

    /**
     * skuid
     */
    @TableField("sku_id")
    private Integer skuId;

    /**
     * 产线名称
     */
    @TableField(exist = false)
    private String lineName;

    /**
     * 物料字段
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
