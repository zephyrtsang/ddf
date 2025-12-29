package com.yelink.dfs.metrics.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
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
 * @author lzc
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
//转到metric项目
//@MetricsInfo(comment = "生产小时汇总-按工单", modelCode = "workOrderTarget" ,diyUniCode = true)
@TableName(value = "dfs_metrics_work_order_hourly", schema = "dfs_metrics")
public class MetricsWorkOrderHourlyNewEntity extends BaseMaterialEntity {


    @TableField(value = "record_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "记录时间", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.HOUR_DOWN)
    @MetricsUniCode
    private Date recordTime;

    @TableField(value = "work_order_number")
    @MetricsColumn(comment = "生产工单号", filedDefine = FieldDefine.DIMENSION)
    @MetricsUniCode
    private String workOrderNumber;

    @TableField(value = "sale_order_number")
    @MetricsColumn(comment = "销售订单号", filedDefine = FieldDefine.ATTACHMENT)
    private String saleOrderNumber;

    @TableField(value = "product_order_number")
    @MetricsColumn(comment = "生产订单号", filedDefine = FieldDefine.ATTACHMENT)
    private String productOrderNumber;

    @TableField(value = "business_unit_name")
    @MetricsColumn(comment = "业务单元名称", filedDefine = FieldDefine.DIMENSION)
    private String businessUnitName;

    @TableField(value = "a_name")
    @MetricsColumn(comment = "厂区名称", filedDefine = FieldDefine.DIMENSION)
    private String aName;

    @TableField(value = "gid")
    @MetricsColumn(comment = "车间id", filedDefine = FieldDefine.DIMENSION)
    private Integer gid;

    @TableField(value = "gname")
    @MetricsColumn(comment = "车间名称", filedDefine = FieldDefine.DIMENSION)
    private String gname;

    @TableField(value = "work_center_id")
    @MetricsColumn(comment = "工作中心id", filedDefine = FieldDefine.DIMENSION)
    private Integer workCenterId;

    @TableField(value = "work_center_name")
    @MetricsColumn(comment = "工作中心名称", filedDefine = FieldDefine.DIMENSION)
    private String workCenterName;

    @TableField(value = "work_center_type")
    @MetricsColumn(comment = "生产资源类型", filedDefine = FieldDefine.DIMENSION)
    private String workCenterType;

    @TableField(value = "production_basic_unit_id")
    @MetricsColumn(comment = "生产基本单元id", filedDefine = FieldDefine.DIMENSION)
    private String productionBasicUnitId;

    @TableField(value = "production_basic_unit_name")
    @MetricsColumn(comment = "生产基本单元名称", filedDefine = FieldDefine.DIMENSION)
    private String productionBasicUnitName;

    @TableField(value = "production_basic_unit_model_type")
    @MetricsColumn(comment = "生产基本单元类型", filedDefine = FieldDefine.DIMENSION)
    private String productionBasicUnitModelType;

    @MetricsColumn(comment = "物料编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_code")
    private String materialCode;

    @MetricsColumn(comment = "物料名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_name")
    private String materialName;

    @TableField(value = "craft_code")
    @MetricsColumn(comment = "工艺编码", filedDefine = FieldDefine.ATTACHMENT)
    private String craftCode;

    @TableField(value = "craft_name")
    @MetricsColumn(comment = "工艺名称", filedDefine = FieldDefine.ATTACHMENT)
    private String craftName;

    @TableField(value = "procedure_code")
    @MetricsColumn(comment = "工序编码", filedDefine = FieldDefine.ATTACHMENT)
    private String procedureCode;

    @TableField(value = "craft_procedure_name")
    @MetricsColumn(comment = "工序名称", filedDefine = FieldDefine.ATTACHMENT)
    private String craftProcedureName;

    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "完成数", remark = MetricsRemark.PRODUCE_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double produceQuantity;

    @TableField(value = "input_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "投入数", remark = MetricsRemark.INPUT_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double inputQuantity;

    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "不良数", remark = MetricsRemark.UNQUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double unqualifiedQuantity;

    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "不良项记录数", remark = MetricsRemark.UNQUALIFIED_RECORD_ITEM_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double unqualifiedRecordItemQuantity;

    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "直通数", remark = MetricsRemark.DIRECT_ACCESS_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double directAccessQuantity;

    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "合格率", remark = MetricsRemark.QUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    private Double qualifiedRate;

    @TableField(value = "unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "不良率", remark = MetricsRemark.UNQUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    private Double unqualifiedRate;

    @TableField(value = "direct_access_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "直通率", remark = MetricsRemark.DIRECT_ACCESS_RATE, filedDefine = FieldDefine.TARGET)
    private Double directAccessRate;

    @TableField(value = "repair_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "维修数", remark = MetricsRemark.REPAIR_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double repairQuantity;

    @TableField(value = "repair_scrap_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "维修报废数", remark = MetricsRemark.REPAIR_SCRAP_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double repairScrapQuantity;

    @TableField(value = "repair_qualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "维修合格数", remark = MetricsRemark.REPAIR_QUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double repairQualifiedQuantity;

    @TableField(value = "alarm_count", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "告警发生次数", remark = MetricsRemark.ALARM_COUNT, filedDefine = FieldDefine.TARGET)
    private Integer alarmCount;

    @TableField(value = "inspection_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double inspectionQuantity;

    @TableField(value = "making_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double makingQuantity;

}
