-- ****角色：经营****
-- **生产追溯
-- 生产订单追溯
call role_permission_add('/trace/order', '经营');
-- 销售订单追溯
call role_permission_add('/trace/saleOrder-trace', '经营');
-- 工单追溯
call role_permission_add('/trace/work-order', '经营');
-- 单品追溯
call role_permission_add('/trace/single-product', '经营');
-- 物料追溯
call role_permission_add('/trace/feed-record', '经营');
-- 设备追溯
call role_permission_add('/trace/device-trace', '经营');
-- 物料条码
call role_permission_add('/identification-center/material-identification', '经营');

-- **市场销售
-- 销售订单
call role_permission_add('/supply-chain-collaboration/order-model/salesOrder', '经营');
-- 出货申请
call role_permission_add('/supply-chain-collaboration/order-model/shipment_application', '经营');
-- 销售发货
call role_permission_add('/supply-chain-collaboration/order-model/deliver_goods', '经营');
-- 销售退货单
call role_permission_add('/supply-chain-collaboration/order-model/sales_returns', '经营');
-- 销售合同
call role_permission_add('/contract-management/sale-contract', '经营');
-- 条款管理
call role_permission_add('/documents-config/clause', '经营');
-- 客户档案
call role_permission_add('/supply-chain-collaboration/order-model/clientFile', '经营');
-- 客户物料清单
call role_permission_add('/supply-chain-collaboration/order-model/customer-material-list', '经营');
-- 销售看板
call role_permission_add('/order-model/saleReport', '经营');
-- 销售订单透明
call role_permission_add('/trace/order-transparency', '经营');

-- **供应链协同
-- 采购订单
call role_permission_add('/supply-chain-collaboration/procurement-management/purchasing-list', '经营');
-- 采购收料单
call role_permission_add('/supply-chain-collaboration/procurement-management/delivery-order', '经营');
-- 采购退料
call role_permission_add('/supply-chain-collaboration/procurement-management/return-order', '经营');
-- 采购需求单
call role_permission_add('/supply-chain-collaboration/procurement-management/purchasing-demand', '经营');
-- 物料需求分析
call role_permission_add('/supply-chain-collaboration/procurement-management/materialAnalysis', '经营');
-- 采购退料申请
call role_permission_add('/supply-chain-collaboration/procurement-management/purchase-material-return-application', '经营');
-- 采购合同
call role_permission_add('/contract-management/purchase-contract', '经营');
-- 供应商档案
call role_permission_add('/supply-chain-collaboration/procurement-management/supplier-profile', '经营');
-- 供应商物料清单
call role_permission_add('/supply-chain-collaboration/procurement-management/supplyList', '经营');

-- **生产计划
-- 生产订单
call role_permission_add('/order-model/product-order', '经营');
-- 生产订单用料清单
call role_permission_add('/order-model/production-materials', '经营');
-- 辅助计划
call role_permission_add('/order-model/auxiliary_plan', '经营');
-- 工单排产
call role_permission_add('/order-model/work-schedule-production', '经营');

-- **委外管理
-- 委外订单
call role_permission_add('/supply-chain-collaboration/outsourcingManagement/outsourcingOrder', '经营');
-- 委外订单用料清单
call role_permission_add('/supply-chain-collaboration/outsourcingManagement/outsourcingMaterialOrder', '经营');
-- 委外发料单
call role_permission_add('/supply-chain-collaboration/outsourcingManagement/outsourcingIssueMaterial', '经营');
-- 委外订单收货单
call role_permission_add('/supply-chain-collaboration/outsourcingManagement/outsourcingReceiptOrder', '经营');
-- 委外订单退货单
call role_permission_add('/supply-chain-collaboration/outsourcingManagement/outsourcingReturnOrder', '经营');

-- **生产作业
-- 生产工单
call role_permission_add('/workorder-model/production-workorder', '经营');
-- 生产工单用料清单
call role_permission_add('/order-model/workOrder-materials', '经营');
-- 作业工单
call role_permission_add('/assignment-model/home-workorder', '经营');
-- 包装工单
call role_permission_add('/order-model/package-order', '经营');
-- 生产看板
call role_permission_add('/workorder-model/product-report/index', '经营');
-- 生产工单报工记录
call role_permission_add('/workorder-model/production-records', '经营');
-- 作业工单报工记录
call role_permission_add('/assignment-model/workorder-records', '经营');
-- 包装记录
call role_permission_add('/trace/package-record', '经营');
-- 生产上工记录
call role_permission_add('/workorder-model/workorderAttendanceRecords', '经营');
-- 工资计算
call role_permission_add('/trace/valuation-cal', '经营');

