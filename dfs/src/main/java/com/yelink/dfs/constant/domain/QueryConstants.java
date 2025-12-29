package com.yelink.dfs.constant.domain;

/**
 * Query Addition常量定义
 *
 * @author cwp
 * @date 2025/8/23
 */
public final class QueryConstants {
    
    private QueryConstants() {}
    
    /**
     * 模型名称常量
     */
    public static final class ModelNames {
        // 基础信息
        public static final String MATERIAL = "material";
        public static final String ORDER_MATERIAL = "orderMaterial";
        public static final String CUSTOMER = "customer";
        public static final String USER = "user";
        public static final String DEPARTMENT = "department";
        public static final String ROLE = "role";
        public static final String TEAM = "team";
        public static final String LINE = "line";
        public static final String DEVICE = "device";
        public static final String FACILITY = "facility";
        public static final String CRAFT = "craft";
        public static final String CRAFT_TEMPLATE = "craftTemplate";
        public static final String WORK_CENTER = "workCenter";
        public static final String SUPPLIER = "supplier";
        public static final String PROCEDURE_DEF = "procedureDef";
        public static final String PROCEDURE_ALIAS = "procedureAlias";
        public static final String ALARM = "alarm";
        public static final String SKU = "sku";
        public static final String BOM = "bom";
        public static final String FORM = "form";
        public static final String BAR_CODE = "bar.code";
        public static final String DEFECT_SCHEME = "defect.scheme";
        public static final String DEFECT_SCHEME_PRODUCT_BASIC_UNIT_RELATION = "defect.scheme.product.basic.unit.relation";
        public static final String PROCEDURE_DEFECT_SCHEME = "procedure.defect.scheme";
        public static final String VALUATION_CAL = "valuation.cal";
        public static final String AUXILIARY_ATTR = "auxiliary.attr";
        public static final String AUXILIARY_ATTR_SKU = "auxiliary.attr.sku";
        public static final String SHIFT = "shift";
        public static final String VALUATION_CONFIG = "valuation.config";
        public static final String PRODUCT_FLOW_CODE = "code";
        public static final String PRODUCT_FLOW_CODE_EXTEND = "code.extend";

        // 单据信息
        public static final String WORK_ORDER = "work.order";
        public static final String WORK_ORDER_REMARK = "work.order.remark";
        public static final String WORK_ORDER_MATERIAL_LIST = "work.order.material_list";
        public static final String WORK_ORDER_MATERIAL_LIST_MATERIAL = "work.order.material_list.material";

        // 记录信息
        public static final String WORK_ORDER_REPORT = "work.order.report";
        public static final String PROCEDURE_INSPECT_RECORD = "procedure.inspect.record";
        public static final String PROCEDURE_INSPECT_RECORD_INSPECTION = "procedure.inspect.record.inspection";
        public static final String DEFECT_RECORD_DETAIL = "defect.record.detail";
        public static final String DEFECT_RECORD_SUM = "defect.record.sum";
        public static final String ATTENDANCE = "attendance";
        public static final String ATTENDANCE_RECORD = "attendance.record";
        public static final String CODE_REPORT = "code.report";
        public static final String CODE_RESOLVER = "code.resolver";
        public static final String SCAN_CODE_RULE = "scan.code.rule";
        public static final String CODE_RECORD = "code.record";

        // 系统管理
        public static final String OP_LOG = "op.log";

        private ModelNames() {}
    }
    
    /**
     * Addition分组常量
     */
    public static final class Groups {
        public static final String BASIC = "基础信息";
        public static final String MATERIAL = "物料信息";
        public static final String RELATED = "关联信息";
        public static final String PROCESS = "流程信息";
        public static final String ATTACHMENT = "附件信息";
        public static final String STATISTICS = "统计信息";
        
        private Groups() {}
    }
    
    /**
     * Query Addition键常量
     */
    public static final class AdditionKeys {
        // 通用常量
        public static final String MATERIALS = "materials";
        public static final String MATERIAL_FIELDS = "materialFields";
        public static final String APPENDIX = "file";
        public static final String WORK_CENTER = "workCenter";
        public static final String PROJECT_CONTRACT = "projectContract";
        public static final String SUM = "sum";

        // 订单相关

        // 工艺流程相关
        public static final String CRAFT_PROCEDURE = "craftProcedure";

        // 数量扩展
        public static final String EXTEND_QUANTITY = "extendQuantity";

        // 关联关系
        public static final String RELATE_INPUT_ORDER_LIST = "relateInputOrderList";

        // 生产工单用料清单相关
        public static final String RELATED_MATERIAL_LIST = "relatedMaterialList";

        private AdditionKeys() {}
    }
    
}