-- ****角色：设计****
-- **生产追溯
-- 生产订单追溯
call role_permission_add('/trace/order', '设计');
-- 销售订单追溯
call role_permission_add('/trace/saleOrder-trace', '设计');
-- 工单追溯
call role_permission_add('/trace/work-order', '设计');
-- 单品追溯
call role_permission_add('/trace/single-product', '设计');
-- 物料追溯
call role_permission_add('/trace/feed-record', '设计');
-- 设备追溯
call role_permission_add('/trace/device-trace', '设计');
-- 物料条码
call role_permission_add('/identification-center/material-identification', '设计');

-- **产线质检
-- 不良定义
call role_permission_add('/facility-quality/processQuality/qualityDefinition', '设计');
-- 质检方案
call role_permission_add('/facility-quality/quality-inspection/paln', '设计');
-- 质检记录
call role_permission_add('/facility-quality/processQuality/qualityRecord', '设计');
-- 维修定义
call role_permission_add('/facility-maintain/reworkQuality/define', '设计');
-- 维修方案
call role_permission_add('/facility-maintain/reworkQuality/maintainPlan/project', '设计');
-- 维修记录
call role_permission_add('/facility-maintain/reworkQuality', '设计');

-- **产品定义
-- 物料
call role_permission_add('/product-management/supplies', '设计');
-- 物料特征参数
call role_permission_add('/product-management/auxiliary-attr', '设计');
-- 单位配置
call role_permission_add('/material-config/unit-config', '设计');
-- 物料类型配置
call role_permission_add('/material-config/material-type-config', '设计');
-- 物料扩展字段
call role_permission_add('/material-config/extend-config', '设计');
-- 物料附加属性
call role_permission_add('/material-config/material-property', '设计');
-- BOM
call role_permission_add('/product-management/bom', '设计');
-- BOM模板
call role_permission_add('/product-management/bomTemplate', '设计');
-- 替代方案
call role_permission_add('/product-management/replace-scheme', '设计');
-- 包装方案
call role_permission_add('/packageManagement/scheme', '设计');

-- **工艺管理
-- 工序定义
call role_permission_add('/product-management/procedure', '设计');
-- 工序检验项定义
call role_permission_add('/product-management/process-inspection-item', '设计');
-- 工艺
call role_permission_add('/product-management/technology', '设计');
-- 工艺模板
call role_permission_add('/product-management/technologyTemplate', '设计');

-- **零散
-- 消息通知配置
call role_permission_add('/system_settings/circulation-notice-config', '设计');
-- 编码规则
call role_permission_add('/documents-config/num-rule', '设计');
-- 单据回退
call role_permission_add('/documents-config/return-order', '设计');
