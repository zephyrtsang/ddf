package com.yelink.dfs.metrics.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsUniCode;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import com.yelink.metrics.core.constant.enums.TimeDimension;
import com.yelink.metrics.core.domain.BaseMetricsEntity;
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
//@MetricsInfo(comment = "质量每日统计-按工序&不良", modelCode = "qualityTarget", diyUniCode = true)
@TableName(value = "dfs_metrics_procedure_defect_daily", schema = "dfs_metrics")
public class MetricsProcedureDefectDailyEntity extends BaseMetricsEntity {

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "记录日期", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.DAY)
    @TableField(value = "record_time")
    @MetricsUniCode
    private Date recordTime;

    @MetricsColumn(comment = "工序名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "procedure_name")
    @MetricsUniCode
    private String procedureName;


    @MetricsColumn(comment = "不良编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "defect_code")
    @MetricsUniCode
    private String defectCode;

    @MetricsColumn(comment = "不良名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "defect_name")
    private String defectName;

    @MetricsColumn(comment = "不良类型编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "defect_type_code")
    private String defectTypeCode;


    @MetricsColumn(comment = "不良类型名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "defect_type_name")
    private String defectTypeName;

    @MetricsColumn(comment = "不良计数", filedDefine = FieldDefine.TARGET)
    @TableField(value = "defect_count")
    private Integer defectCount;


}
