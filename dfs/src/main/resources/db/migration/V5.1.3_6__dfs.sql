-- 软件参数重命名，投产配置的 "同一产线是否允许多张工单投产"改成"同一生产基本单元(制造单元/班组/设备)是否允许多张工单投产"
UPDATE `dfs_business_config_value` SET `value_name` = '同一生产基本单元(制造单元/班组/设备)是否允许多张工单投产',
                                       `option_values` = '[{\"value\":true,\"label\":\"允许\"},{\"value\":false,\"label\":\"不允许\"}]'
                                   WHERE `value_full_path_code` = 'production.workOrderConfig.workOrderPutIntoProductionConfig.concurrent';