-- ****角色：财务****
-- **生产追溯
-- 生产订单追溯
call role_permission_add('/trace/order', '财务');
-- 销售订单追溯
call role_permission_add('/trace/saleOrder-trace', '财务');
-- 工单追溯
call role_permission_add('/trace/work-order', '财务');
-- 单品追溯
call role_permission_add('/trace/single-product', '财务');
-- 物料追溯
call role_permission_add('/trace/feed-record', '财务');
-- 设备追溯
call role_permission_add('/trace/device-trace', '财务');
-- 物料条码
call role_permission_add('/identification-center/material-identification', '财务');

-- **市场销售
-- 销售订单
call role_permission_add('/supply-chain-collaboration/order-model/salesOrder', '财务');
-- 出货申请
call role_permission_add('/supply-chain-collaboration/order-model/shipment_application', '财务');
-- 销售发货
call role_permission_add('/supply-chain-collaboration/order-model/deliver_goods', '财务');
-- 销售退货单
call role_permission_add('/supply-chain-collaboration/order-model/sales_returns', '财务');
-- 销售合同
call role_permission_add('/contract-management/sale-contract', '财务');
-- 条款管理
call role_permission_add('/documents-config/clause', '财务');
-- 客户档案
call role_permission_add('/supply-chain-collaboration/order-model/clientFile', '财务');
-- 客户物料清单
call role_permission_add('/supply-chain-collaboration/order-model/customer-material-list', '财务');
-- 销售看板
call role_permission_add('/order-model/saleReport', '财务');
-- 销售订单透明
call role_permission_add('/trace/order-transparency', '财务');

-- **供应链协同
-- 采购订单
call role_permission_add('/supply-chain-collaboration/procurement-management/purchasing-list', '财务');
-- 采购收料单
call role_permission_add('/supply-chain-collaboration/procurement-management/delivery-order', '财务');
-- 采购退料
call role_permission_add('/supply-chain-collaboration/procurement-management/return-order', '财务');
-- 采购需求单
call role_permission_add('/supply-chain-collaboration/procurement-management/purchasing-demand', '财务');
-- 物料需求分析
call role_permission_add('/supply-chain-collaboration/procurement-management/materialAnalysis', '财务');
-- 采购退料申请
call role_permission_add('/supply-chain-collaboration/procurement-management/purchase-material-return-application', '财务');
-- 采购合同
call role_permission_add('/contract-management/purchase-contract', '财务');
-- 供应商档案
call role_permission_add('/supply-chain-collaboration/procurement-management/supplier-profile', '财务');
-- 供应商物料清单
call role_permission_add('/supply-chain-collaboration/procurement-management/supplyList', '财务');

-- **产品定义
-- 物料
call role_permission_add('/product-management/supplies', '财务');
-- 物料特征参数
call role_permission_add('/product-management/auxiliary-attr', '财务');
-- 单位配置
call role_permission_add('/material-config/unit-config', '财务');
-- 物料类型配置
call role_permission_add('/material-config/material-type-config', '财务');
-- 物料扩展字段
call role_permission_add('/material-config/extend-config', '财务');
-- 物料附加属性
call role_permission_add('/material-config/material-property', '财务');
-- BOM
call role_permission_add('/product-management/bom', '财务');
-- BOM模板
call role_permission_add('/product-management/bomTemplate', '财务');
-- 替代方案
call role_permission_add('/product-management/replace-scheme', '财务');
-- 包装方案
call role_permission_add('/packageManagement/scheme', '财务');

-- **工艺管理
-- 工序定义
call role_permission_add('/product-management/procedure', '财务');
-- 工序检验项定义
call role_permission_add('/product-management/process-inspection-item', '财务');
-- 工艺
call role_permission_add('/product-management/technology', '财务');
-- 工艺模板
call role_permission_add('/product-management/technologyTemplate', '财务');

-- **零散
-- 消息通知配置
call role_permission_add('/system_settings/circulation-notice-config', '财务');
-- 编码规则
call role_permission_add('/documents-config/num-rule', '财务');
-- 单据回退
call role_permission_add('/documents-config/return-order', '财务');
-- 工资计算
call role_permission_add('/trace/valuation-cal', '财务');

