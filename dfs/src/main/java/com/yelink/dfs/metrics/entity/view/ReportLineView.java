package com.yelink.dfs.metrics.entity.view;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsInfo;
import com.yelink.metrics.core.constant.annotations.MetricsView;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import lombok.*;

import java.util.Date;

/**
 * 报工记录
 * <p>{@link MetricsInfo} 指标表相关信息</p>
 * <p>{@link MetricsView} 视图相关信息</p>
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@MetricsInfo(comment = "报工记录", modelCode = "workOrderTarget")
@MetricsView(sql = """
        SELECT
         	wo.sale_order_number,
         	wo.product_order_number,
         	rl.work_order AS work_order_number,
         	wo.material_code,
         	m.`name` AS material_name,
         	a.aid,
         	a.aname,
         	g.gid,
         	g.gname,
         	wo.work_center_id,
         	wo.work_center_name,
         	CASE
         			WHEN rl.device_id IS NOT NULL THEN 'device'
         			WHEN rl.team_id IS NOT NULL THEN 'team'
         			WHEN rl.line_id IS NOT NULL THEN 'line'
         			ELSE NULL
         	END AS work_center_type,   -- 中作中心类型
         	CASE
         			WHEN rl.device_id IS NOT NULL THEN rl.device_id
         			WHEN rl.team_id IS NOT NULL THEN rl.team_id
         			WHEN rl.line_id IS NOT NULL THEN rl.line_id
         			ELSE NULL
         	END AS product_basic_unit_id,	  -- 生产基本单元id
         	CASE
         			WHEN rl.device_name IS NOT NULL THEN rl.device_name
         			WHEN rl.team_name IS NOT NULL THEN rl.team_name
         			WHEN rl.line_name IS NOT NULL THEN rl.line_name
         			ELSE NULL
         	END AS product_basic_unit_name,   -- 生产基本单元名称
         	CASE
         			WHEN rl.resource_device_id IS NOT NULL THEN 'device'
         			WHEN rl.resource_team_id IS NOT NULL THEN 'team'
         			WHEN rl.resource_line_id IS NOT NULL THEN 'line'
         			ELSE NULL
         	END AS relevance_type,  -- 关联资源类型
         	CASE
         			WHEN rl.resource_device_id IS NOT NULL THEN rl.resource_device_id
         			WHEN rl.resource_team_id IS NOT NULL THEN rl.resource_team_id
         			WHEN rl.resource_line_id IS NOT NULL THEN rl.resource_line_id
         			ELSE NULL
         	END AS relevance_unit_id,	 -- 关联资源id
         	CASE
         			WHEN rl.resource_device_name IS NOT NULL THEN rl.resource_device_name
         			WHEN rl.resource_team_name IS NOT NULL THEN rl.resource_team_name
         			WHEN rl.resource_line_name IS NOT NULL THEN rl.resource_line_name
         			ELSE NULL
         	END AS relevance_unit_name, -- 关联资源名称
         	rl.shift_type, -- 班次名称
         	rl.user_name, -- 上报人账号
         	rl.user_nickname,  -- 上报人昵称
         	rl.operator, -- 操作员账号
         	rl.operator_name,  -- 操作员昵称
         	COALESCE(
         			CASE rl.type
         					WHEN 'auto' THEN '设备采集'
         					WHEN 'report' THEN '手动报工'
         					END,
         			NULL
         	) AS report_type, -- 报工类型
         	rl.finish_count, -- 手动上报完成数
         	rl.unqualified, -- 手动上报不良数
         	ROUND(rl.finish_count/(rl.finish_count + IFNULL(rl.unqualified, 0)),4) AS qualified_rate, -- 手动上报合格率
         	rl.auto_count, -- 采集器采集数量
         	rl.auto_unqualified, -- 采集器采集不良数
         	ROUND(rl.auto_count/(rl.auto_count + IFNULL(rl.auto_unqualified, 0)),4) AS auto_qualified_rate, -- 采集器采集合格率
         	rl.create_time, -- 创建时间
         	rl.report_time AS report_start_time, -- 报工开始时间
         	rl.report_end_time,	-- 报工结束时间
         	wo.business_unit_code, -- 业务单元编码
         	wo.business_unit_name, -- 业务单元名称
         	sku.sku_name -- 特征参数
         FROM `dfs`.`dfs_report_line` rl
         LEFT JOIN `dfs`.`dfs_work_order` wo ON rl.work_order = wo.work_order_number
         LEFT JOIN `dfs`.`dfs_material` m ON wo.material_code = m.`code`
         LEFT JOIN `dfs`.`dfs_production_line` pl ON wo.line_id = pl.production_line_id
         LEFT JOIN `dfs`.`dfs_grid` g ON g.gid = pl.gid
         LEFT JOIN `dfs`.`dfs_sku` sku ON wo.sku_id = sku.sku_id
         LEFT JOIN `dfs`.`dfs_work_center` wc ON wc.id = wo.work_center_id
         LEFT JOIN `dfs`.`dfs_area` a ON a.aid = wc.aid
        
""")
@TableName(value = "v_dimension_report_line", schema = "dfs_metrics")
public class ReportLineView {
    @MetricsColumn(comment = "销售订单号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    @MetricsColumn(comment = "生产订单号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    @MetricsColumn(comment = "生产工单号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    @MetricsColumn(comment = "物料编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_code")
    private String materialCode;

    @MetricsColumn(comment = "物料名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_name")
    private String materialName;

    @MetricsColumn(comment = "厂区id")
    @TableField(value = "aid")
    private String aid;

    @MetricsColumn(comment = "厂区名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "aname")
    private String aname;

    @MetricsColumn(comment = "车间id")
    @TableField(value = "gid")
    private String gid;

    @MetricsColumn(comment = "车间名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "gname")
    private String gname;

    @MetricsColumn(comment = "工作中心id")
    @TableField(value = "work_center_id")
    private String workCenterId;

    @MetricsColumn(comment = "工作中心名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_name")
    private String workCenterName;

    @MetricsColumn(comment = "工作中心类型", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_type")
    private String workCenterType;

    @MetricsColumn(comment = "生产基本单元id")
    @TableField(value = "product_basic_unit_id")
    private String productBasicUnitId;

    @MetricsColumn(comment = "生产基本单元名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "product_basic_unit_name")
    private String productBasicUnitName;

    @MetricsColumn(comment = "关联资源类型", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "relevance_type")
    private String relevanceType;

    @MetricsColumn(comment = "关联资源id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "relevance_unit_id")
    private String relevanceUnitId;

    @MetricsColumn(comment = "关联资源名称", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "relevance_unit_name")
    private String relevanceUnitName;

    @MetricsColumn(comment = "班次名称", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "shift_type")
    private String shiftType;

    @MetricsColumn(comment = "上报人账号", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "user_name")
    private String userName;

    @MetricsColumn(comment = "上报人昵称", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "user_nickname")
    private String userNickname;

    @MetricsColumn(comment = "操作员账号", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "operator")
    private String operator;

    @MetricsColumn(comment = "操作员昵称", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "operator_name")
    private String operatorName;

    @MetricsColumn(comment = "报工类型", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "report_type")
    private String reportType;

    @MetricsColumn(comment = "手动上报完成数", filedDefine = FieldDefine.TARGET)
    @TableField(value = "finish_count")
    private Integer finishCount;

    @MetricsColumn(comment = "手动上报不良数", filedDefine = FieldDefine.TARGET)
    @TableField(value = "unqualified")
    private Integer unqualified;

    @MetricsColumn(comment = "手动上报合格率", filedDefine = FieldDefine.TARGET)
    @TableField(value = "qualified_rate")
    private Double qualifiedRate;

    @MetricsColumn(comment = "采集器采集数量", filedDefine = FieldDefine.TARGET)
    @TableField(value = "auto_count")
    private Integer autoCount;

    @MetricsColumn(comment = "采集器采集不良数", filedDefine = FieldDefine.TARGET)
    @TableField(value = "auto_unqualified")
    private Integer autoUnqualified;

    @MetricsColumn(comment = "采集器采集合格率", filedDefine = FieldDefine.TARGET)
    @TableField(value = "auto_qualified_rate")
    private Double autoQualifiedRate;

    @MetricsColumn(comment = "创建时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "create_time")
    private Date createTime;

    @MetricsColumn(comment = "报工开始时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "report_start_time")
    private Date reportStartTime;

    @MetricsColumn(comment = "报工结束时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "report_end_time")
    private Date reportEndTime;

    @MetricsColumn(comment = "业务单元编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "business_unit_code")
    private String businessUnitCode;

    @MetricsColumn(comment = "业务单元名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "business_unit_name")
    private String businessUnitName;

    @MetricsColumn(comment = "物料特征参数", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "sku_name")
    private String skuName;

}