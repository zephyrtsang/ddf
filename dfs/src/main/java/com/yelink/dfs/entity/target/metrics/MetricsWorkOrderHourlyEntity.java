package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.dfs.entity.order.WorkOrderHourlySumEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author shiqidi
 * 生产工单每小时监控
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ToString
@TableName("dfs_metrics_work_order_hourly")
public class MetricsWorkOrderHourlyEntity extends WorkOrderHourlySumEntity {

    @TableField(value = "material_code")
    private String materialCode;

    @TableField(value = "material_name")
    private String materialName;

//    /**
//     * 不良品记录数量: 流水码去重
//     */
//    @TableField(value = "unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
//    private Double unqualifiedRecordQuantity;

    /**
     * 不良项记录数量: 流水码不去重
     */
    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordItemQuantity;

    /**
     * 直通数 = 流水码标记为产出的 - (维修记录在此批流水码中且去重)
     */
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;

    /**
     * 工作中心类型
     */
    @TableField(value = "work_center_type")
    private String workCenterType;

    /**
     * 生产基本单元id
     */
    @TableField(value = "production_basic_unit_id")
    private String productionBasicUnitId;

    /**
     * 生产基本单元名称
     */
    @TableField(value = "production_basic_unit_name")
    private String productionBasicUnitName;

}
