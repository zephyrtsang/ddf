package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.barcode.BarCodeEntity;
import com.yelink.dfscommon.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@LogTag
public class ReportLineEntity {

    /**
     * Id
     */
    @Schema(description = "Id")
    private Integer id;

    /**
     * report-报工 auto-自动记录
     */
    @Schema(description = "report-报工  auto-自动记录")
    private String type;

    /**
     * 产线id
     */
    @Schema(description = "产线id")
    private Integer lineId;
    /**
     * 产线code
     */
    @Schema(description = "产线编码")
    private String lineCode;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    private String lineName;

    /**
     * 生产基本单元-设备id
     */
    @Schema(description = "设备id")
    private Integer deviceId;

    @Schema(description = "设备名称")
    private String deviceName;

    /**
     * 生产基本单元-班组id
     */
    @Schema(description = "班组id")
    private Integer teamId;

    @Schema(description = "班组名称")
    private String teamName;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrder;

    /**
     * 完成数量
     */
    @Schema(description = "完成数量")
    private Double finishCount;

    /**
     * 不合格数量
     */
    @Schema(description = "不合格数量")
    private Double unqualified;

    /**
     * 账号
     */
    @Schema(description = "账号")
    private String userName;

    /**
     * 上报人姓名
     */
    @Schema(description = "上报人姓名")
    private String userNickname;

    /**
     * 报工日期
     */
    @Schema(description = "报工日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date reportDate;

    /**
     * 报工时间
     */
    @Schema(description = "报工时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    /**
     * 报工结束时间
     */
    @Schema(description = "报工结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportEndTime;

    /**
     * 采集器采集数量(上个采集时间点到当前时间)
     */
    @Schema(description = "采集器采集数量")
    private Double autoCount;

    @Schema(description = "采集器采集不合格数")
    private Double autoUnqualified;

    /**
     * 批次
     */
    @Schema(description = "批次")
    private String batch;

    /**
     * 批次备注
     */
    @Schema(description = "批次备注")
    private String batchRemark;

    /**
     * 批次信息
     */
    private BarCodeEntity barCodeEntity;

    /**
     * 班次id
     */
    @Schema(description = "班次id")
    private Integer shiftId;

    /**
     * 班次
     */
    @Schema(description = "班次")
    private String shiftType;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 有效工时
     */
    @Schema(description = "有效工时")
    private Double effectiveHours;

    /**
     * 入库状态 0 -待入库 1- 已完成 2-等待中..
     */
    @Schema(description = "入库状态 0 -待入库 1- 已完成 2-等待中..")
    private Integer storeState;

    /**
     * 载具号
     */
    @Schema(description = "载具号")
    private String vehicleCode;

    /**
     * 操作员
     */
    @Schema(description = "操作员")
    private String operator;

    /**
     * 操作员姓名
     */
    @Schema(description = "操作员姓名")
    private String operatorName;

    /**
     * 图片地址
     */
    @Schema(description = "不良图片地址")
    private String[] picUrls;

    /**
     * 不良描述
     */
    @Schema(description = "不良描述")
    private String defectDesc;


    /**
     * 人员数量
     */
    @Schema(description = "人员数量")
    private Integer crewSize;

    /**
     * 损耗数量
     */
    @Schema(description = "损耗数量")
    private Double lossQuantity;

    /**
     * 关联资源-设备编号
     */
    @Schema(description = "关联资源-设备编号")
    private String deviceCode;

    /**
     * 关联资源-设备编号
     */
    @Schema(description = "关联资源-设备编号")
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
    @Schema(description = "班组code")
    private String resourceTeamCode;

    /**
     * 关联资源-班组名称
     */
    @Schema(description = "关联资源-班组名称")
    private String resourceTeamName;

    /**
     * 关联资源-产线Code
     */
    @Schema(description = "制造单元Code")
    private String resourceLineCode;

    /**
     * 关联资源-产线名称
     */
    @Schema(description = "关联资源-产线名称")
    private String resourceLineName;

    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    private Integer workCenterId;

    /**
     * 基本生产单元类型名称
     */
    @Schema(description = "基本生产单元类型名称")
    private String workCenterTypeName;

    /**
     * 关联资源类型名称
     */
    @Schema(description = "关联资源类型名称")
    private String resourceTypeName;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterName;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    private String customerName;

    /**
     * 质量等级
     */
    private String qualityLevel;


    /**
     * 单重
     */
    private Double scaleFactor;
    /**
     * 总重
     */
    private Double totalScale;

    /**
     * 完成数是否包含不良数
     */
    @Schema(description = "完成数是否包含不良数")
    private Boolean isIncludeDefect;

    /**
     * 工装号列表
     */
    @Schema(description = "工装号列表")
    private List<String> processAssemblyList;

    private Object reportFieldOne;

    private Object reportFieldTwo;

    private Object reportFieldThree;

    private Object reportFieldFour;

    private Object reportFieldFive;

    /**
     * 工单上报类型：普通，委外
     */
    @Schema(description = "工单上报类型：普通，委外 common--正常报工  subcontract--委外报工")
    private String orderReportType;

    private String orderReportName;

    /**
     * 委外供应商
     */
    @Schema(description = "委外供应商编码")
    @TableField(value = "supplier_code")
    private String supplierCode;

    @Schema(description = "委外供应商名称")
    private String supplierName;

    @Schema(description = "工艺工序id")
    private Integer craftProcedureId;

    @Schema(description = "工单工序上报id")
    @TableField(value = "report_line_procedure_id")
    private Integer reportLineProcedureId;

    @TableField("work_center_type")
    private String workCenterType;

    private Integer skuId;
    @TableField(exist = false)
    private Boolean isInner;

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

}
