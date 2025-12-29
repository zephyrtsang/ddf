-- ****角色：生产****
-- **生产作业
-- 生产工单
call role_permission_add('/workorder-model/production-workorder', '生产');
-- 生产工单用料清单
call role_permission_add('/order-model/workOrder-materials', '生产');
-- 作业工单
call role_permission_add('/assignment-model/home-workorder', '生产');
-- 包装工单
call role_permission_add('/order-model/package-order', '生产');

-- **现场管理
-- 物料站位表
call role_permission_add('/smt-management/material-station', '生产');
-- 工单站位表
call role_permission_add('/smt-management/order-station', '生产');
-- Feeder管理
call role_permission_add('/smt-management/feederManage', '生产');
-- 拼码管理
call role_permission_add('/smt-management/combine-management', '生产');
-- 上料防错
call role_permission_add('/workorder-model/feed-to-prevent-errors', '生产');
-- BOSA管理
call role_permission_add('/smt-management/bosaManagement', '生产');
-- log管理
call role_permission_add('/smt-management/logManagement', '生产');
-- 老化管理
call role_permission_add('/smt-management/aging-management', '生产');
-- 废料管理
call role_permission_add('/smt-management/scrap-material-management', '生产');
-- 电芯数据管理
call role_permission_add('/battery-management/cellDataManagement', '生产');

-- **生产追溯
-- 生产订单追溯
call role_permission_add('/trace/order', '生产');
-- 销售订单追溯
call role_permission_add('/trace/saleOrder-trace', '生产');
-- 工单追溯
call role_permission_add('/trace/work-order', '生产');
-- 单品追溯
call role_permission_add('/trace/single-product', '生产');
-- 物料追溯
call role_permission_add('/trace/feed-record', '生产');
-- 设备追溯
call role_permission_add('/trace/device-trace', '生产');
-- 物料条码
call role_permission_add('/identification-center/material-identification', '生产');

-- **告警作业
-- 告警定义
call role_permission_add('/alarm/alarmIDDefine', '生产');
-- 告警设置
call role_permission_add('/alarm/config', '生产');
-- 告警列表
call role_permission_add('/alarm/list', '生产');
-- 历史告警
call role_permission_add('/alarm/historyAlarm', '生产');
-- 告警转工单
call role_permission_add('/equipment-management/alarmToOrder', '生产');
-- 事件定义
call role_permission_add('/alarm/event-definition', '生产');
-- 事件记录
call role_permission_add('/alarm/event-record', '生产');

-- **产品定义
-- 物料
call role_permission_add('/product-management/supplies', '生产');
-- 物料特征参数
call role_permission_add('/product-management/auxiliary-attr', '生产');
-- 单位配置
call role_permission_add('/material-config/unit-config', '生产');
-- 物料类型配置
call role_permission_add('/material-config/material-type-config', '生产');
-- 物料扩展字段
call role_permission_add('/material-config/extend-config', '生产');
-- 物料附加属性
call role_permission_add('/material-config/material-property', '生产');
-- BOM
call role_permission_add('/product-management/bom', '生产');
-- BOM模板
call role_permission_add('/product-management/bomTemplate', '生产');
-- 替代方案
call role_permission_add('/product-management/replace-scheme', '生产');
-- 包装方案
call role_permission_add('/packageManagement/scheme', '生产');

-- **工艺管理
-- 工序定义
call role_permission_add('/product-management/procedure', '生产');
-- 工序检验项定义
call role_permission_add('/product-management/process-inspection-item', '生产');
-- 工艺
call role_permission_add('/product-management/technology', '生产');
-- 工艺模板
call role_permission_add('/product-management/technologyTemplate', '生产');

-- **零散
-- 设备台账
call role_permission_add('/equipment/device', '生产');
-- 单据回退
call role_permission_add('/documents-config/return-order', '生产');
