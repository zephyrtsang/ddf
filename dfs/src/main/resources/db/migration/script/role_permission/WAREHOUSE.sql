-- ****角色：仓库****
-- **生产追溯
-- 生产订单追溯
call role_permission_add('/trace/order', '仓库');
-- 销售订单追溯
call role_permission_add('/trace/saleOrder-trace', '仓库');
-- 工单追溯
call role_permission_add('/trace/work-order', '仓库');
-- 单品追溯
call role_permission_add('/trace/single-product', '仓库');
-- 物料追溯
call role_permission_add('/trace/feed-record', '仓库');
-- 设备追溯
call role_permission_add('/trace/device-trace', '仓库');
-- 物料条码
call role_permission_add('/identification-center/material-identification', '仓库');

-- **产品定义
-- 物料
call role_permission_add('/product-management/supplies', '仓库');
-- 物料特征参数
call role_permission_add('/product-management/auxiliary-attr', '仓库');
-- 单位配置
call role_permission_add('/material-config/unit-config', '仓库');
-- 物料类型配置
call role_permission_add('/material-config/material-type-config', '仓库');
-- 物料扩展字段
call role_permission_add('/material-config/extend-config', '仓库');
-- 物料附加属性
call role_permission_add('/material-config/material-property', '仓库');
-- BOM
call role_permission_add('/product-management/bom', '仓库');
-- BOM模板
call role_permission_add('/product-management/bomTemplate', '仓库');
-- 替代方案
call role_permission_add('/product-management/replace-scheme', '仓库');
-- 包装方案
call role_permission_add('/packageManagement/scheme', '仓库');

-- **工艺管理
-- 工序定义
call role_permission_add('/product-management/procedure', '仓库');
-- 工序检验项定义
call role_permission_add('/product-management/process-inspection-item', '仓库');
-- 工艺
call role_permission_add('/product-management/technology', '仓库');
-- 工艺模板
call role_permission_add('/product-management/technologyTemplate', '仓库');

-- **零散
-- 消息通知配置
call role_permission_add('/system_settings/circulation-notice-config', '仓库');
-- 编码规则
call role_permission_add('/documents-config/num-rule', '仓库');
-- 单据回退
call role_permission_add('/documents-config/return-order', '仓库');
-- 采购收料单
call role_permission_add('/supply-chain-collaboration/procurement-management/delivery-order', '仓库');
-- 采购退料申请
call role_permission_add('/supply-chain-collaboration/procurement-management/purchase-material-return-application', '仓库');
-- 采购退料
call role_permission_add('/supply-chain-collaboration/procurement-management/return-order', '仓库');
-- 告警定义
call role_permission_add('/alarm/alarmIDDefine', '仓库');
-- 告警设置
call role_permission_add('/alarm/config', '仓库');
-- 告警列表
call role_permission_add('/alarm/list', '仓库');
-- 历史告警
call role_permission_add('/alarm/historyAlarm', '仓库');
-- 事件定义
call role_permission_add('/alarm/event-definition', '仓库');
-- 事件记录
call role_permission_add('/alarm/event-record', '仓库');




