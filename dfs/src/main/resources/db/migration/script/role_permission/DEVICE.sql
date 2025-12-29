-- **设备维保
-- ****角色：设备****
-- 维修工单
call role_permission_add('/equipment-management/warranty', '设备');
-- 设备检查项目组
call role_permission_add('/equipment-management/equipment-checked/team', '设备');
-- 设备检查项目
call role_permission_add('/equipment-management/equip-checked/equipCheckProject', '设备');
-- 设备检查方案
call role_permission_add('/equipment-management/equip-checked/equipCheckPlan', '设备');
-- 巡检计划
call role_permission_add('/equipment-management/deviceInspection/index', '设备');
-- 点检计划
call role_permission_add('/equipment-management/deviceDetection/index', '设备');
-- 保养计划
call role_permission_add('/equipment-management/deviceMaintenance/index', '设备');
-- 维保班组
call role_permission_add('/equipment-management/maintainGroup', '设备');

-- **设备管理
-- 设备台账
call role_permission_add('/equipment/device', '设备');
-- 设备类型
call role_permission_add('/equipment/equipment-model', '设备');
-- 工装
call role_permission_add('/equipment/technology-device', '设备');
-- 采集设备
call role_permission_add('/equipment/test-equipment', '设备');
-- 终端设备
call role_permission_add('/equipment/station-machine', '设备');

-- **告警作业
-- 告警定义
call role_permission_add('/alarm/alarmIDDefine', '设备');
-- 告警设置
call role_permission_add('/alarm/config', '设备');
-- 告警列表
call role_permission_add('/alarm/list', '设备');
-- 历史告警
call role_permission_add('/alarm/historyAlarm', '设备');
-- 告警转工单
call role_permission_add('/equipment-management/alarmToOrder', '设备');
-- 事件定义
call role_permission_add('/alarm/event-definition', '设备');
-- 事件记录
call role_permission_add('/alarm/event-record', '设备');

-- **能耗管理
-- 能源信息
call role_permission_add('/energy-consumption-management/energy-information', '设备');
-- 用电时段管理
call role_permission_add('/energy-consumption-management/time-period-management', '设备');