-- **现场管理
-- 物料站位表
call role_permission_add('/smt-management/material-station', '经营');
-- 工单站位表
call role_permission_add('/smt-management/order-station', '经营');
-- Feeder管理
call role_permission_add('/smt-management/feederManage', '经营');
-- 拼码管理
call role_permission_add('/smt-management/combine-management', '经营');
-- 上料防错
call role_permission_add('/workorder-model/feed-to-prevent-errors', '经营');
-- BOSA管理
call role_permission_add('/smt-management/bosaManagement', '经营');
-- log管理
call role_permission_add('/smt-management/logManagement', '经营');
-- 老化管理
call role_permission_add('/smt-management/aging-management', '经营');
-- 废料管理
call role_permission_add('/smt-management/scrap-material-management', '经营');
-- 电芯数据管理
call role_permission_add('/battery-management/cellDataManagement', '经营');

-- **产线质检
-- 不良定义
call role_permission_add('/facility-quality/processQuality/qualityDefinition', '经营');
-- 质检方案
call role_permission_add('/facility-quality/quality-inspection/paln', '经营');
-- 质检记录
call role_permission_add('/facility-quality/processQuality/qualityRecord', '经营');
-- 维修定义
call role_permission_add('/facility-maintain/reworkQuality/define', '经营');
-- 维修方案
call role_permission_add('/facility-maintain/reworkQuality/maintainPlan/project', '经营');
-- 维修记录
call role_permission_add('/facility-maintain/reworkQuality', '经营');

-- **设备维保
-- 维修工单
call role_permission_add('/equipment-management/warranty', '经营');
-- 设备检查项目组
call role_permission_add('/equipment-management/equipment-checked/team', '经营');
-- 设备检查项目
call role_permission_add('/equipment-management/equip-checked/equipCheckProject', '经营');
-- 设备检查方案
call role_permission_add('/equipment-management/equip-checked/equipCheckPlan', '经营');
-- 巡检计划
call role_permission_add('/equipment-management/deviceInspection/index', '经营');
-- 点检计划
call role_permission_add('/equipment-management/deviceDetection/index', '经营');
-- 保养计划
call role_permission_add('/equipment-management/deviceMaintenance/index', '经营');
-- 维保班组
call role_permission_add('/equipment-management/maintainGroup', '经营');

-- **设备管理
-- 设备台账
call role_permission_add('/equipment/device', '经营');
-- 设备类型
call role_permission_add('/equipment/equipment-model', '经营');
-- 工装
call role_permission_add('/equipment/technology-device', '经营');
-- 采集设备
call role_permission_add('/equipment/test-equipment', '经营');
-- 终端设备
call role_permission_add('/equipment/station-machine', '经营');

-- **告警作业
-- 告警定义
call role_permission_add('/alarm/alarmIDDefine', '经营');
-- 告警设置
call role_permission_add('/alarm/config', '经营');
-- 告警列表
call role_permission_add('/alarm/list', '经营');
-- 历史告警
call role_permission_add('/alarm/historyAlarm', '经营');
-- 告警转工单
call role_permission_add('/equipment-management/alarmToOrder', '经营');
-- 事件定义
call role_permission_add('/alarm/event-definition', '经营');
-- 事件记录
call role_permission_add('/alarm/event-record', '经营');

-- **能耗管理
-- 能源信息
call role_permission_add('/energy-consumption-management/energy-information', '经营');
-- 用电时段管理
call role_permission_add('/energy-consumption-management/time-period-management', '经营');

-- **产品定义
-- 物料
call role_permission_add('/product-management/supplies', '经营');
-- 物料特征参数
call role_permission_add('/product-management/auxiliary-attr', '经营');
-- 单位配置
call role_permission_add('/material-config/unit-config', '经营');
-- 物料类型配置
call role_permission_add('/material-config/material-type-config', '经营');
-- 物料扩展字段
call role_permission_add('/material-config/extend-config', '经营');
-- 物料附加属性
call role_permission_add('/material-config/material-property', '经营');
-- BOM
call role_permission_add('/product-management/bom', '经营');
-- BOM模板
call role_permission_add('/product-management/bomTemplate', '经营');
-- 替代方案
call role_permission_add('/product-management/replace-scheme', '经营');
-- 包装方案
call role_permission_add('/packageManagement/scheme', '经营');

