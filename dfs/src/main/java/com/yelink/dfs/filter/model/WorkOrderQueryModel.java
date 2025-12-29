package com.yelink.dfs.filter.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.constant.order.AssignmentStateEnumBySearch;
import com.yelink.dfs.constant.order.WorkOrderExecutionStateEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.dfs.PriorityQueryEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.filter.orm.annotations.DynamicSelection;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.FieldPathOverride;
import com.yelink.filter.orm.annotations.FieldPathOverrides;
import com.yelink.filter.orm.annotations.Many2Many;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;
import com.yelink.filter.orm.metadata.QueryOperator;
import com.yelink.filter.orm.metadata.SelectionOption;

import java.util.Date;
import java.util.List;

/**
 * 生产工单查询模型，定义可筛选的字段
 * 这个模型用于：
 * 1. 前端通过 /fields/work.order 接口获取字段定义
 * 2. 后端解析前端传递的查询条件并生成SQL
 *
 * @author zwq
 * @date 2025/8/1 14:00
 */
@FieldPathOverrides({
        @FieldPathOverride(
                fieldCode = "customerCode",
                fieldPath = "customer.customerCode",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "customerName",
                fieldPath = "customer.customerName",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "auxiliaryAttr",
                fieldPath = "skuModel.skuName",
                moduleCode = "baseMaterialLineField"
        ),
        @FieldPathOverride(
                fieldCode = "businessUnitCode",
                fieldPath = "businessUnitCode",
                moduleCode = "baseMaterialLineField",
                isShow = "true",
                customName = "业务单元编码"
        ),
        @FieldPathOverride(
                fieldCode = "businessUnitName",
                fieldPath = "businessUnitName",
                moduleCode = "baseMaterialLineField",
                isShow = "true",
                customName = "业务单元名称"
        ),
        @FieldPathOverride(
                fieldCode = "approvalSuggestion",
                fieldPath = "approvalSuggestion",
                moduleCode = "baseField",
                isShow = "true",
                customName = "审批建议"
        ),
        @FieldPathOverride(
                fieldCode = "approvalTime",
                fieldPath = "approvalTime",
                moduleCode = "baseField",
                isShow = "true",
                customName = "审批时间"
        ),
        @FieldPathOverride(
                fieldCode = "approver",
                fieldPath = "approver",
                moduleCode = "baseField",
                isShow = "true",
                customName = "指定审批人"
        ),
        @FieldPathOverride(
                fieldCode = "approvalStatus",
                fieldPath = "approvalStatus",
                moduleCode = "baseField",
                isShow = "true",
                customName = "审批状态"
        ),
        @FieldPathOverride(
                fieldCode = "actualApprover",
                fieldPath = "actualApprover",
                moduleCode = "baseField",
                isShow = "true",
                customName = "实际审批人"
        )
})
@OrmTable(name = "dfs_work_order", alias = "wo", modelName = QueryConstants.ModelNames.WORK_ORDER)
@NameSearch(
        searchFields = {"work_order_number", "material_code"},
        displayNameTemplate = "{work_order_number} <-> {material_code}",
        enableCache = true,
        cacheExpiry = 600
)
@FieldConfigMapping(fullPathCode = "workOrder.list")
public class WorkOrderQueryModel {

    // ========== 主表字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "work_order_id", string = "工单ID", searchable = true, sortable = true, primaryKey = true)
    private Integer workOrderId;

    @OrmField(type = FieldType.CHAR, column = "work_order_number", string = "工单号", searchable = true, sortable = true)
    @SearchViewField
    private String workOrderNumber;

    @OrmField(type = FieldType.CHAR, column = "work_order_name", string = "工单名称", searchable = true, sortable = true)
    @SearchViewField
    private String workOrderName;

    @Selection(enumClass = WorkOrderStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "state", string = "工单状态", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "stateName", moduleCode = "baseField")
    private Integer state;

    @OrmField(type = FieldType.DATETIME, column = "state_change_time", string = "状态变更时间", searchable = true, sortable = true)
    private Date stateChangeTime;

