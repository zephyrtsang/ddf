-- ****角色：销售****
-- **市场销售
-- 销售订单
call role_permission_add('/supply-chain-collaboration/order-model/salesOrder', '销售');
-- 出货申请
call role_permission_add('/supply-chain-collaboration/order-model/shipment_application', '销售');
-- 销售发货
call role_permission_add('/supply-chain-collaboration/order-model/deliver_goods', '销售');
-- 销售退货单
call role_permission_add('/supply-chain-collaboration/order-model/sales_returns', '销售');
-- 销售合同
call role_permission_add('/contract-management/sale-contract', '销售');
-- 条款管理
call role_permission_add('/documents-config/clause', '销售');
-- 客户档案
call role_permission_add('/supply-chain-collaboration/order-model/clientFile', '销售');
-- 客户物料清单
call role_permission_add('/supply-chain-collaboration/order-model/customer-material-list', '销售');
-- 销售看板
call role_permission_add('/order-model/saleReport', '销售');
-- 销售订单透明
call role_permission_add('/trace/order-transparency', '销售');

-- **生产追溯
-- 生产订单追溯
call role_permission_add('/trace/order', '销售');
-- 销售订单追溯
call role_permission_add('/trace/saleOrder-trace', '销售');
-- 工单追溯
call role_permission_add('/trace/work-order', '销售');
-- 单品追溯
call role_permission_add('/trace/single-product', '销售');
-- 物料追溯
call role_permission_add('/trace/feed-record', '销售');
-- 设备追溯
call role_permission_add('/trace/device-trace', '销售');
-- 物料条码
call role_permission_add('/identification-center/material-identification', '销售');

-- **产品定义
-- 物料
call role_permission_add('/product-management/supplies', '销售');
-- 物料特征参数
call role_permission_add('/product-management/auxiliary-attr', '销售');
-- 单位配置
call role_permission_add('/material-config/unit-config', '销售');
-- 物料类型配置
call role_permission_add('/material-config/material-type-config', '销售');
-- 物料扩展字段
call role_permission_add('/material-config/extend-config', '销售');
-- 物料附加属性
call role_permission_add('/material-config/material-property', '销售');
-- BOM
call role_permission_add('/product-management/bom', '销售');
-- BOM模板
call role_permission_add('/product-management/bomTemplate', '销售');
-- 替代方案
call role_permission_add('/product-management/replace-scheme', '销售');
-- 包装方案
call role_permission_add('/packageManagement/scheme', '销售');

-- **工艺管理
-- 工序定义
call role_permission_add('/product-management/procedure', '销售');
-- 工序检验项定义
call role_permission_add('/product-management/process-inspection-item', '销售');
-- 工艺
call role_permission_add('/product-management/technology', '销售');
-- 工艺模板
call role_permission_add('/product-management/technologyTemplate', '销售');

-- **零散
-- 消息通知配置
call role_permission_add('/system_settings/circulation-notice-config', '销售');
-- 编码规则
call role_permission_add('/documents-config/num-rule', '销售');
-- 单据回退
call role_permission_add('/documents-config/return-order', '销售');
