-- ================================================数据迁移脚本=======================================================
-- ================================================数据迁移脚本=======================================================
-- ================================================数据迁移脚本=======================================================
-- ================================================数据迁移脚本=======================================================
-- ================================================数据迁移脚本=======================================================
-- ================================================数据迁移脚本=======================================================
-- 工单每天
INSERT INTO `dfs_metrics`.`dfs_metrics_work_order_daily` (
    `id`,`work_order_number`, `plan_quantity`, `produce_quantity`, `inspection_quantity`,
    `unqualified_quantity`, `inbound_quantity`, `direct_access_quantity`, `start_work_time`,
    `working_people_quantity`, `actual_working_hour`, `theory_working_hour`, `qualified_rate`,
    `product_efficiency_rate`, `achievements`, `repair_quantity`, `repair_qualified_quantity`,
    `repair_quantity_rate`, `record_date`, `time`, `work_center_id`, `work_center_name`,
    `material_code`, `material_name`, `unqualified_record_quantity`, `unqualified_record_item_quantity`,
    `flow_code_report_quantity`, `human_working_hour`, `resource_working_hour`, `work_center_type`,
    `production_basic_unit_id`, `production_basic_unit_name`
)
SELECT
    `id`,`work_order_number`, `plan_quantity`, `produce_quantity`, `inspection_quantity`,
    `unqualified_quantity`, `inbound_quantity`, `direct_access_quantity`, `start_work_time`,
    `working_people_quantity`, `actual_working_hour`, `theory_working_hour`, `qualified_rate`,
    `product_efficiency_rate`, `achievements`, `repair_quantity`, `repair_qualified_quantity`,
    `repair_quantity_rate`, `record_date`, `time`, `work_center_id`, `work_center_name`,
    `material_code`, `material_name`, `unqualified_record_quantity`, `unqualified_record_item_quantity`,
    `flow_code_report_quantity`, `human_working_hour`, `resource_working_hour`, `work_center_type`,
    `production_basic_unit_id`, `production_basic_unit_name`
FROM `dfs_metrics`.`dfs_metrics_work_order_daily_old`
WHERE record_date <= CURDATE() - INTERVAL 2 DAY;



-- 工单每小时
INSERT INTO `dfs_metrics`.`dfs_metrics_work_order_10min` (
    `id`,
    `work_order_number`,
    `record_time`,
    `produce_quantity`,
    `unqualified_quantity`,
    `unqualified_record_quantity`,
    `input_quantity`,
    `direct_access_quantity`,
    `working_people_quantity`,
    `time`,
    `unqualified_record_item_quantity`,
    `material_code`,
    `material_name`,
    `work_center_type`,
    `production_basic_unit_id`,
    `production_basic_unit_name`
)
SELECT
    `id`,
    `work_order_number`,
    `record_time`,
    `produce_quantity`,
    `unqualified_quantity`,
    `unqualified_record_quantity`,
    `input_quantity`,
    `direct_access_quantity`,
    `working_people_quantity`,
    `time`,
    `unqualified_record_item_quantity`,
    `material_code`,
    `material_name`,
    `work_center_type`,
    `production_basic_unit_id`,
    `production_basic_unit_name`
FROM `dfs_metrics`.`dfs_metrics_work_order_10min_old`
WHERE `record_time` > '2025-05-01' AND `record_time` <= CURDATE() - INTERVAL 1 DAY ;



-- 设备oee
INSERT INTO `dfs_metrics`.`dfs_metrics_device_oee` (
    `id`,
    `device_id`,
    `theoretical_speed`,
    `amount`,
    `unqualified`,
    `run_time`,
    `load_time`,
    `yield`,
    `performance`,
    `time_efficiency`,
    `oee`,
    `record_date`,
    `create_time`,
    `update_time`,
    `device_name`,
    `plan_quantity`,
    `plan_achievement_rate`,
    `theory_working_hour`
)
SELECT
    `id`,
    `device_id`,
    `theoretical_speed`,
    `amount`,
    `unqualified`,
    `run_time`,
    `load_time`,
    `yield`,
    `performance`,
    `time_efficiency`,
    `oee`,
    `record_date`,
    `create_time`,
    `update_time`,
    `device_name`,
    `plan_quantity`,
    `plan_achievement_rate`,
    `theory_working_hour`
FROM `dfs_metrics`.`dfs_metrics_device_oee_old`
WHERE `record_date` <= CURDATE() - INTERVAL 2 DAY;

-- 生产日汇总-按生产订单
INSERT INTO `dfs_metrics`.`dfs_metrics_product_order_daily` (
    `id`, `product_order_id`, `product_order_number`, `record_date`, `end_plan_quantity`,
    `end_unqualified_quantity`, `end_produce_quantity`, `end_qualified_rate`, `plan_quantity`,
    `unqualified_quantity`, `produce_quantity`, `qualified_rate`, `time`, `material_code`,
    `material_name`, `end_unqualified_record_item_quantity`, `unqualified_record_quantity`,
    `unqualified_record_item_quantity`, `end_unqualified_record_quantity`
)
SELECT
    `id`, `product_order_id`, `product_order_number`, `record_date`, `end_plan_quantity`,
    `end_unqualified_quantity`, `end_produce_quantity`, `end_qualified_rate`, `plan_quantity`,
    `unqualified_quantity`, `produce_quantity`, `qualified_rate`, `time`, `material_code`,
    `material_name`, `end_unqualified_record_item_quantity`, `unqualified_record_quantity`,
    `unqualified_record_item_quantity`, `end_unqualified_record_quantity`
FROM `dfs_metrics`.`dfs_metrics_product_order_daily_old`
WHERE record_date <= CURDATE() - INTERVAL 2 DAY;