    @Selection(enumClass = AssignmentStateEnumBySearch.class)
    @OrmField(type = FieldType.SELECTION, column = "assignment_state", string = "派工状态", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "assignmentStateName")
    private String assignmentState;

    @DynamicSelection(
            provider = "orderTypeProvider",
            parameters = {
                    "categoryCode=workOrder"
            },
            enableCache = false,
            cacheExpiry = 600,
            cacheKeyPrefix = "workOrderType"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "order_type", string = "单据类型", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "orderTypeName")
    private List<SelectionOption> orderType;

    @DynamicSelection(
            provider = "businessTypeProvider",
            parameters = {
                    "categoryCode=workOrder"
            },
            enableCache = true,
            cacheExpiry = 600,
            cacheKeyPrefix = "workOrderBusinessType"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "business_type", string = "业务类型", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "businessTypeName")
    private List<SelectionOption> businessType;

    // ========== 时间字段 ==========

    @OrmField(type = FieldType.DATETIME, column = "start_date", string = "计划开始时间", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Date startDate;

    @OrmField(type = FieldType.DATETIME, column = "end_date", string = "计划结束时间", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Date endDate;

    @OrmField(type = FieldType.DATETIME, column = "actual_start_date", string = "实际开始时间", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Date actualStartDate;

    @OrmField(type = FieldType.DATETIME, column = "actual_end_date", string = "实际结束时间", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Date actualEndDate;

    // ========== 物料相关字段 ==========

    @OrmField(type = FieldType.CHAR, column = "material_code", string = "物料编码", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "code", moduleCode = "baseMaterialLineField")
    private String materialCode;

    @Many2One(joinCondition = "material_code=code")
    @OrmField(type = FieldType.ONE2ONE, string = "物料", searchable = true, sortable = false)
    @SearchViewField
    private OrderMaterialCommonQueryModel material;

    @OrmField(type = FieldType.FLOAT, column = "plan_quantity", string = "计划数量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Double planQuantity;

    @OrmField(type = FieldType.FLOAT, column = "finish_count", string = "已完成数量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Double finishCount;

    @OrmField(type = FieldType.FLOAT, column = "input_total", string = "投入数量", searchable = true, sortable = true)
    private Double inputTotal;

    @OrmField(type = FieldType.FLOAT, column = "unqualified", string = "不合格数量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Double unqualified;

    @OrmField(type = FieldType.FLOAT, column = "progress", string = "进度", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Double progress;

    @OrmField(type = FieldType.FLOAT, column = "planned_batches", string = "计划批数", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Double plannedBatches;

    @OrmField(type = FieldType.FLOAT, column = "plans_per_batch", string = "每批计划数", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Double plansPerBatch;

    @OrmField(type = FieldType.FLOAT, column = "actual_batches", string = "实际批数", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Double actualBatches;

    @OrmField(type = FieldType.INTEGER, column = "relate_order_material_id", string = "关联销售订单物料行ID", searchable = true, sortable = true)
    private Integer relateOrderMaterialId;

    @DynamicSelection(
            provider = "pushDownIdentifierProvider",
            parameters = {
                    "categoryCode=production.workOrderPushDownConfig",
                    "name=生产工单"
            },
            enableCache = false,
            cacheExpiry = 600,
            cacheKeyPrefix = "pushDownIdentifier"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, string = "下推标识", searchable = true, sortable = true, supportedOperators = {QueryOperator.EQ})
    @FieldConfigMapping(fieldCode = "pushDownIdentifier", moduleCode = "baseField")
    private List<SelectionOption> pushDownIdentifier;


    // ========== 工作中心字段 ==========

    @OrmField(type = FieldType.ONE2ONE, string = "工作中心", searchable = true, sortable = true)
    @Many2One(joinCondition = "work_center_id=id")
    @FieldConfigMapping(fieldCode = "workCenterName", moduleCode = "baseMaterialLineField")
    @SearchViewField
    private WorkCenterQueryModel workCenter;

    // ========== 工艺相关字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "craft_id", string = "工艺ID", searchable = true, sortable = true)
    private Integer craftId;

    @OrmField(type = FieldType.CHAR, column = "craft_code", string = "工艺编码", searchable = true, sortable = true)
    private String craftCode;

    @OrmField(type = FieldType.MANY2MANY, string = "工序", searchable = true, sortable = false)
    @SearchViewField
    @Many2Many(middleTable = "dfs_work_order_procedure_relation",
            leftJoinCondition = "work_order_id=work_order_id",
            rightJoinCondition = "procedure_id=procedure_id")
    @FieldConfigMapping(fieldCode = "procedureName", moduleCode = "baseMaterialLineField")
    private ProcedureDefQueryModel procedureDef;

    @OrmField(type = FieldType.MANY2MANY, string = "工序别名", searchable = true, sortable = false)
    @SearchViewField
    @Many2Many(middleTable = "dfs_work_order_procedure_relation",
            leftJoinCondition = "work_order_id=work_order_id",
            rightJoinCondition = "procedure_id=procedure_id")
    @FieldConfigMapping(fieldCode = "procedureAlias", moduleCode = "baseMaterialLineField")
    private ProcedureAliasQueryModel procedureAlias;

    // ========== 物料库存相关字段 ==========

    @OrmField(type = FieldType.FLOAT, column = "current_inventory", string = "物料当前库存", searchable = true, sortable = true)
    private Double currentInventory;

    @OrmField(type = FieldType.BOOLEAN, column = "material_is_complete", string = "物料是否齐套", searchable = true, sortable = true)
    private Boolean materialIsComplete;

    @OrmField(type = FieldType.FLOAT, column = "material_complete_num", string = "物料齐套数量", searchable = true, sortable = true)
    private Double materialCompleteNum;

    @OrmField(type = FieldType.FLOAT, column = "material_owe_num", string = "物料欠套数量", searchable = true, sortable = true)
    private Double materialOweNum;

    @OrmField(type = FieldType.FLOAT, column = "picking_quantity", string = "已领料数", searchable = true, sortable = true)
    private Double pickingQuantity;

    @OrmField(type = FieldType.FLOAT, column = "inventory_quantity", string = "入库数量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Double inventoryQuantity;

    // ========== 客户相关字段 ==========

    @OrmField(type = FieldType.ONE2ONE, string = "客户", searchable = true, sortable = false)
    @Many2One(joinCondition = "customer_code=customer_code")
    private CustomerQueryModel customer;

    @OrmField(type = FieldType.CHAR, column = "customer_material_code", string = "客户物料编码", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private String customerMaterialCode;

    @OrmField(type = FieldType.CHAR, column = "customer_material_name", string = "客户物料名称", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private String customerMaterialName;

    @OrmField(type = FieldType.CHAR, column = "customer_specification", string = "客户物料规格", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private String customerSpecification;

    // ========== 订单关联字段 ==========

    @OrmField(type = FieldType.CHAR, column = "product_order_number", string = "生产订单号", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "productOrderNumber", moduleCode = "baseField")
    private String productOrderNumber;

    @OrmField(type = FieldType.CHAR, column = "sale_order_number", string = "销售订单号", searchable = true, sortable = true)
    @SearchViewField
    private String saleOrderNumber;

    // ========== 生产管理字段 ==========

    @Selection(enumClass = PriorityQueryEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "priority", string = "优先级", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private String priority;

    @OrmField(type = FieldType.BOOLEAN, column = "prepared", string = "是否备料", searchable = true, sortable = true)
    private Boolean prepared;

    @OrmField(type = FieldType.BOOLEAN, column = "assigned", string = "是否发料", searchable = true, sortable = true)
    private Boolean assigned;

    @OrmField(type = FieldType.BOOLEAN, column = "issue", string = "是否下发", searchable = true, sortable = true)
    private Boolean issue;

    @OrmField(type = FieldType.FLOAT, column = "planned_working_hours", string = "计划工时", searchable = true, sortable = true)
    private Double plannedWorkingHours;

    @OrmField(type = FieldType.FLOAT, column = "actual_working_hours", string = "实际工时", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Double actualWorkingHours;

    @OrmField(type = FieldType.CHAR, column = "isolation_id", string = "数据隔离id", searchable = true, sortable = true)
    private String isolationId;

    @Selection(enumClass = WorkOrderExecutionStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "execution_status", string = "执行状态", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "executionStatusName", moduleCode = "baseMaterialLineField")
    private String executionStatus;

    @OrmField(type = FieldType.FLOAT, column = "coefficient", string = "报工系数", searchable = true, sortable = true)
    private Double coefficient;

    @OrmField(type = FieldType.CHAR, column = "erp_document_code", string = "ERP关联单据编号", searchable = true, sortable = true)
    private String erpDocumentCode;

    @OrmField(type = FieldType.CHAR, column = "notice_username", string = "工单接收人", searchable = true, sortable = true)
    private String noticeUsername;

    // ========== 生产排程字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "plan_state", string = "排产状态", searchable = true, sortable = true)
    private Integer planState;

    @OrmField(type = FieldType.INTEGER, column = "scheduling_sequence", string = "排程顺序", searchable = true, sortable = true)
    private Integer schedulingSequence;

    @OrmField(type = FieldType.INTEGER, column = "scheduling_state", string = "排程状态", searchable = true, sortable = true)
    private Integer schedulingState;

    @OrmField(type = FieldType.FLOAT, column = "scheduling_count", string = "排程数量", searchable = true, sortable = true)
    private Double schedulingCount;

    @OrmField(type = FieldType.INTEGER, column = "circulation_state", string = "流转状态", searchable = true, sortable = true)
    private Integer circulationState;

    @OrmField(type = FieldType.FLOAT, column = "product_count", string = "排产数量", searchable = true, sortable = true)
    private Double productCount;

    @OrmField(type = FieldType.FLOAT, column = "pendent_quantity", string = "待排数量", searchable = true, sortable = true)
    private Double pendentQuantity;

    @OrmField(type = FieldType.FLOAT, column = "in_stock_count", string = "流转数量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Double inStockCount;

    // ========== 审批相关字段 ==========

    @Selection(enumClass = ApprovalStatusEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "approval_status", string = "审批状态", searchable = true, sortable = true)
    private Integer approvalStatus;

    @OrmField(type = FieldType.TEXT, column = "approval_suggestion", string = "审批建议", searchable = true, sortable = false)
    private String approvalSuggestion;

    @OrmField(type = FieldType.DATETIME, column = "approval_time", string = "审批时间", searchable = true, sortable = true)
    private Date approvalTime;

    @OrmField(type = FieldType.ONE2ONE, string = "指定审批人", searchable = true, sortable = false)
    @Many2One(joinCondition = "approver=user_name")
    private UserQueryModel approver;

    @OrmField(type = FieldType.ONE2ONE, string = "实际审批人", searchable = true, sortable = false)
    @Many2One(joinCondition = "actual_approver=user_name")
    private UserQueryModel actualApprover;

    // ========== 系统字段 ==========

    @OrmField(type = FieldType.DATETIME, column = "create_date", string = "创建时间", searchable = true, sortable = true)
    private Date createDate;

    @OrmField(type = FieldType.DATETIME, column = "update_date", string = "修改时间", searchable = true, sortable = true)
    private Date updateDate;

    @OrmField(type = FieldType.ONE2ONE, column = "create_by", string = "创建人", searchable = true, sortable = false)
    @Many2One(joinCondition = "create_by=user_name")
    @FieldConfigMapping(fieldCode = "createName")
    private UserQueryModel createBy;

    @OrmField(type = FieldType.ONE2ONE, column = "update_by", string = "修改人", searchable = true, sortable = false)
    @Many2One(joinCondition = "update_by=user_name")
    @FieldConfigMapping(fieldCode = "updateByName")
    private UserQueryModel updateBy;

    @OrmField(type = FieldType.DATETIME, column = "import_time", string = "导入时间", searchable = true, sortable = true)
    private Date importTime;

    @OrmField(type = FieldType.TEXT, column = "remark", string = "备注", searchable = true, sortable = false)
    private String remark;

    @OrmField(type = FieldType.BOOLEAN, column = "project_contract", string = "存在项目合同", searchable = true, sortable = true)
    private Boolean projectContract;

    // ========== 计划员相关字段 ==========

    @OrmField(type = FieldType.CHAR, column = "mag_name", string = "计划员账号", searchable = true, sortable = true)
    private String magName;

    @OrmField(type = FieldType.CHAR, column = "mag_nickname", string = "计划员姓名", searchable = true, sortable = true)
    private String magNickname;

    @OrmField(type = FieldType.CHAR, column = "mag_phone", string = "计划员手机号", searchable = true, sortable = true)
    private String magPhone;

    // ========== 生产基本单元相关字段 ==========

    @DynamicSelection(
            provider = "investProductBasicUnitsProvider",
            parameters = {},
            enableCache = false,
            cacheExpiry = 600,
            cacheKeyPrefix = "productionBasicUnitName"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, string = "生产基本单元", searchable = true, sortable = false)
    private List<SelectionOption> productionBasicUnitName;

    @DynamicSelection(
            provider = "investProductBasicUnitsProvider",
            parameters = {},
            enableCache = false,
            cacheExpiry = 600,
            cacheKeyPrefix = "relevanceResourceName"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, string = "关联资源", searchable = true, sortable = false)
    private List<SelectionOption> relevanceResourceName;

    @OrmField(type = FieldType.MANY2MANY, string = "班组", searchable = true, sortable = false)
    @SearchViewField
    @Many2Many(middleTable = "dfs_work_order_basic_unit_relation",
            leftJoinCondition = "work_order_number=work_order_number",
            rightJoinCondition = "production_basic_unit_id=id",
            middleTableDomain = {"work_center_type='team'"})
    @FieldConfigMapping(fieldCode = "teamName", moduleCode = "baseMaterialLineField")
    private TeamQueryModel team;


    @OrmField(type = FieldType.MANY2MANY, string = "设备", searchable = true, sortable = false)
    @SearchViewField
    @Many2Many(middleTable = "dfs_work_order_basic_unit_relation",
            leftJoinCondition = "work_order_number=work_order_number",
            rightJoinCondition = "production_basic_unit_id=device_id",
            middleTableDomain = {"work_center_type='device'"})
    @FieldConfigMapping(fieldCode = "deviceName", moduleCode = "baseMaterialLineField")
    private DeviceQueryModel device;

    @Many2One(joinCondition = "line_id=production_line_id")
    @OrmField(type = FieldType.MANY2MANY, string = "制造单元", searchable = true, sortable = false)
    @SearchViewField
    @Many2Many(middleTable = "dfs_work_order_basic_unit_relation",
            leftJoinCondition = "work_order_number=work_order_number",
            rightJoinCondition = "production_basic_unit_id=production_line_id",
            middleTableDomain = {"work_center_type='line'"})
    @FieldConfigMapping(fieldCode = "lineName", moduleCode = "baseMaterialLineField")
    private LineQueryModel line;

    @DynamicSelection(
            provider = "investProductBasicUnitsProvider",
            parameters = {},
            enableCache = false,
            cacheExpiry = 600,
            cacheKeyPrefix = "investProductBasicUnits"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, string = "正在投产的生产基本单元", searchable = true, sortable = true)
    private List<SelectionOption> investProductBasicUnits;

    @OrmField(type = FieldType.INTEGER, column = "line_id", string = "产线ID", searchable = true, sortable = true)
    private Integer lineId;

    @OrmField(type = FieldType.INTEGER, column = "team_id", string = "班组ID", searchable = true, sortable = true)
    private Integer teamId;

    @OrmField(type = FieldType.INTEGER, column = "device_id", string = "设备ID", searchable = true, sortable = true)
    private Integer deviceId;

    // ========== 其他生产字段 ==========

    @OrmField(type = FieldType.CHAR, column = "type", string = "类型", searchable = true, sortable = true)
    private String type;

    @OrmField(type = FieldType.FLOAT, column = "theoretical_working_hours", string = "理论工作时长", searchable = true, sortable = true)
    private Double theoreticalWorkingHours;

    @OrmField(type = FieldType.FLOAT, column = "effective_hours", string = "有效工时", searchable = true, sortable = true)
    private Double effectiveHours;

    @OrmField(type = FieldType.FLOAT, column = "effective_working_hour", string = "有效工时2", searchable = true, sortable = true)
    private Double effectiveWorkingHour;

    @OrmField(type = FieldType.FLOAT, column = "auto_count", string = "计数器累计参考值", searchable = true, sortable = true)
    private Double autoCount;

    @OrmField(type = FieldType.FLOAT, column = "time_difference", string = "时差", searchable = true, sortable = true)
    private Double timeDifference;

    @OrmField(type = FieldType.FLOAT, column = "circulation_duration", string = "流转时长", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private Double circulationDuration;

    @OrmField(type = FieldType.BOOLEAN, column = "prenatal_status", string = "产前状态", searchable = true, sortable = true)
    private Boolean prenatalStatus;

    @OrmField(type = FieldType.CHAR, column = "supplier_code", string = "供应商编码", searchable = true, sortable = true)
    private String supplierCode;

    @OrmField(type = FieldType.FLOAT, column = "package_quantity", string = "包装数", searchable = true, sortable = true)
    private Double packageQuantity;

    @OrmField(type = FieldType.CHAR, column = "package_scheme_code", string = "包装方案编码", searchable = true, sortable = true)
    private String packageSchemeCode;

    @OrmField(type = FieldType.INTEGER, column = "push_times", string = "下推次数", searchable = true, sortable = true)
    private Integer pushTimes;

    @OrmField(type = FieldType.BOOLEAN, column = "is_print", string = "是否已打印", searchable = true, sortable = true)
    private Boolean isPrint;

//    @OrmField(type = FieldType.CHAR, column = "picking_state_name", string = "领料状态名称", searchable = false, sortable = true)
//    private String pickingStateName;

    @OrmField(type = FieldType.CHAR, column = "material_check_type", string = "上料防错类型", searchable = true, sortable = true)
    private String materialCheckType;

    @OrmField(type = FieldType.BOOLEAN, column = "material_check_replace", string = "上料防错是否支持替代料", searchable = true, sortable = true)
    private Boolean materialCheckReplace;

    @Selection(options = {
            @Selection.Option(value = "0", label = "不通过"),
            @Selection.Option(value = "1", label = "通过")
    })
    @OrmField(type = FieldType.SELECTION, column = "invest_check_result", string = "投产检查结果", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "investCheckResultName")
    private Boolean investCheckResult;

    @OrmField(type = FieldType.CHAR, column = "business_unit_code", string = "业务主体编码", searchable = true, sortable = true)
    private String businessUnitCode;

    @OrmField(type = FieldType.CHAR, column = "business_unit_name", string = "业务主体名称", searchable = true, sortable = true)
    private String businessUnitName;

    @Many2One(joinCondition = "sku_id=sku_id")
    @OrmField(type = FieldType.MANY2ONE, string = "特征参数", searchable = true, sortable = false)
    @FieldConfigMapping(fieldCode = "auxiliaryAttr", moduleCode = "baseMaterialLineField")
    private SkuQueryModel skuModel;

    @OrmField(type = FieldType.CHAR, string = "项目名称", searchable = true, sortable = true, supportedOperators = {QueryOperator.LIKE})
    private String projectDefineName;

    // ========== 拓展字段 ==========

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_one", string = "工单拓展字段1", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderExtendFieldOneName", moduleCode = "baseExtendField")
    @SearchViewField
    private String workOrderExtendFieldOne;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_two", string = "工单拓展字段2", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderExtendFieldTwoName", moduleCode = "baseExtendField")
    @SearchViewField
    private String workOrderExtendFieldTwo;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_three", string = "工单拓展字段3", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderExtendFieldThreeName", moduleCode = "baseExtendField")
    @SearchViewField
    private String workOrderExtendFieldThree;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_four", string = "工单拓展字段4", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderExtendFieldFourName", moduleCode = "baseExtendField")
    @SearchViewField
    private String workOrderExtendFieldFour;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_five", string = "工单拓展字段5", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderExtendFieldFiveName", moduleCode = "baseExtendField")
    @SearchViewField
    private String workOrderExtendFieldFive;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_six", string = "工单拓展字段6", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderExtendFieldSixName", moduleCode = "baseExtendField")
    @SearchViewField
    private String workOrderExtendFieldSix;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_seven", string = "工单拓展字段7", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderExtendFieldSevenName", moduleCode = "baseExtendField")
    @SearchViewField
    private String workOrderExtendFieldSeven;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_eight", string = "工单拓展字段8", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderExtendFieldEightName", moduleCode = "baseExtendField")
    @SearchViewField
    private String workOrderExtendFieldEight;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_nine", string = "工单拓展字段9", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderExtendFieldNineName", moduleCode = "baseExtendField")
    @SearchViewField
    private String workOrderExtendFieldNine;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_ten", string = "工单拓展字段10", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderExtendFieldTenName", moduleCode = "baseExtendField")
    @SearchViewField
    private String workOrderExtendFieldTen;

    // ========== 工单物料拓展字段 ==========

    @OrmField(type = FieldType.CHAR, column = "work_order_material_extend_field_one", string = "工单物料拓展字段1", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderMaterialExtendFieldOneName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String workOrderMaterialExtendFieldOne;

    @OrmField(type = FieldType.CHAR, column = "work_order_material_extend_field_two", string = "工单物料拓展字段2", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderMaterialExtendFieldTwoName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String workOrderMaterialExtendFieldTwo;

    @OrmField(type = FieldType.CHAR, column = "work_order_material_extend_field_three", string = "工单物料拓展字段3", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderMaterialExtendFieldThreeName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String workOrderMaterialExtendFieldThree;

    @OrmField(type = FieldType.CHAR, column = "work_order_material_extend_field_four", string = "工单物料拓展字段4", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderMaterialExtendFieldFourName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String workOrderMaterialExtendFieldFour;

    @OrmField(type = FieldType.CHAR, column = "work_order_material_extend_field_five", string = "工单物料拓展字段5", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderMaterialExtendFieldFiveName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String workOrderMaterialExtendFieldFive;

    @OrmField(type = FieldType.CHAR, column = "work_order_material_extend_field_six", string = "工单物料拓展字段6", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderMaterialExtendFieldSixName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String workOrderMaterialExtendFieldSix;

    @OrmField(type = FieldType.CHAR, column = "work_order_material_extend_field_seven", string = "工单物料拓展字段7", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderMaterialExtendFieldSevenName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String workOrderMaterialExtendFieldSeven;

    @OrmField(type = FieldType.CHAR, column = "work_order_material_extend_field_eight", string = "工单物料拓展字段8", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderMaterialExtendFieldEightName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String workOrderMaterialExtendFieldEight;

    @OrmField(type = FieldType.CHAR, column = "work_order_material_extend_field_nine", string = "工单物料拓展字段9", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderMaterialExtendFieldNineName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String workOrderMaterialExtendFieldNine;

    @OrmField(type = FieldType.CHAR, column = "work_order_material_extend_field_ten", string = "工单物料拓展字段10", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workOrderMaterialExtendFieldTenName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String workOrderMaterialExtendFieldTen;

}
