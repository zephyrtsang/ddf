package com.yelink.dfs.open.v2.order.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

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
public class ReportLineDTO {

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
    private String workOrder;

    /**
     * 完成数量
     */
    @Schema(description = "完成数量")
    // @LogTag(name = "完成数量")
    @OpLogField(name = "完成数量")
    @TableField(value = "finish_count")
    private Double finishCount;

    /**
     * 不合格数量
     */
    @Schema(description = "不合格数量")
    // @LogTag(name = "不良数量")
    @OpLogField(name = "不良数量")
    @TableField(value = "unqualified")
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
    @Schema(description = "报工时间")
    // @LogTag(name = "报工时间")
    @OpLogField(name = "报工时间")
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
     * 采集器采集数量(上个采集时间点到当前时间)
     */
    @Schema(description = "采集器采集数量")
    @TableField(value = "auto_count")
    private Double autoCount;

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
     * 关联资源-设备编号
     */
    @Schema(description = "关联资源-设备编号")
    @TableField(value = "device_code")
    private String deviceCode;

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

    @Schema(description = "生产基本单元类型")
    private String workCenterType;

    @Schema(description = "生产基本单元id")
    private Integer productionBasicUnitId;

    @Schema(description = "生产基本单元名称")
    private String productionBasicUnitName;

    @Schema(description = "关联资源编码（班组编码/设备编码/制造单元编码）")
    private String resourceCode;

    @Schema(description = "关联资源名称（班组名称/设备名称/制造单元名称）")
    private String resourceName;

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

    public String getResourceCode() {
        WorkCenterTypeEnum relevanceType = WorkCenterTypeEnum.getByName(resourceTypeName);
        if(relevanceType == null) {
            return null;
        }
        switch (relevanceType) {
            case LINE:
                return resourceLineCode;
            case DEVICE:
                return resourceDeviceCode;
            case TEAM:
                return resourceTeamCode;
            default:
                return null;
        }
    }

    public String getResourceName() {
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

}
