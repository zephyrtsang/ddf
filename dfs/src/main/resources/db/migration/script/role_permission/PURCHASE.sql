-- ****角色：采购****
-- **供应链协同
-- 采购订单
call role_permission_add('/supply-chain-collaboration/procurement-management/purchasing-list', '采购');
-- 采购收料单
call role_permission_add('/supply-chain-collaboration/procurement-management/delivery-order', '采购');
-- 采购退料
call role_permission_add('/supply-chain-collaboration/procurement-management/return-order', '采购');
-- 采购需求单
call role_permission_add('/supply-chain-collaboration/procurement-management/purchasing-demand', '采购');
-- 物料需求分析
call role_permission_add('/supply-chain-collaboration/procurement-management/materialAnalysis', '采购');
-- 采购退料申请
call role_permission_add('/supply-chain-collaboration/procurement-management/purchase-material-return-application', '采购');
-- 采购合同
call role_permission_add('/contract-management/purchase-contract', '采购');
-- 供应商档案
call role_permission_add('/supply-chain-collaboration/procurement-management/supplier-profile', '采购');
-- 供应商物料清单
call role_permission_add('/supply-chain-collaboration/procurement-management/supplyList', '采购');

-- **生产追溯
-- 生产订单追溯
call role_permission_add('/trace/order', '采购');
-- 销售订单追溯
call role_permission_add('/trace/saleOrder-trace', '采购');
-- 工单追溯
call role_permission_add('/trace/work-order', '采购');
-- 单品追溯
call role_permission_add('/trace/single-product', '采购');
-- 物料追溯
call role_permission_add('/trace/feed-record', '采购');
-- 设备追溯
call role_permission_add('/trace/device-trace', '采购');
-- 物料条码
call role_permission_add('/identification-center/material-identification', '采购');

-- **产品定义
-- 物料
call role_permission_add('/product-management/supplies', '采购');
-- 物料特征参数
call role_permission_add('/product-management/auxiliary-attr', '采购');
-- 单位配置
call role_permission_add('/material-config/unit-config', '采购');
-- 物料类型配置
call role_permission_add('/material-config/material-type-config', '采购');
-- 物料扩展字段
call role_permission_add('/material-config/extend-config', '采购');
-- 物料附加属性
call role_permission_add('/material-config/material-property', '采购');
-- BOM
call role_permission_add('/product-management/bom', '采购');
-- BOM模板
call role_permission_add('/product-management/bomTemplate', '采购');
-- 替代方案
call role_permission_add('/product-management/replace-scheme', '采购');
-- 包装方案
call role_permission_add('/packageManagement/scheme', '采购');

-- **工艺管理
-- 工序定义
call role_permission_add('/product-management/procedure', '采购');
-- 工序检验项定义
call role_permission_add('/product-management/process-inspection-item', '采购');
-- 工艺
call role_permission_add('/product-management/technology', '采购');
-- 工艺模板
call role_permission_add('/product-management/technologyTemplate', '采购');

-- **零散
-- 消息通知配置
call role_permission_add('/system_settings/circulation-notice-config', '采购');
-- 编码规则
call role_permission_add('/documents-config/num-rule', '采购');
-- 单据回退
call role_permission_add('/documents-config/return-order', '采购');