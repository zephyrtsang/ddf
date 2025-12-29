package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.constant.reportline.OrderReportTypeEnum;
import com.yelink.dfs.constant.reportline.ReportLineTypeEnum;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.FieldPathOverride;
import com.yelink.filter.orm.annotations.FieldPathOverrides;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;

import java.util.Date;

/**
 * ReportLine 查询模型类
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@FieldPathOverrides({
        @FieldPathOverride(
                fieldCode = "state",
                fieldPath = "workOrderModel.state",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "materialCode",
                fieldPath = "workOrderModel.materialCode",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "lineModelName",
                fieldPath = "workOrderModel.line.modelId",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "orderNumber",
                fieldPath = "workOrderModel.productOrderNumber",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "standard",
                fieldPath = "workOrderModel.material.standard",
                moduleCode = "materialBaseField"
        )
})
@OrmTable(name = "dfs_report_line", alias = "rl", modelName = QueryConstants.ModelNames.WORK_ORDER_REPORT)
@NameSearch(
        searchFields = {"work_order","operator_name"},
        displayNameTemplate = "{work_order} <-> {operator_name}",
        enableCache = true,
        cacheExpiry = 600
)
@FieldConfigMapping(fullPathCode = "workOrderReport.list")
public class ReportLineQueryModel {

    /**
     * Id
     */
    @OrmField(type = FieldType.INTEGER, column = "id", string = "ID", searchable = true, sortable = true, primaryKey = true)
    private Integer id;

    /**
     * report-报工 auto-自动记录
     */
    @Selection(enumClass = ReportLineTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "type", string = "上报方式", searchable = true, sortable = true)
    private String type;

    /**
     * 生产基本单元-制造单元id
     */
    @OrmField(type = FieldType.INTEGER, column = "line_id", string = "制造单元ID", searchable = true, sortable = true)
    private Integer lineId;

    @OrmField(type = FieldType.MANY2ONE, string = "制造单元", searchable = true, sortable = false)
    @Many2One(joinCondition = "line_id=production_line_id")
    @SearchViewField
    @FieldConfigMapping(fieldCode = "lineName")
    private LineQueryModel line;

    /**
     * 生产基本单元-设备id
     */
    @OrmField(type = FieldType.INTEGER, column = "device_id", string = "设备ID", searchable = true, sortable = true)
    private Integer deviceId;

    @OrmField(type = FieldType.MANY2ONE, string = "设备", searchable = true, sortable = false)
    @Many2One(joinCondition = "device_id=device_id")
    @FieldConfigMapping(fieldCode = "deviceName")
    private DeviceQueryModel device;

    /**
     * 生产基本单元-班组id
     */
    @OrmField(type = FieldType.INTEGER, column = "team_id", string = "班组ID", searchable = true, sortable = true)
    private Integer teamId;

    @OrmField(type = FieldType.MANY2ONE, string = "班组", searchable = true, sortable = false)
    @Many2One(joinCondition = "team_id=id")
    @SearchViewField
    @FieldConfigMapping(fieldCode = "teamName")
    private TeamQueryModel team;

    /**
     * 工单号
     */
    @OrmField(type = FieldType.CHAR, column = "work_order", string = "工单号", searchable = true, sortable = true)
    @SearchViewField
    private String workOrderNumber;

    /**
     * 完成数量
     */
    @OrmField(type = FieldType.FLOAT, column = "finish_count", string = "完成数量", searchable = true, sortable = true)
    private Double finishCount;

    /**
     * 不合格数量
     */
    @OrmField(type = FieldType.FLOAT, column = "unqualified", string = "不合格数量", searchable = true, sortable = true)
    private Double unqualified;

    /**
     * 账号
     */
    @OrmField(type = FieldType.CHAR, column = "user_name", string = "账号", searchable = true, sortable = true)
    private String userName;

    /**
     * 上报人姓名
     */
    @OrmField(type = FieldType.CHAR, column = "user_nickname", string = "上报人姓名", searchable = true, sortable = true)
    @SearchViewField
    private String userNickname;

    /**
     * 报工日期
     */
    @OrmField(type = FieldType.DATE, column = "report_date", string = "报工日期", searchable = true, sortable = true)
    private Date reportDate;

    /**
     * 报工时间
     */
    @OrmField(type = FieldType.DATETIME, column = "report_time", string = "报工开始时间", searchable = true, sortable = true)
    private Date reportTime;

    /**
     * 报工结束时间
     */
    @OrmField(type = FieldType.DATETIME, column = "report_end_time", string = "报工结束时间", searchable = true, sortable = true)
    private Date reportEndTime;

    /**
     * 采集器采集数量
     */
    @OrmField(type = FieldType.FLOAT, column = "auto_count", string = "采集器采集数量", searchable = true, sortable = true)
    private Double autoCount;

    /**
     * 采集器采集不合格数
     */
    @OrmField(type = FieldType.FLOAT, column = "auto_unqualified", string = "采集器采集不合格数", searchable = true, sortable = true)
    private Double autoUnqualified;

    /**
     * 批次
     */
    @OrmField(type = FieldType.CHAR, column = "batch", string = "批次", searchable = true, sortable = true)
    private String batch;

    /**
     * 批次备注
     */
    @OrmField(type = FieldType.CHAR, column = "batch_remark", string = "批次备注", searchable = true, sortable = true)
    private String batchRemark;

    /**
     * 班次id
     */
    @OrmField(type = FieldType.INTEGER, column = "shift_id", string = "班次ID", searchable = true, sortable = true)
    private Integer shiftId;

    /**
     * 班次
     */
    @OrmField(type = FieldType.CHAR, column = "shift_type", string = "班次", searchable = true, sortable = true)
    private String shiftType;

    /**
     * 创建时间
     */
    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    @SearchViewField
    private Date createTime;

    /**
     * 更新时间
     */
    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "更新时间", searchable = true, sortable = true)
    private Date updateTime;

    /**
     * 有效工时
     */
    @OrmField(type = FieldType.FLOAT, column = "effective_hours", string = "有效工时", searchable = true, sortable = true)
    private Double effectiveHours;

    /**
     * dfs_report_count表主键
     */
    @OrmField(type = FieldType.INTEGER, column = "report_count_id", string = "报工计数ID", searchable = true, sortable = true)
    private Integer reportCountId;

    /**
     * 入库状态 0 -待入库 1- 已完成 2-等待中..
     */
    @Selection(options = {
        @Selection.Option(value = "0", label = "待入库"),
        @Selection.Option(value = "1", label = "已完成"),
        @Selection.Option(value = "2", label = "等待中")
    })
    @OrmField(type = FieldType.SELECTION, column = "store_state", string = "入库状态", searchable = true, sortable = true)
    private Integer storeState;

    /**
     * 载具号
     */
    @OrmField(type = FieldType.CHAR, column = "vehicle_code", string = "载具号", searchable = true, sortable = true)
    private String vehicleCode;

    /**
     * （工单）操作员 多个逗号隔开
     */
    @OrmField(type = FieldType.CHAR, column = "operator", string = "操作员账号", searchable = true, sortable = true)
    @FieldConfigMapping(enabled = false)
    private String operator;

    /**
     * （工单）操作员姓名 多个逗号隔开
     */
    @OrmField(type = FieldType.CHAR, column = "operator_name", string = "操作员姓名", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "operator")
    private String operatorName;

    /**
     * 不良描述
     */
    @OrmField(type = FieldType.TEXT, column = "defect_desc", string = "不良描述", searchable = true, sortable = false)
    private String defectDesc;

    /**
     * 人员数量
     */
    @OrmField(type = FieldType.INTEGER, column = "crew_size", string = "人员数量", searchable = true, sortable = true)
    private Integer crewSize;

    /**
     * 损耗数量
     */
    @OrmField(type = FieldType.FLOAT, column = "loss_quantity", string = "损耗数量", searchable = true, sortable = true)
    private Double lossQuantity;

    /**
     * 关联资源-设备id
     */
    @OrmField(type = FieldType.INTEGER, column = "resource_device_id", string = "关联资源-设备ID", searchable = true, sortable = true)
    private Integer resourceDeviceId;

    /**
     * 关联资源-设备编号
     */
    @OrmField(type = FieldType.CHAR, column = "resource_device_code", string = "关联资源-设备编号", searchable = true, sortable = true)
    private String resourceDeviceCode;

    /**
     * 关联资源-设备名称
     */
    @OrmField(type = FieldType.CHAR, column = "resource_device_name", string = "关联资源-设备名称", searchable = true, sortable = true)
    private String resourceDeviceName;

    /**
     * 关联资源-班组id
     */
    @OrmField(type = FieldType.INTEGER, column = "resource_team_id", string = "关联资源-班组ID", searchable = true, sortable = true)
    private Integer resourceTeamId;

    /**
     * 关联资源-班组code
     */
    @OrmField(type = FieldType.CHAR, column = "resource_team_code", string = "关联资源-班组编码", searchable = true, sortable = true)
    private String resourceTeamCode;

    /**
     * 关联资源-班组名称
     */
    @OrmField(type = FieldType.CHAR, column = "resource_team_name", string = "关联资源-班组名称", searchable = true, sortable = true)
    private String resourceTeamName;

    /**
     * 关联资源-制造单元id
     */
    @OrmField(type = FieldType.INTEGER, column = "resource_line_id", string = "关联资源-制造单元ID", searchable = true, sortable = true)
    private Integer resourceLineId;

    /**
     * 关联资源-制造单元Code
     */
    @OrmField(type = FieldType.CHAR, column = "resource_line_code", string = "关联资源-制造单元编码", searchable = true, sortable = true)
    private String resourceLineCode;

    /**
     * 关联资源-制造单元名称
     */
    @OrmField(type = FieldType.CHAR, column = "resource_line_name", string = "关联资源-制造单元名称", searchable = true, sortable = true)
    private String resourceLineName;

    /**
     * 工作中心id
     */
    @OrmField(type = FieldType.INTEGER, column = "work_center_id", string = "工作中心ID", searchable = true, sortable = true)
    private Integer workCenterId;

    /**
     * 基本生产单元类型名称
     */
    @OrmField(type = FieldType.CHAR, column = "work_center_type_name", string = "基本生产单元类型名称", searchable = true, sortable = true)
    private String workCenterTypeName;

    /**
     * 工作中心名称
     */
    @OrmField(type = FieldType.CHAR, column = "work_center_name", string = "工作中心名称", searchable = true, sortable = true)
    private String workCenterName;

    /**
     * 客户名称
     */
    @OrmField(type = FieldType.CHAR, column = "customer_name", string = "客户名称", searchable = true, sortable = true)
    private String customerName;

    /**
     * 是否已打印
     */
    @Selection(options = {
        @Selection.Option(value = "true", label = "已打印"),
        @Selection.Option(value = "false", label = "未打印")
    })
    @OrmField(type = FieldType.SELECTION, column = "is_print", string = "是否已打印", searchable = true, sortable = true)
    private Boolean isPrint;

    /**
     * 单重
     */
    @OrmField(type = FieldType.FLOAT, column = "scale_factor", string = "单重", searchable = true, sortable = true)
    private Double scaleFactor;

    /**
     * 总重
     */
    @OrmField(type = FieldType.FLOAT, column = "total_scale", string = "总重", searchable = true, sortable = true)
    private Double totalScale;

    /**
     * 完成数是否包含不良数
     */
    @Selection(options = {
        @Selection.Option(value = "1", label = "包含"),
        @Selection.Option(value = "0", label = "不包含")
    })
    @OrmField(type = FieldType.SELECTION, column = "is_include_defect", string = "完成数是否包含不良数", searchable = true, sortable = true)
    private Boolean isIncludeDefect;

    /**
     * 报工扩展字段1
     */
    @OrmField(type = FieldType.CHAR, column = "report_field_one", string = "报工扩展字段1", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "reportFieldOneName", moduleCode = "materialExtendField")
    private String reportFieldOne;

    /**
     * 报工扩展字段2
     */
    @OrmField(type = FieldType.CHAR, column = "report_field_two", string = "报工扩展字段2", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "reportFieldTwoName", moduleCode = "materialExtendField")
    private String reportFieldTwo;

    /**
     * 报工扩展字段3
     */
    @OrmField(type = FieldType.CHAR, column = "report_field_three", string = "报工扩展字段3", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "reportFieldThreeName", moduleCode = "materialExtendField")
    private String reportFieldThree;

    /**
     * 报工扩展字段4
     */
    @OrmField(type = FieldType.CHAR, column = "report_field_four", string = "报工扩展字段4", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "reportFieldFourName", moduleCode = "materialExtendField")
    private String reportFieldFour;

    /**
     * 报工扩展字段5
     */
    @OrmField(type = FieldType.CHAR, column = "report_field_five", string = "报工扩展字段5", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "reportFieldFiveName", moduleCode = "materialExtendField")
    private String reportFieldFive;

    /**
     * 工单上报类型：普通，委外
     */
    @Selection(enumClass = OrderReportTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "order_report_type", string = "报工类型", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "orderReportName")
    private String orderReportType;

    /**
     * 委外供应商
     */
    @OrmField(type = FieldType.CHAR, column = "supplier_code", string = "委外供应商编码", searchable = true, sortable = true)
    private String supplierCode;

    /**
     * 工单工序上报id
     */
    @OrmField(type = FieldType.INTEGER, column = "report_line_procedure_id", string = "工单工序上报ID", searchable = true, sortable = true)
    private Integer reportLineProcedureId;

    /**
     * work_center_type
     */
    @OrmField(type = FieldType.CHAR, column = "work_center_type", string = "工作中心类型", searchable = true, sortable = true)
    private String workCenterType;

    /**
     * sku_id
     */
    @OrmField(type = FieldType.INTEGER, column = "sku_id", string = "SKU ID", searchable = true, sortable = true)
    private Integer skuId;

    /**
     * 上报: 完成数（在审核后会将 finish_count 填进来）
     */
    @OrmField(type = FieldType.FLOAT, column = "report_count", string = "上报完成数", searchable = true, sortable = true)
    private Double reportCount;

    /**
     * 上报: 不良数（在审核后会将 unqualified 填进来）
     */
    @OrmField(type = FieldType.FLOAT, column = "report_unqualified", string = "上报不良数", searchable = true, sortable = true)
    private Double reportUnqualified;

    /**
     * 审核: 人员工时
     */
    @OrmField(type = FieldType.FLOAT, column = "audit_human_hour", string = "审核人员工时", searchable = true, sortable = true)
    private Double auditHumanHour;

    /**
     * 审核人
     */
    @OrmField(type = FieldType.CHAR, column = "auditor", string = "审核人", searchable = true, sortable = true)
    private String auditor;

    /**
     * 审核时间
     */
    @OrmField(type = FieldType.DATETIME, column = "audit_time", string = "审核时间", searchable = true, sortable = true)
    private Date auditTime;

    /**
     * 工单
     */
    @OrmField(type = FieldType.MANY2ONE, string = "工单", searchable = true, sortable = false)
    @Many2One(joinCondition = "work_order=work_order_number")
    @SearchViewField
    private WorkOrderQueryModel workOrderModel;
}
