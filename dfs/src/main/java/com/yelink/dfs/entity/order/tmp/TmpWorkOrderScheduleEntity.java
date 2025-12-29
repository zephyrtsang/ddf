package com.yelink.dfs.entity.order.tmp;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * @author huangxiaocheng
 * @Date 2021-12-21 17:42
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_tmp_work_order_schedule")
public class TmpWorkOrderScheduleEntity extends Model<TmpWorkOrderScheduleEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 订单id
     */
    @TableField(value = "order_id")
    private Integer orderId;

    /**
     * 生产订单号
     */
    @TableField(value = "order_number")
    private String orderNumber;

    /**
     * 排程状态（unScheduled-不排程 toBeScheduled-待排程 scheduled-已排程））
     */
    @TableField(value = "schedule_status_name")
    private String scheduleStatusName;

    /**
     * 接单日期
     */
    @TableField(value = "order_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderDate;

    /**
     * 交货期
     */
    @TableField(value = "delivery_deadline")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deliveryDeadline;

    /**
     * 计划生产开始时间
     */
    @TableField(value = "planned_delivery_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date plannedDeliveryDate;

    /**
     * 计划发货日期
     */
    @TableField(value = "planned_ship_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date plannedShipDate;

    /**
     * 类型
     */
    @TableField(value = "model_type")
    private String modelType;

    /**
     * 客户名称
     */
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 下发数量
     */
    @TableField(value = "need_produce_quantity")
    private Double needProduceQuantity;

    /**
     * 图纸编号
     */
    @TableField(value = "drawing_code")
    private String drawingCode;

    /**
     * 销售单号
     */
    @TableField(value = "sale_order_code")
    private String saleOrderCode;

    /**
     * 订单产品型号
     */
    @TableField(value = "product_code")
    private String productCode;

    /**
     * 订单数量
     */
    @TableField(value = "product_reserve_num")
    private Double productReserveNum;

    /**
     * 包装方式
     */
    @TableField(value = "packing_method")
    private String packingMethod;

    /**
     * 工单id
     */
    @TableField(value = "work_order_id")
    private Integer workOrderId;

    /**
     * 生产工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 产线名称
     */
    @TableField(value = "line_name")
    private String lineName;

    /**
     * 计划数量
     */
    @TableField(value = "plan_quantity")
    private Double planQuantity;

    /**
     * 完成数量
     */
    @TableField(value = "finish_count")
    private Double finishCount;

    /**
     * 计划开始时间
     */
    @TableField(value = "start_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;

    /**
     * 计划完成时间
     */
    @TableField(value = "end_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;

    /**
     * 是否齐套
     */
    @TableField(value = "material_is_complete")
    private Boolean materialIsComplete;

    /**
     * 欠套数量
     */
    @TableField(value = "material_owe_num")
    private Double materialOweNum;

    /**
     * 车间编码
     */
    @TableField(value = "grid_code")
    private String gridCode;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 工单状态  0-创建、1-发放、2-投入、3-挂起、4-完成、5-关闭、6-取消
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * 工单状态名称  0-创建、1-发放、2-投入、3-挂起、4-完成、5-关闭、6-取消
     */
    @TableField(value = "state_name")
    private String stateName;

    /**
     * 不良数量
     */
    @TableField(value = "unqualified")
    private Double unqualified;

    /**
     * 工单进度（工单完成率）
     */
    @TableField(value = "progress")
    private Double progress;

    /**
     * 实际开始时间
     */
    @TableField(value = "actual_start_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualStartDate;

    /**
     * 实际结束时间
     */
    @TableField(value = "actual_end_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualEndDate;

    /**
     * 产线ID
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 车间名称
     */
    @TableField(value = "gname")
    private String gname;
    
    /**
     * 是否锁定
     */
    @TableField(value = "is_lock")
    private Boolean isLock;

    /**
     * 扩展字段
     */
    @TableField(exist = false)
    private Map<String, String> extend;

    /**
     * 物料字段
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;
    
    /**
     * 排序字段
     */
    @TableField(exist = false)
    private Date sortDate;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
