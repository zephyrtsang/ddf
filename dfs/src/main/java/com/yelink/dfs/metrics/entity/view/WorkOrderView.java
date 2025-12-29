package com.yelink.dfs.metrics.entity.view;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.dfs.metrics.config.MetricsRemark;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsInfo;
import com.yelink.metrics.core.constant.annotations.MetricsView;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import lombok.*;

import java.util.Date;

/**
 * 维修记录（视图）
 * <p>产品跟学武要这样设计的~</p>
 * <p>{@link MetricsInfo} 指标表相关信息</p>
 * <p>{@link MetricsView} 视图相关信息</p>
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@MetricsInfo(comment = "生产工单列表", modelCode = "workOrderTarget")
@MetricsView(sql ="""
        SELECT
        	wo.sale_order_number,
        	wo.product_order_number,
        	wo.work_order_number,
        	wo.state,
        	COALESCE(
        			CASE wo.state
        					WHEN 1 THEN '创建'
        					WHEN 2 THEN '生效'
        					WHEN 3 THEN '投产'
        					WHEN 4 THEN '挂起'
        					WHEN 5 THEN '完成'
        					WHEN 6 THEN '关闭'
        					WHEN 7 THEN '取消'
        					END,
        			NULL -- 添加兜底值
        	) AS state_name,
        	wo.material_code,
        	m.`name` AS material_name,
        	wo.work_center_type,
        	bu.production_basic_unit_name,
        	wo.create_date AS create_time,
        	wo.start_date AS plan_start_time,
        	wo.actual_start_date AS actual_start_time,
        	wo.end_date AS plan_end_time,
        	wo.actual_end_date AS actual_end_time,
        	wo.plan_quantity,
        	mwo.capacity, -- 工单产能
        	mwo.theory_working_hour, -- 单件理论工时
        	mwo.human_working_hour + mwo.resource_working_hour AS input_hour, -- 投入工时
        	mwo.achievements, -- 生产绩效
        	wo.finish_count AS produce_quantity, -- 计划数量
        	wo.unqualified AS unqualified_quantity,  -- 不良数量
        	mwo.direct_access_quantity, -- 直通数
        	mwo.unqualified_record_item_quantity,  -- 不良项记录数量
        	mwo.repair_quantity,  -- 维修数量
        	mwo.repair_quantity - mwo.repair_qualified_quantity AS repair_scrap_quantity, -- 维修报废数
        	wo.actual_working_hours, -- 生产工时(时间点到第一次【投产】时间点，并剔除挂起的时间)
        	mwo.exception_hour, -- 异常工时
        	mwo.stop_line_hour, -- 停机工时(异常工时中停线的)
        	COALESCE(mwo.exception_hour, 0) + COALESCE(wo.actual_working_hours, 0) AS total_hour, -- 总工时 = 异常工时+生产工时
        	oti.code AS order_type, -- 单据类型
        	oti.name AS order_type_name, -- 单据类型名称
        	wo.business_unit_code, -- 业务单元编码
        	wo.business_unit_name, -- 业务单元名称
        	sku.sku_name, -- 特征参数
        	CASE
        			WHEN wo.actual_end_date IS NULL THEN NULL
        			WHEN wo.actual_end_date < wo.end_date THEN ROUND(TIMESTAMPDIFF(SECOND, wo.actual_end_date, wo.end_date) / 86400.0, 2)
        			ELSE NULL
        	END AS end_advance_days, -- 结束提前天数
        	CASE
        			WHEN wo.actual_end_date IS NULL THEN NULL
        			WHEN wo.actual_end_date > wo.end_date THEN ROUND(TIMESTAMPDIFF(SECOND, wo.end_date, wo.actual_end_date) / 86400.0, 2)
        			ELSE NULL
        	END AS end_delay_days, -- 结束延迟天数
        
            wo.remark   AS remark,
             m.type_name AS material_type_name,
             COALESCE((CASE m.sort
                              WHEN 'purchase' THEN '采购品'
                              WHEN 'product' THEN '生产品'
                              WHEN 'outsourcing' THEN '委外品' END), NULL)   AS material_sort_name,
             m.standard  AS material_standard,
             m.drawing_number AS material_drawing_number,
             m.raw_material AS material_raw_material,
             m.custom_field_one AS material_custom_field_one,
             m.custom_field_two AS material_custom_field_two,
             m.custom_field_three AS material_custom_field_three,
             m.custom_field_four AS material_custom_field_four,
             m.custom_field_five AS material_custom_field_five,
             m.custom_field_six AS material_custom_field_six,
             m.custom_field_seven AS material_custom_field_seven,
             m.custom_field_eight AS material_custom_field_eight,
             m.custom_field_nine AS material_custom_field_nine,
             m.custom_field_ten AS material_custom_field_ten,
             m.custom_field_eleven AS material_custom_field_eleven,
             grid.gcode AS grid_code,
             mwo.gname AS grid_name,
             mwo.work_center_id AS work_center_id,
             mwo.work_center_name AS work_center_name,
             mwo.production_basic_unit_code AS production_basic_unit_code,
             mwo.production_basic_unit_model_type AS production_basic_unit_model_type
        
        FROM `dfs`.`dfs_work_order` wo
        LEFT JOIN `dfs`.`dfs_material` m ON wo.material_code = m.`code`
        LEFT JOIN `dfs_metrics`.`dfs_metrics_work_order` mwo ON wo.work_order_number = mwo.work_order_number
        LEFT JOIN `dfs`.`dfs_order_type_item` oti ON wo.order_type = oti.code and  wo.business_type = oti.business_type_code
        LEFT JOIN `dfs`.`dfs_sku` sku ON wo.sku_id = sku.sku_id
        LEFT JOIN `dfs`.`dfs_grid` `grid` ON `mwo`.`gid` = `grid`.`gid`
        LEFT JOIN (
        	SELECT
        		work_order_number,
        		GROUP_CONCAT(production_basic_unit_name SEPARATOR ',') AS production_basic_unit_name
        	FROM `dfs`.`dfs_work_order_basic_unit_relation`
        	GROUP BY work_order_number
        ) AS bu on wo.work_order_number = bu.work_order_number
        LEFT JOIN (
        	SELECT
        		work_order_number,
        		GROUP_CONCAT(defect_name ORDER BY `rank` SEPARATOR ',') AS all_defects
        	FROM `dfs_metrics`.`dfs_metrics_top_work_order`
        	WHERE defect_name IS NOT NULL AND defect_name <> ''
        	GROUP BY work_order_number
        ) AS top ON top.work_order_number = wo.work_order_number;
""")
@TableName(value = "v_dimension_work_order", schema = "dfs_metrics")
public class WorkOrderView {

    @MetricsColumn(comment = "销售订单号", filedDefine = FieldDefine.DIMENSION)
    @TableField("sale_order_number")
    private String saleOrderNumber;

    @MetricsColumn(comment = "生产订单号", filedDefine = FieldDefine.DIMENSION)
    @TableField("product_order_number")
    private String productOrderNumber;

    @MetricsColumn(comment = "生产工单号", filedDefine = FieldDefine.DIMENSION)
    @TableField("work_order_number")
    private String workOrderNumber;

    @MetricsColumn(comment = "工单状态", filedDefine = FieldDefine.DIMENSION)
    @TableField("state")
    private Integer state;

    @MetricsColumn(comment = "工单状态名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("state_name")
    private String stateName;

    @MetricsColumn(comment = "物料编码", filedDefine = FieldDefine.DIMENSION)
    @TableField("material_code")
    private String materialCode;

    @MetricsColumn(comment = "物料名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("material_name")
    private String materialName;

    @MetricsColumn(comment = "工作中心类型", filedDefine = FieldDefine.DIMENSION)
    @TableField("work_center_type")
    private String workCenterType;

    @MetricsColumn(comment = "生产基本单元名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("production_basic_unit_name")
    private String productionBasicUnitName;

    @MetricsColumn(comment = "创建时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("create_time")
    private Date createTime;

    @MetricsColumn(comment = "计划开始时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("plan_start_time")
    private Date planStartTime;

    @MetricsColumn(comment = "实际开始时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("actual_start_time")
    private Date actualStartTime;

    @MetricsColumn(comment = "计划结束时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("plan_end_time")
    private Date planEndTime;

    @MetricsColumn(comment = "实际结束时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("actual_end_time")
    private Date actualEndTime;

    @MetricsColumn(comment = "工单计划数", filedDefine = FieldDefine.TARGET)
    @TableField("plan_quantity")
    private Double planQuantity;

    @MetricsColumn(comment = "工单产能", filedDefine = FieldDefine.TARGET)
    @TableField("capacity")
    private Double capacity;

    @MetricsColumn(comment = "单件标准工时", remark = MetricsRemark.THEORY_HOUR, filedDefine = FieldDefine.TARGET)
    @TableField("theory_working_hour")
    private Double theoryWorkingHour;

    @MetricsColumn(comment = "投入工时", filedDefine = FieldDefine.TARGET)
    @TableField("input_hour")
    private Double inputHour;

    @MetricsColumn(comment = "生产绩效", filedDefine = FieldDefine.TARGET)
    @TableField("achievements")
    private Double achievements;

    @MetricsColumn(comment = "工单完成数", remark = MetricsRemark.PRODUCE_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField("produce_quantity")
    private Double produceQuantity;

    @MetricsColumn(comment = "工单不良数", remark = MetricsRemark.UNQUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField("unqualified_quantity")
    private Double unqualifiedQuantity;

    @MetricsColumn(comment = "工单直通数", remark = MetricsRemark.DIRECT_ACCESS_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField("direct_access_quantity")
    private Double directAccessQuantity;

    @MetricsColumn(comment = "工单不良项数", remark = MetricsRemark.UNQUALIFIED_RECORD_ITEM_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField("unqualified_record_item_quantity")
    private Double unqualifiedRecordItemQuantity;

    @MetricsColumn(comment = "维修数", remark = MetricsRemark.REPAIR_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField("repair_quantity")
    private Double repairQuantity;

    @MetricsColumn(comment = "维修报废数", remark = MetricsRemark.REPAIR_SCRAP_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField("repair_scrap_quantity")
    private Double repairScrapQuantity;

    @MetricsColumn(comment = "生产工时", filedDefine = FieldDefine.TARGET, remark = "时间点到第一次【投产】时间点，并剔除挂起的时间")
    @TableField("actual_working_hours")
    private Double actualWorkingHours;

    @MetricsColumn(comment = "异常工时", filedDefine = FieldDefine.TARGET)
    @TableField("exception_hour")
    private Double exceptionHour;

    @MetricsColumn(comment = "停线工时", filedDefine = FieldDefine.TARGET, remark = "异常工时中停线的")
    @TableField("stop_line_hour")
    private Double stopLineHour;

    @MetricsColumn(comment = "总工时", filedDefine = FieldDefine.TARGET, remark = "异常工时+生产工时")
    @TableField("total_hour")
    private Double totalHour;

    @MetricsColumn(comment = "单据类型", filedDefine = FieldDefine.DIMENSION)
    @TableField("order_type")
    private String orderType;

    @MetricsColumn(comment = "单据类型名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("order_type_name")
    private String orderTypeName;

    @MetricsColumn(comment = "业务单元编码", filedDefine = FieldDefine.DIMENSION)
    @TableField("business_unit_code")
    private String businessUnitCode;

    @MetricsColumn(comment = "业务单元名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("business_unit_name")
    private String businessUnitName;

    @MetricsColumn(comment = "物料特征参数", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("sku_name")
    private String skuName;

    @MetricsColumn(comment = "结束提前天数", filedDefine = FieldDefine.TARGET)
    @TableField("end_advance_days")
    private Double endAdvanceDays;

    @MetricsColumn(comment = "结束延迟天数", filedDefine = FieldDefine.TARGET)
    @TableField("end_delay_days")
    private Double endDelayDays;

    @MetricsColumn(comment = "工单备注", filedDefine = FieldDefine.TARGET)
    @TableField("remark")
    private String remark;

    @MetricsColumn(comment = "物料类型", filedDefine = FieldDefine.TARGET)
    @TableField("material_type_name")
    private String materialTypeName;

    @MetricsColumn(comment = "物料分类", filedDefine = FieldDefine.TARGET)
    @TableField("material_sort_name")
    private String materialSortName;

    @MetricsColumn(comment = "物料规格", filedDefine = FieldDefine.TARGET)
    @TableField("material_standard")
    private String materialStandard;

    @MetricsColumn(comment = "物料图号", filedDefine = FieldDefine.TARGET)
    @TableField("material_drawing_number")
    private String materialDrawingNumber;

    @MetricsColumn(comment = "物料材质", filedDefine = FieldDefine.TARGET)
    @TableField("material_raw_material")
    private String materialRawMaterial;

    @MetricsColumn(comment = "物料扩展字段1", filedDefine = FieldDefine.TARGET)
    @TableField("material_custom_field_one")
    private String materialCustomFieldOne;

    @MetricsColumn(comment = "物料扩展字段2", filedDefine = FieldDefine.TARGET)
    @TableField("material_custom_field_two")
    private String materialCustomFieldTwo;

    @MetricsColumn(comment = "物料扩展字段3", filedDefine = FieldDefine.TARGET)
    @TableField("material_custom_field_three")
    private String materialCustomFieldThree;

    @MetricsColumn(comment = "物料扩展字段4", filedDefine = FieldDefine.TARGET)
    @TableField("material_custom_field_four")
    private String materialCustomFieldFour;

    @MetricsColumn(comment = "物料扩展字段5", filedDefine = FieldDefine.TARGET)
    @TableField("material_custom_field_five")
    private String materialCustomFieldFive;

    @MetricsColumn(comment = "物料扩展字段6", filedDefine = FieldDefine.TARGET)
    @TableField("material_custom_field_six")
    private String materialCustomFieldSix;

    @MetricsColumn(comment = "物料扩展字段7", filedDefine = FieldDefine.TARGET)
    @TableField("material_custom_field_seven")
    private String materialCustomFieldSeven;

    @MetricsColumn(comment = "物料扩展字段8", filedDefine = FieldDefine.TARGET)
    @TableField("material_custom_field_eight")
    private String materialCustomFieldEight;

    @MetricsColumn(comment = "物料扩展字段9", filedDefine = FieldDefine.TARGET)
    @TableField("material_custom_field_nine")
    private String materialCustomFieldNine;

    @MetricsColumn(comment = "物料扩展字段10", filedDefine = FieldDefine.TARGET)
    @TableField("material_custom_field_ten")
    private String materialCustomFieldTen;

    @MetricsColumn(comment = "物料扩展字段11", filedDefine = FieldDefine.TARGET)
    @TableField("material_custom_field_eleven")
    private String materialCustomFieldEleven;

    @MetricsColumn(comment = "车间编码", filedDefine = FieldDefine.TARGET)
    @TableField("grid_code")
    private String gridCode;

    @MetricsColumn(comment = "车间名称", filedDefine = FieldDefine.TARGET)
    @TableField("grid_name")
    private String gridName;

    @MetricsColumn(comment = "工作中心id", filedDefine = FieldDefine.TARGET)
    @TableField("work_center_id")
    private Integer workCenterId;

    @MetricsColumn(comment = "工作中心名称", filedDefine = FieldDefine.TARGET)
    @TableField("work_center_name")
    private String workCenterName;

    @MetricsColumn(comment = "生产基本单元编码", filedDefine = FieldDefine.TARGET)
    @TableField("production_basic_unit_code")
    private String productionBasicUnitCode;

    @MetricsColumn(comment = "生产基本单元类型", filedDefine = FieldDefine.TARGET)
    @TableField("production_basic_unit_model_type")
    private String productionBasicUnitModelType;
}