-- **工艺管理
-- 工序定义
call role_permission_add('/product-management/procedure', '经营');
-- 工序检验项定义
call role_permission_add('/product-management/process-inspection-item', '经营');
-- 工艺
call role_permission_add('/product-management/technology', '经营');
-- 工艺模板
call role_permission_add('/product-management/technologyTemplate', '经营');

-- **工序巡检
-- 工序巡检计划
call role_permission_add('/inspection-manage/process/plan', '经营');
-- 工序巡检项目
call role_permission_add('/inspection-manage/process/item', '经营');
-- 工序巡检方案
call role_permission_add('/inspection-manage/process/scheme', '经营');
-- 工序巡检记录
call role_permission_add('/inspection-manage/process/inspect', '经营');

-- **产品检验
-- 抽样方案
call role_permission_add('/inspection-manage/qms-product-inspection/samplePlane', '经营');
-- 检验项目
call role_permission_add('/inspection-manage/qms-product-inspection/project', '经营');
-- 检验方案
call role_permission_add('/inspection-manage/qms-product-inspection/scheme', '经营');
-- 检验单
call role_permission_add('/inspection-manage/qms-product-inspection/productInspection', '经营');
-- 质量看板
call role_permission_add('/inspection-manage/qms-product-inspection/productionQualityReport', '经营');
-- 缺陷定义
call role_permission_add('/inspection-manage/qms-product-inspection/defect', '经营');
-- 缺陷原因
call role_permission_add('/inspection-manage/qms-product-inspection/defectReason', '经营');
-- 缺陷结果
call role_permission_add('/inspection-manage/qms-product-inspection/defectResult', '经营');
-- 缺陷绑定
call role_permission_add('/inspection-manage/aftersale-inspection/defectBound', '经营');

-- **工厂建模
-- 公司信息
call role_permission_add('/factory-model/companyInfo/index', '经营');
-- 工厂模型
call role_permission_add('/factory-model/product-model/index', '经营');
-- 厂区
call role_permission_add('/factory-model/factory-area', '经营');
-- 车间
call role_permission_add('/factory-model/workshop', '经营');
-- 工作中心
call role_permission_add('/factory-model/work-center', '经营');
-- 制造单元
call role_permission_add('/factory-model/product-line', '经营');
-- 工位
call role_permission_add('/factory-model/station', '经营');
-- 班组
call role_permission_add('/factory-model/team', '经营');
-- 业务单元
call role_permission_add('/factory-model/business-unit', '经营');

-- **工作中心
-- 工作日历
call role_permission_add('/production-config/workCalendar/worksCalendar', '经营');
-- 班次配置
call role_permission_add('/production-config/flight-config', '经营');
-- 产能列表
call role_permission_add('/production-config/capacityList', '经营');
-- 消息通知配置
call role_permission_add('/system_settings/circulation-notice-config', '经营');
-- 工位机工位设置
call role_permission_add('/system_settings/app-permission-config', '经营');
-- 工资配置
call role_permission_add('/production-config/valuation-config', '经营');
-- 岗位管理
call role_permission_add('/base-info/post-manager', '经营');

-- **标识中心
-- 编码规则
call role_permission_add('/documents-config/num-rule', '经营');
-- 扫码规则
call role_permission_add('/documents-config/scan-rule', '经营');
-- 解码规则
call role_permission_add('/documents-config/decode-rule', '经营');
-- 标签管理
call role_permission_add('/label-manage/labelRules', '经营');

-- **任务中心
-- 单据回退
call role_permission_add('/documents-config/return-order', '经营');
-- 操作日志
call role_permission_add('/system/operation', '经营');
-- 单据下推配置
call role_permission_add('/system_settings/orderPushDownConf', '经营');
-- 审批配置
call role_permission_add('/documents-config/approveConfig', '经营');
-- 表单配置
call role_permission_add('/system_settings/form-config/appFieldRuleConf', '经营');

-- **指标中心
-- 工厂指标
call role_permission_add('/target/factoryTarget', '经营');
-- 演示数据配置
call role_permission_add('/system_settings/demo-data-config', '经营');

-- **用户中心
-- 角色业务权限
call role_permission_add('/base-info/role-permission', '经营');
-- 用户管理
call role_permission_add('/base-info/user', '经营');
-- 组织机构
call role_permission_add('/base-info/organization', '经营');

-- **配置中心
-- 软件参数配置
call role_permission_add('/system_settings/BusinessConfiguration', '经营');
-- 白牌设置
call role_permission_add('/system_settings/whiteCardSetting', '经营');
-- 模型初始化
call role_permission_add('/system_settings/init-config', '经营');
