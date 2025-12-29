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
 * 生产十分钟汇总-工单多工序按工序
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
//转到metric项目
//@MetricsInfo(comment = "生产十分钟汇总-按工序", modelCode = "workOrderTarget", diyUniCode = true)
@TableName(value = "dfs_metrics_work_order_procedure_10min", schema = "dfs_metrics")
public class MetricsWorkOrderProcedure10minEntity extends BaseMaterialEntity {


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "记录时间", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.HOUR_DOWN)
    @TableField(value = "record_time")
    @MetricsUniCode
    private Date recordTime;

    @MetricsColumn(comment = "生产工单号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_order_number")
    @MetricsUniCode
    private String workOrderNumber;

    @MetricsColumn(comment = "工艺工序id", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "craft_procedure_id")
    @MetricsUniCode
    private Integer craftProcedureId;


    // ----

    @MetricsColumn(comment = "销售订单号")
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    @MetricsColumn(comment = "生产订单号")
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    @MetricsColumn(comment = "物料编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_code")
    private String materialCode;

    @MetricsColumn(comment = "物料名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_name")
    private String materialName;

    @MetricsColumn(comment = "厂区名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "a_name")
    private String aName;

    @MetricsColumn(comment = "业务单元名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "business_unit_name")
    private String businessUnitName;

    @MetricsColumn(comment = "生产资源类型", remark = "工作中心类型", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_type")
    private String workCenterType;

    @MetricsColumn(comment = "工作中心id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    @MetricsColumn(comment = "工作中心名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_name")
    private String workCenterName;

    @MetricsColumn(comment = "生产基本单元名称", filedDefine = FieldDefine.ATTACHMENT, remark = "多个按','分隔")
    @TableField(value = "production_basic_unit_name")
    private String productionBasicUnitName;

    @MetricsColumn(comment = "生产基本单元类型", filedDefine = FieldDefine.ATTACHMENT, remark = "模型的类型，多个按','分隔")
    @TableField(value = "production_basic_unit_model_type")
    private String productionBasicUnitModelType;

    @MetricsColumn(comment = "车间id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "gid")
    private Integer gid;

    @MetricsColumn(comment = "车间名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "gname")
    private String gname;

    @MetricsColumn(comment = "工艺名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "craft_name")
    private String craftName;

    @MetricsColumn(comment = "工序名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "craft_procedure_name")
    private String craftProcedureName;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "计划开始时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "start_date")
    private Date startDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "计划完成时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "end_date")
    private Date endDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "实际开始时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "actual_start_date")
    private Date actualStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "实际完成时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "actual_end_date")
    private Date actualEndDate;



    // ---------指标分界线---------

    @MetricsColumn(comment = "工序完成数", remark = """
            情况1：工序报工数；
            情况2：工序过站数（单工序多工位时求和）
            根据优先级：情况1>情况2
            """, filedDefine = FieldDefine.TARGET)
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double produceQuantity;

    @MetricsColumn(comment = "不良数", remark = MetricsRemark.UNQUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;

    @MetricsColumn(comment = "合格率", remark = MetricsRemark.QUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;

    @MetricsColumn(comment = "不良率", remark = MetricsRemark.UNQUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRate;


    // ---产能工时
    /**
     * 标准产能, 单位：pcs/时
     */
    @MetricsColumn(comment = "标准产能", remark = "单位：pcs/时", filedDefine = FieldDefine.TARGET)
    @TableField(value = "capacity", updateStrategy = FieldStrategy.ALWAYS)
    private Double capacity;
    /**
     * 标准人效, 单位：pcs/(人*时)
     */
    @MetricsColumn(comment = "标准人效", remark = "单位：pcs/(人*时)", filedDefine = FieldDefine.TARGET)
    @TableField(value = "capacity_per", updateStrategy = FieldStrategy.ALWAYS)
    private Double capacityPer;
    /**
     * 单件标准工时, 单位：时
     */
    @MetricsColumn(comment = "单件标准工时", remark = MetricsRemark.THEORY_HOUR, filedDefine = FieldDefine.TARGET)
    @TableField(value = "theory_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double theoryHour;
    /**
     * 人均单件标准工时, 单位：(人*时)
     */
    @MetricsColumn(comment = "人均单件标准工时", remark = MetricsRemark.THEORY_HOUR_PER, filedDefine = FieldDefine.TARGET)
    @TableField(value = "theory_hour_per", updateStrategy = FieldStrategy.ALWAYS)
    private Double theoryHourPer;

    /**
     * 产出标准工时, 单位：时
     */
    @MetricsColumn(comment = "产出标准工时", remark = MetricsRemark.PRODUCT_HOUR, filedDefine = FieldDefine.TARGET)
    @TableField(value = "product_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double productHour;
    /**
     * 人均产出标准工时, 单位：(人*时)
     */
    @MetricsColumn(comment = "人均产出标准工时", remark = MetricsRemark.PRODUCT_HOUR_PER, filedDefine = FieldDefine.TARGET)
    @TableField(value = "product_hour_per", updateStrategy = FieldStrategy.ALWAYS)
    private Double productHourPer;

}
