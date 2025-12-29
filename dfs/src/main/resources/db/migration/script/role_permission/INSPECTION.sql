-- ****角色：质检****
-- **生产追溯
-- 生产订单追溯
call role_permission_add('/trace/order', '质检');
-- 销售订单追溯
call role_permission_add('/trace/saleOrder-trace', '质检');
-- 工单追溯
call role_permission_add('/trace/work-order', '质检');
-- 单品追溯
call role_permission_add('/trace/single-product', '质检');
-- 物料追溯
call role_permission_add('/trace/feed-record', '质检');
-- 设备追溯
call role_permission_add('/trace/device-trace', '质检');
-- 物料条码
call role_permission_add('/identification-center/material-identification', '质检');

-- **产线质检
-- 不良定义
call role_permission_add('/facility-quality/processQuality/qualityDefinition', '质检');
-- 质检方案
call role_permission_add('/facility-quality/quality-inspection/paln', '质检');
-- 质检记录
call role_permission_add('/facility-quality/processQuality/qualityRecord', '质检');
-- 维修定义
call role_permission_add('/facility-maintain/reworkQuality/define', '质检');
-- 维修方案
call role_permission_add('/facility-maintain/reworkQuality/maintainPlan/project', '质检');
-- 维修记录
call role_permission_add('/facility-maintain/reworkQuality', '质检');

-- **产品定义
-- 物料
call role_permission_add('/product-management/supplies', '质检');
-- 物料特征参数
call role_permission_add('/product-management/auxiliary-attr', '质检');
-- 单位配置
call role_permission_add('/material-config/unit-config', '质检');
-- 物料类型配置
call role_permission_add('/material-config/material-type-config', '质检');
-- 物料扩展字段
call role_permission_add('/material-config/extend-config', '质检');
-- 物料附加属性
call role_permission_add('/material-config/material-property', '质检');
-- BOM
call role_permission_add('/product-management/bom', '质检');
-- BOM模板
call role_permission_add('/product-management/bomTemplate', '质检');
-- 替代方案
call role_permission_add('/product-management/replace-scheme', '质检');
-- 包装方案
call role_permission_add('/packageManagement/scheme', '质检');

-- **工艺管理
-- 工序定义
call role_permission_add('/product-management/procedure', '质检');
-- 工序检验项定义
call role_permission_add('/product-management/process-inspection-item', '质检');
-- 工艺
call role_permission_add('/product-management/technology', '质检');
-- 工艺模板
call role_permission_add('/product-management/technologyTemplate', '质检');

-- **工序巡检
-- 工序巡检计划
call role_permission_add('/inspection-manage/process/plan', '质检');
-- 工序巡检项目
call role_permission_add('/inspection-manage/process/item', '质检');
-- 工序巡检方案
call role_permission_add('/inspection-manage/process/scheme', '质检');
-- 工序巡检记录
call role_permission_add('/inspection-manage/process/inspect', '质检');

-- **产品检验
-- 抽样方案
call role_permission_add('/inspection-manage/qms-product-inspection/samplePlane', '质检');
-- 检验项目
call role_permission_add('/inspection-manage/qms-product-inspection/project', '质检');
-- 检验方案
call role_permission_add('/inspection-manage/qms-product-inspection/scheme', '质检');
-- 检验单
call role_permission_add('/inspection-manage/qms-product-inspection/productInspection', '质检');
-- 质量看板
call role_permission_add('/inspection-manage/qms-product-inspection/productionQualityReport', '质检');
-- 缺陷定义
call role_permission_add('/inspection-manage/qms-product-inspection/defect', '质检');
-- 缺陷原因
call role_permission_add('/inspection-manage/qms-product-inspection/defectReason', '质检');
-- 缺陷结果
call role_permission_add('/inspection-manage/qms-product-inspection/defectResult', '质检');
-- 缺陷绑定
call role_permission_add('/inspection-manage/aftersale-inspection/defectBound', '质检');

-- **零散
-- 告警定义
call role_permission_add('/alarm/alarmIDDefine', '质检');
-- 告警设置
call role_permission_add('/alarm/config', '质检');
-- 告警列表
call role_permission_add('/alarm/list', '质检');
-- 历史告警
call role_permission_add('/alarm/historyAlarm', '质检');
-- 事件定义
call role_permission_add('/alarm/event-definition', '质检');
-- 事件记录
call role_permission_add('/alarm/event-record', '质检');
-- 消息通知配置
call role_permission_add('/system_settings/circulation-notice-config', '质检');
-- 编码规则
call role_permission_add('/documents-config/num-rule', '质检');
-- 单据回退
call role_permission_add('/documents-config/return-order', '质检');

