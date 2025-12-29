package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.metrics.config.MetricsRemark;
import com.yelink.metrics.api.dto.common.BaseMaterialEntity;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import com.yelink.metrics.core.constant.enums.TimeDimension;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 生产工单每10min内的统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ToString
//转到metric项目
//@MetricsInfo(comment = "生产十分钟汇总-按工单", modelCode = "workOrderTarget", targetName = "workOrder10min", methodName = "workOrder10min")
@TableName(value = "dfs_metrics_work_order_10min", schema = "dfs_metrics")
public class MetricsWorkOrder10minEntity extends BaseMaterialEntity {
    // ------------以下为粒度------------
    /**
     * 工单
     */
    @TableField(value = "work_order_number")
    @MetricsColumn(comment = "工单号", filedDefine = FieldDefine.DIMENSION)
    private String workOrderNumber;

    /**
     * 记录时间(取整10分)
     */
    @TableField(value = "record_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "记录时间", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.HOUR_DOWN)
    private Date recordTime;
    /**
     * 覆盖父类
     */
    @TableField(exist = false)
    private String uniCode;

    // ------------以下为指标------------

    /**
     * 产出数量
     */
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "完成数", remark = MetricsRemark.PRODUCE_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double produceQuantity;

    /**
     * 不良数量
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "不良数", remark = MetricsRemark.UNQUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double unqualifiedQuantity;

    /**
     * 投入数量
     */
    @TableField(value = "input_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "投入数", remark = MetricsRemark.INPUT_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double inputQuantity;
    /**
     * 不良项记录数量: 流水码不去重
     */
    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "不良项数", remark = MetricsRemark.UNQUALIFIED_RECORD_ITEM_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double unqualifiedRecordItemQuantity;

    /**
     * 直通数 = 流水码标记为产出的 - (维修记录在此批流水码中且去重)
     */
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "直通数", remark = MetricsRemark.DIRECT_ACCESS_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double directAccessQuantity;


    @TableField(value = "repair_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "维修数", remark = MetricsRemark.REPAIR_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double repairQuantity;

    @TableField(value = "direct_access_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "直通率", remark = MetricsRemark.DIRECT_ACCESS_RATE, filedDefine = FieldDefine.TARGET)
    private Double directAccessRate;

    @TableField(value = "alarm_count", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "告警发生次数", remark = MetricsRemark.ALARM_COUNT, filedDefine = FieldDefine.TARGET)
    private Integer alarmCount;


    // ---------------- v3.25
    /**
     * 合格率
     */
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "合格率", remark = MetricsRemark.QUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    private Double qualifiedRate;
    /**
     * 不良率
     */
    @TableField(value = "unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "不良率", remark = MetricsRemark.UNQUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    private Double unqualifiedRate;
    /**
     * 维修报废数
     */
    @TableField(value = "repair_scrap_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "维修报废数", remark = MetricsRemark.REPAIR_SCRAP_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double repairScrapQuantity;
    /**
     * 维修合格数
     */
    @TableField(value = "repair_qualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "维修合格数", remark = MetricsRemark.REPAIR_QUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double repairQualifiedQuantity;

    //
    /**
     * 标准产能, 单位：pcs/时
     */
    @TableField(value = "capacity", updateStrategy = FieldStrategy.ALWAYS)
    private Double capacity;
    /**
     * 标准人效, 单位：pcs/(人*时)
     */
    @TableField(value = "capacity_per", updateStrategy = FieldStrategy.ALWAYS)
    private Double capacityPer;
    /**
     * --0--
     * 单件标准工时, 单位：时
     */
    @TableField(value = "theory_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double theoryHour;
    /**
     * 人均单件标准工时, 单位：(人*时)
     */
    @TableField(value = "theory_hour_per", updateStrategy = FieldStrategy.ALWAYS)
    private Double theoryHourPer;
    /**
     * --0--
     * 产出标准工时, 单位：时
     */
    @TableField(value = "product_hour",  updateStrategy = FieldStrategy.ALWAYS)
    private Double productHour;
    /**
     * 人均产出标准工时, 单位：(人*时)
     */
    @TableField(value = "product_hour_per", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "人均产出标准工时", remark = MetricsRemark.PRODUCT_HOUR_PER, filedDefine = FieldDefine.TARGET)
    private Double productHourPer;

    @TableField(value = "human_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double humanWorkingHour;
    /**
     * 设备投入工时
     */
    @TableField(value = "device_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double deviceWorkingHour;
    /**
     * 产线投入工时
     */
    @TableField(value = "line_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double lineWorkingHour;
    /**
     * 班组投入工时
     */
    @TableField(value = "team_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double teamWorkingHour;

    /**
     * --0--
     * 人员生产效率
     */
    @TableField(value = "human_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double humanEfficiencyRate;

    /**
     * 设备生产效率
     */
    @TableField(value = "device_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double deviceEfficiencyRate;
    /**
     * 产线生产效率
     */
    @TableField(value = "line_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double lineEfficiencyRate;

    /**
     * 班组生产效率
     */
    @TableField(value = "team_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double teamEfficiencyRate;












    // 以下为维度、附属信息
    @TableField(value = "material_code")
    @MetricsColumn(comment = "物料编码", filedDefine = FieldDefine.DIMENSION)
    private String materialCode;

    /**
     * 工作中心类型
     */
    @TableField(value = "work_center_type")
    @MetricsColumn(comment = "生产资源类型", filedDefine = FieldDefine.DIMENSION)
    private String workCenterType;

    /**
     * 生产基本单元id
     */
    @TableField(value = "production_basic_unit_id")
    @MetricsColumn(comment = "生产基本单元id")
    private String productionBasicUnitId;

    /**
     * 生产基本单元名称
     */
    @TableField(value = "production_basic_unit_name")
    @MetricsColumn(comment = "生产基本单元名称", filedDefine = FieldDefine.DIMENSION)
    private String productionBasicUnitName;



    // ---------------- v3.22

    @TableField(value = "work_center_id")
    @MetricsColumn(comment = "工作中心id")
    private Integer workCenterId;

    @TableField(value = "work_center_name")
    @MetricsColumn(comment = "工作中心名称", filedDefine = FieldDefine.DIMENSION)
    private String workCenterName;

    @TableField(value = "sale_order_number")
    @MetricsColumn(comment = "销售订单号")
    private String saleOrderNumber;

    @TableField(value = "product_order_number")
    @MetricsColumn(comment = "生产订单号")
    private String productOrderNumber;

    @TableField(value = "a_name")
    @MetricsColumn(comment = "厂区名称", filedDefine = FieldDefine.DIMENSION)
    private String aName;

    @TableField(value = "business_unit_name")
    @MetricsColumn(comment = "业务单元名称", filedDefine = FieldDefine.DIMENSION)
    private String businessUnitName;

    @TableField(value = "production_basic_unit_model_type")
    @MetricsColumn(comment = "生产基本单元类型", filedDefine = FieldDefine.DIMENSION)
    private String productionBasicUnitModelType;

    @TableField(value = "gid")
    @MetricsColumn(comment = "车间id")
    private Integer gid;

    @TableField(value = "gname")
    @MetricsColumn(comment = "车间名称", filedDefine = FieldDefine.DIMENSION)
    private String gname;

    @TableField(value = "craft_code")
    @MetricsColumn(comment = "工艺编码", filedDefine = FieldDefine.DIMENSION)
    private String craftCode;

    @TableField(value = "craft_name")
    @MetricsColumn(comment = "工艺名称", filedDefine = FieldDefine.DIMENSION)
    private String craftName;

    @TableField(value = "craft_procedure_name")
    @MetricsColumn(comment = "工序名称", remark = "多个按','分隔", filedDefine = FieldDefine.ATTACHMENT)
    private String craftProcedureName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "start_date")
    private Date startDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "end_date")
    private Date endDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "actual_start_date")
    private Date actualStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "actual_end_date")
    private Date actualEndDate;

}
