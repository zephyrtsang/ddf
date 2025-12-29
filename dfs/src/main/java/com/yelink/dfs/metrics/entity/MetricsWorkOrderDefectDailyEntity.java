package com.yelink.dfs.metrics.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.metrics.config.MetricsRemark;
import com.yelink.metrics.api.dto.common.BaseMaterialEntity;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsUniCode;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import com.yelink.metrics.core.constant.enums.TimeDimension;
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
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
//转到metric项目
//@MetricsInfo(comment = "不良项每日统计（按工单）", modelCode = "workOrderTarget", diyUniCode = true)
@TableName(value = "dfs_metrics_work_order_defect_daily", schema = "dfs_metrics")
public class MetricsWorkOrderDefectDailyEntity extends BaseMaterialEntity {

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "记录日期", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.DAY)
    @TableField(value = "record_time")
    @MetricsUniCode
    private Date recordTime;

    @MetricsColumn(comment = "生产工单号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_order_number")
    @MetricsUniCode
    private String workOrderNumber;

    @MetricsColumn(comment = "不良项编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "defect_code")
    @MetricsUniCode
    private String defectCode;

    // ----

    @MetricsColumn(comment = "不良项", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "defect_name")
    private String defectName;

    @MetricsColumn(comment = "不良类型编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "defect_type_code")
    private String defectTypeCode;

    @MetricsColumn(comment = "不良类型", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "defect_type_name")
    private String defectTypeName;

    @MetricsColumn(comment = "物料编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_code")
    private String materialCode;

    @MetricsColumn(comment = "生产订单号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    @MetricsColumn(comment = "工作中心id", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    @MetricsColumn(comment = "工作中心名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_name")
    private String workCenterName;

    @MetricsColumn(comment = "产线id", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "line_id")
    private Integer lineId;

    @MetricsColumn(comment = "产线名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "line_name")
    private String lineName;

    @MetricsColumn(comment = "车间id", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "gid")
    private Integer gid;

    @MetricsColumn(comment = "车间名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "gname")
    private String gname;

    @MetricsColumn(comment = "工序", filedDefine = FieldDefine.DIMENSION, remark = "工单存在多工序则展示位：ALL")
    @TableField(value = "craft_procedure_name")
    @MetricsUniCode
    private String craftProcedureName;


    // ----

    @MetricsColumn(comment = "不良项数", remark = MetricsRemark.UNQUALIFIED_RECORD_ITEM_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "defect_count")
    private Double defectCount;



}
