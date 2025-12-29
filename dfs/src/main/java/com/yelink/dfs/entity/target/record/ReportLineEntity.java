package com.yelink.dfs.entity.target.record;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yelink.dfs.config.unit.WorkOrder2MaterialFormatter;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.reportline.ReportLineTypeEnum;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag
@TableName("dfs_report_line")
public class ReportLineEntity extends Model<ReportLineEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * report-报工 auto-自动记录
     */
    @Schema(description = "report-报工  auto-自动记录")
    @TableField(value = "type")
    private String type;

    /**
     * 上报方式名称
     */
    @Schema(description = "上报方式名称")
    @TableField(exist = false)
    private String typeName;

    /**
     * 生产基本单元-产线id
     */
    @Schema(description = "产线id")
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 产线code
     */
    @Schema(description = "产线编码")
    @TableField(exist = false)
    private String lineCode;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    @TableField(value = "line_name")
    private String lineName;

    /**
     * 生产基本单元-设备id
     */
    @Schema(description = "设备id")
    @TableField(value = "device_id")
    private Integer deviceId;

    @Schema(description = "设备名称")
    @TableField("device_name")
    private String deviceName;

    /**
     * 生产基本单元-班组id
     */
    @Schema(description = "班组id")
    @TableField(value = "team_id")
    private Integer teamId;

    @Schema(description = "班组名称")
    @TableField("team_name")
    private String teamName;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order")
    @UnitColumn(formatClass = WorkOrder2MaterialFormatter.class)
    private String workOrder;

    /**
     * 完成数量
     * <p>这个是最终的数量，审核后会将审核的值赋予，旧值放到 report_count 字段</p>
     */
    @Schema(description = "完成数量")
    // @LogTag(name = "完成数量")
    @OpLogField(name = "完成数量")
    @TableField(value = "finish_count")
    @UnitFormatColumn
    private Double finishCount;

    /**
     * 不合格数量
     * <p>这个是最终的数量，审核后会将审核的值赋予，旧值放到 report_unqualified 字段</p>
     */
    @Schema(description = "不合格数量")
    // @LogTag(name = "不良数量")
    @OpLogField(name = "不良数量")
    @TableField(value = "unqualified")
    @UnitFormatColumn
    private Double unqualified;

    /**
     * 账号
     */
    @Schema(description = "账号")
    @TableField(value = "user_name")
    private String userName;

    /**
     * 上报人姓名
     */
    @Schema(description = "上报人姓名")
    @TableField(value = "user_nickname")
    private String userNickname;

    /**
     * 报工日期
     */
    @Schema(description = "报工日期")
    // @LogTag(name = "报工日期")
    @OpLogField(name = "报工日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(value = "report_date")
    private Date reportDate;

    /**
     * 报工时间
     */
    @Schema(description = "报工开始时间")
    // @LogTag(name = "报工开始时间")
    @OpLogField(name = "报工开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "report_time")
    private Date reportTime;

    /**
     * 报工结束时间
     */
    @Schema(description = "报工结束时间")
    // @LogTag(name = "报工结束时间")
    @OpLogField(name = "报工结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "report_end_time")
    private Date reportEndTime;

    /**
     * 记录显示采集器采集数量的时间点
     */
/*    @Schema(description = "记录显示采集器采集数量的时间点")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "auto_count_record_time")
    private Date autoCountRecordTime;*/

    /**
     * 采集器采集数量(上个采集时间点到当前时间)
     */
    @Schema(description = "采集器采集数量")
    @TableField(value = "auto_count")
    private Double autoCount;

    @Schema(description = "采集器采集不合格数")
    @TableField(value = "auto_unqualified")
    private Double autoUnqualified;

    /**
     * 批次
     */
    @Schema(description = "批次")
    // @LogTag(name = "批次")
    @OpLogField(name = "批次")
    @TableField(value = "batch")
    private String batch;

    /**
     * 批次备注
     */
    @Schema(description = "批次备注")
    // @LogTag(name = "批次备注")
    @OpLogField(name = "批次备注")
    @TableField(value = "batch_remark")
    private String batchRemark;

    /**
     * 批次信息
     */
    @TableField(exist = false)
    private BarCodeEntity barCodeEntity;

    /**
     * 班次id
     */
    @Schema(description = "班次id")
    @TableField(value = "shift_id")
    private Integer shiftId;

    /**
     * 班次
     */
    @Schema(description = "班次")
    // @LogTag(name = "班次")
    @OpLogField(name = "班次")
    @TableField(value = "shift_type")
    private String shiftType;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 有效工时
     */
    @Schema(description = "有效工时")
    // @LogTag(name = "有效工时")
    @OpLogField(name = "有效工时")
    @TableField(value = "effective_hours")
    private Double effectiveHours;

    /**
     * dfs_report_count表主键
     */
    @TableField(value = "report_count_id")
    private Integer reportCountId;

    /**
     * 计数类型 0-普通次数 1-小计 2-汇总
     */
    @Schema(description = "计数类型 0-普通次数 1-小计 2-汇总")
    @TableField(exist = false)
    private Integer countType = 0;

    /**
     * 入库状态 0 -待入库 1- 已完成 2-等待中..
     */
    @Schema(description = "入库状态 0 -待入库 1- 已完成 2-等待中..")
    @TableField(value = "store_state")
    private Integer storeState;

    /**
     * 入库状态名称
     */
    @Schema(description = "入库状态名称")
    @TableField(exist = false)
    private String storeStateName;


    /**
     * 载具号
     */
    @Schema(description = "载具号")
    @TableField(value = "vehicle_code")
    private String vehicleCode;

    /**
     * （工单）操作员 多个逗号隔开
     */
    @Schema(description = "操作员")
    @TableField(value = "operator")
    private String operator;

    /**
     * （工单）操作员姓名 多个逗号隔开
     */
    @Schema(description = "操作员姓名")
    @TableField(value = "operator_name")
    private String operatorName;

    /**
     * 图片地址
     */
    @Schema(description = "图片地址")
    @TableField(exist = false)
    private String[] picUrls;

    /**
     * 不良描述
     */
    @Schema(description = "不良描述")
    @TableField(value = "defect_desc")
    private String defectDesc;

    /**
     * 本次报工计数器每日累加值
     */
    @Schema(description = "本次报工计数器每日累加值")
    @TableField(exist = false)
    private List<ReportDayCountEntity> reportDayCountList;


    /**
     * 人员数量
     */
    @Schema(description = "人员数量")
    @TableField(value = "crew_size")
    private Integer crewSize;


    /**
     * 损耗数量
     */
    @Schema(description = "损耗数量")
    @TableField(value = "loss_quantity")
    private Double lossQuantity;

    /**
     * 关联资源-设备id
     */
    @Schema(description = "关联资源-设备id")
    @TableField(value = "resource_device_id")
    private Integer resourceDeviceId;

    /**
     * 关联资源-设备编号
     */
    @Schema(description = "关联资源-设备编号")
    @TableField(value = "resource_device_code")
    private String resourceDeviceCode;


    /**
     * 关联资源-设备名称
     */
    @Schema(description = "关联资源-设备名称")
    @TableField(value = "resource_device_name")
    private String resourceDeviceName;


    @Schema(description = "关联资源-班组id")
    @TableField(value = "resource_team_id")
    private Integer resourceTeamId;

    /**
     * 关联资源-班组code
     */
    @Schema(description = "关联资源-班组编码")
    @TableField(value = "resource_team_code")
    private String resourceTeamCode;

    /**
     * 关联资源-班组名称
     */
    @Schema(description = "关联资源-班组名称")
    @TableField(value = "resource_team_name")
    private String resourceTeamName;

    /**
     * 关联资源-制造单元id
     */
    @Schema(description = "关联资源-制造单元id")
    @TableField(value = "resource_line_id")
    private Integer resourceLineId;

    /**
     * 关联资源-产线Code
     */
    @Schema(description = "关联资源-制造单元编码")
    @TableField(value = "resource_line_code")
    private String resourceLineCode;

    /**
     * 关联资源-产线名称
     */
    @Schema(description = "关联资源-产线名称")
    @TableField(value = "resource_line_name")
    private String resourceLineName;


    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 基本生产单元类型名称
     */
    @Schema(description = "基本生产单元类型名称")
    @TableField(value = "work_center_type_name")
    private String workCenterTypeName;

    /**
     * 关联资源类型名称
     */
    @Schema(description = "关联资源类型名称")
    @TableField(value = "resource_type_name")
    private String resourceTypeName;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    @TableField(value = "work_center_name")
    private String workCenterName;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 是否已打印
     */
    @Schema(description = "是否已打印")
    @TableField(value = "is_print")
    private Boolean isPrint;

    /**
     * 质量等级(多个按逗号分隔)
     */
    @Schema(description = "质量等级(多个按逗号分隔)")
    @TableField(value = "quality_level")
    private String qualityLevel;

    /**
     * 单重
     */
    @Schema(description = "单重")
    @TableField(value = "scale_factor")
    private Double scaleFactor;

    /**
     * 总重
     */
    @Schema(description = "总重")
    @TableField(value = "total_scale")
    private Double totalScale;

    /**
     * 完成数是否包含不良数
     */
    @Schema(description = "完成数是否包含不良数")
    @TableField(value = "is_include_defect")
    private Boolean isIncludeDefect;

    /**
     * 工装号列表
     */
    @Schema(description = "工装号列表")
    @TableField(exist = false)
    private List<String> processAssemblyList;
    // ----  扩展字段  ----

    @Schema(description = "报工扩展字段1")
    @TableField(value = "report_field_one")
    private String reportFieldOne;

    @Schema(description = "报工扩展字段2")
    @TableField(value = "report_field_two")
    private String reportFieldTwo;

    @Schema(description = "报工扩展字段3")
    @TableField(value = "report_field_three")
    private String reportFieldThree;

    @Schema(description = "报工扩展字段4")
    @TableField(value = "report_field_four")
    private String reportFieldFour;

    @Schema(description = "报工扩展字段5")
    @TableField(value = "report_field_five")
    private String reportFieldFive;

    /**
     * 工单上报类型：普通，委外
     */
    @Schema(description = "工单上报类型：普通，委外 common--正常报工  subcontract--委外报工")
    @TableField(value = "order_report_type")
    private String orderReportType;

    @TableField(exist = false)
    private String orderReportName;

    /**
     * 委外供应商
     */
    @Schema(description = "委外供应商编码")
    @TableField(value = "supplier_code")
    private String supplierCode;

    @Schema(description = "委外供应商名称")
    @TableField(exist = false)
    private String supplierName;

    @Schema(description = "工艺工序id")
    @TableField(exist = false)
    private Integer craftProcedureId;

    @Schema(description = "工单工序上报id")
    @TableField(value = "report_line_procedure_id")
    private Integer reportLineProcedureId;

    @TableField("work_center_type")
    private String workCenterType;

    @TableField("sku_id")
    private Integer skuId;
    @TableField(exist = false)
    private SkuEntity skuEntity;


    /**
     * 上报: 完成数（在审核后会将 finish_count 填进来）
     */
    @TableField("report_count")
    private Double reportCount;

    /**
     * 上报: 不良数（在审核后会将 unqualified 填进来）
     */
    @TableField("report_unqualified")
    private Double reportUnqualified;

    /**
     * 上报: 人员工时
     */
    public double getReportHumanHour() {
        if(this.reportTime == null || this.reportEndTime == null || this.reportEndTime.before(this.reportTime)) {
            return 0d;
        }
        return DateUtil.getDifferenceHour(this.reportTime, this.reportEndTime, 2);
    }

    public Double getReportCount() {
        return hasAudit()? reportCount : finishCount;
    }

    public Double getReportUnqualified() {
        return hasAudit()? reportUnqualified : unqualified;
    }

    /**
     *  最终取值的人员工时
     */
    public Double getHumanHour() {
        return hasAudit()? auditHumanHour : getReportHumanHour();
    }

    /**
     * 审核：完成数
     */
    public Double getAuditCount() {
        return hasAudit()? finishCount : null;
    }
    /**
     * 审核：不良数
     */
    public Double getAuditUnqualified() {
        return hasAudit()? unqualified : null;
    }

    /**
     * 审核: 人员工时
     */
    @TableField("audit_human_hour")
    private Double auditHumanHour;

    /**
     * 审核人
     */
    @TableField("auditor")
    private String auditor;
    @TableField(exist = false)
    private String auditorName;

    @Schema(description = "审核时间")
    @TableField("audit_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date auditTime;


    @TableField(exist = false)
    @JsonIgnore
    private Boolean updateCount;
    @TableField(exist = false)
    @JsonIgnore
    private Boolean updateUnqualified;
    /**
     * 是否内部操作
     */
    @TableField(exist = false)
    private Boolean isInner;

    /**
     * 标准单重
     */
    @TableField(exist = false)
    private Double standardScaleFactor;

    /**
     * 制造单元模型名称
     */
    @Schema(description = "制造单元模型名称")
    @TableField(exist = false)
    private String lineModelName;

    /**
     * 工单
     */
    @Schema(description = "工单")
    @TableField(exist = false)
    private WorkOrderEntity workOrderEntity;

    @Schema(description = "报工扩展字段1自定义名称")
    @TableField(exist = false)
    private String reportFieldOneName;
    @Schema(description = "报工扩展字段2自定义名称")
    @TableField(exist = false)
    private String reportFieldTwoName;
    @Schema(description = "报工扩展字段3自定义名称")
    @TableField(exist = false)
    private String reportFieldThreeName;
    @Schema(description = "报工扩展字段4自定义名称")
    @TableField(exist = false)
    private String reportFieldFourName;
    @Schema(description = "报工扩展字段5自定义名称")
    @TableField(exist = false)
    private String reportFieldFiveName;

    /**
     * 单件理论工时
     */
    @Schema(description = "单件理论工时")
    @TableField(exist = false)
    private Double theoryHour;
    /**
     * 产出理论工时
     */
    @Schema(description = "产出理论工时")
    @TableField(exist = false)
    private Double produceTheoryHour;
    public Boolean getInner() {
        return Optional.ofNullable(isInner).orElse(true);
    }

    @TableField(exist = false)
    private Integer operatorCount;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public boolean hasAudit() {
        return this.auditTime != null;
    }
    public boolean isManual() {
        return ReportLineTypeEnum.REPORT.getCode().equals(this.type);
    }

    public Integer getProductionBasicUnitId() {
        WorkCenterTypeEnum workCenterTypeEnum = WorkCenterTypeEnum.getByCode(workCenterType);
        if(workCenterTypeEnum == null) {
            return null;
        }
        switch (workCenterTypeEnum) {
            case LINE:
                return lineId;
            case DEVICE:
                return deviceId;
            case TEAM:
                return teamId;
            default:
                return null;
        }
    }
    public String getProductionBasicUnitName() {
        WorkCenterTypeEnum workCenterTypeEnum = WorkCenterTypeEnum.getByCode(workCenterType);
        if(workCenterTypeEnum == null) {
            return null;
        }
        switch (workCenterTypeEnum) {
            case LINE:
                return lineName;
            case DEVICE:
                return deviceName;
            case TEAM:
                return teamName;
            default:
                return null;
        }
    }

    public String basicUnitDayCountUniCode() {
        return this.workOrder
                + Constant.UNDERLINE + this.workCenterType
                + Constant.UNDERLINE + this.getProductionBasicUnitId()
                + Constant.UNDERLINE + DateUtil.dateStr(this.reportDate)
                ;
    }



    // ------- 关联资源 -------

    public String getRelevanceType() {
        return WorkCenterTypeEnum.getCodeByName(resourceTypeName);
    }
    public Integer getRelevanceUnitId() {
        WorkCenterTypeEnum relevanceType = WorkCenterTypeEnum.getByName(resourceTypeName);
        if(relevanceType == null) {
            return null;
        }
        switch (relevanceType) {
            case LINE:
                return resourceLineId;
            case DEVICE:
                return resourceDeviceId;
            case TEAM:
                return resourceTeamId;
            default:
                return null;
        }
    }
    public String getRelevanceUnitName() {
        WorkCenterTypeEnum relevanceType = WorkCenterTypeEnum.getByName(resourceTypeName);
        if(relevanceType == null) {
            return null;
        }
        switch (relevanceType) {
            case LINE:
                return resourceLineName;
            case DEVICE:
                return resourceDeviceName;
            case TEAM:
                return resourceTeamName;
            default:
                return null;
        }
    }
    public String getRelevanceUnitDayCountUniCode() {
        String relevanceType = this.getRelevanceType();
        Integer relevanceUnitId = this.getRelevanceUnitId();
        if(StrUtil.isBlank(relevanceType) || relevanceUnitId == null) {
            return null;
        }
        return this.workOrder
                + Constant.UNDERLINE + relevanceType
                + Constant.UNDERLINE + relevanceUnitId
                + Constant.UNDERLINE + DateUtil.dateStr(this.reportDate)
                ;
    }

    public String buildSkuSummary() {
        Integer skuInfo = skuId == null? Constants.SKU_ID_DEFAULT_VAL : skuId;
        return workOrder + Constant.UNDERLINE + skuInfo;
    }

    public String buildBarCodeSkuSummary() {
        Integer skuInfo = skuId == null? Constants.SKU_ID_DEFAULT_VAL : skuId;
        String barCode = StrUtil.isBlank(batch) ? Constants.NULL_STR : batch;
        return workOrder + Constant.UNDERLINE + skuInfo + Constant.UNDERLINE + barCode;
    }
    public String buildBarCode() {
        return StrUtil.isBlank(batch) ? Constants.NULL_STR : batch;
    }

    public double getDurationH() {
        if(this.reportDate == null || this.reportEndTime == null) {
            return 0;
        }
        return NullableDouble.of(this.reportEndTime.getTime() - this.reportTime.getTime()).div(1000 * 60 * 60).scale(2).cal(0);
    }

}
