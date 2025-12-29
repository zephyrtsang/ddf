package com.yelink.dfs.service.impl.metrics;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.dfs.constant.common.config.TableColumnDefineEnum;
import com.yelink.dfs.constant.sys.TableFieldTypeEnum;
import com.yelink.dfs.entity.common.TableEntity;
import com.yelink.dfs.entity.sys.vo.TableColumnVO;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceConsumptionDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceStateDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsEndMaterialDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsEndMaterialEntity;
import com.yelink.dfs.entity.target.metrics.MetricsExceptionClassifyDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsExceptionClassifyMonthlyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsIncomingInspectionDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsIncreaseBaseWeeklyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsIncreaseOrderWeeklyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsLineDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsLineMaterialDefectDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsLineMonthlyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsMaintainLineDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsMaintainMonthlyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsMaintainTeamDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsMaterialTraceDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsProcedureHourlyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsQualityDefectDistributionDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsQualityLineMaterialDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsQualityLineMaterialDefectDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsQualityProductOrderDefectDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsStaffDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsStaffWorkOrderDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsTeamDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsTopDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsTopWorkOrderEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkCenterMonthlyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderBasicUnitDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderProcedureEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderSummaryMonthlyEntity;
import com.yelink.dfs.mapper.sys.TableMapper;
import com.yelink.dfs.service.sys.TableService;
import com.yelink.metrics.core.MetricsUtils;
import jakarta.annotation.Resource;
import jodd.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Metrics表配置补充器
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Deprecated
public class MetricsTableConfigInitializer implements ApplicationRunner {

    private final TableService tableService;
    @Resource
    private MetricsTableConfigInitializer metricsTableConfigInitializer;
    private final TableMapper tableMapper;
    private static final String TABLE_SCHEMA = "dfs_metrics";
    public static final List<Class<?>> TARGET_CLASSES = Arrays.asList(
            // 销售订单
//            MetricsSaleOrderMaterialDailyEntity.class,
//            MetricsSaleOrderMaterialEntity.class,
//            MetricsSaleOrderSummaryDailyEntity.class,
//            MetricsSaleOrderSummaryMonthlyEntity.class,
            // 生产订单
//            MetricsProductOrderProcedureEntity.class,
//            MetricsProductOrderEntity.class,
//            MetricsProductOrderDailyEntity.class,
//            MetricsProductOrderMonthlyEntity.class,
//            MetricsProductOrderSummaryMonthlyEntity.class,
            // 工单
            MetricsWorkOrderEntity.class,
//            MetricsWorkOrderDailyEntity.class,
//            MetricsWorkOrderHourlyEntity.class,
//            MetricsWorkOrder10minEntity.class,
            MetricsWorkOrderProcedureEntity.class,
            MetricsWorkOrderBasicUnitDailyEntity.class,
            MetricsWorkOrderSummaryMonthlyEntity.class,
            // 产线
            MetricsLineDailyEntity.class,
            MetricsLineMaterialDefectDailyEntity.class,
            MetricsLineMonthlyEntity.class,
            // 设备
            MetricsDeviceStateDailyEntity.class,
            MetricsDeviceOeeEntity.class,
            MetricsDeviceConsumptionDailyEntity.class,
            // 班组
            MetricsTeamDailyEntity.class,
            // 物料
            MetricsEndMaterialDailyEntity.class,
            MetricsEndMaterialEntity.class,
            MetricsMaterialTraceDailyEntity.class,
            // 质量
            MetricsQualityLineMaterialDailyEntity.class,
            MetricsQualityLineMaterialDefectDailyEntity.class,
            MetricsIncomingInspectionDailyEntity.class,
            MetricsQualityProductOrderDefectDailyEntity.class,
            MetricsQualityDefectDistributionDailyEntity.class,
            // 维修
            MetricsMaintainLineDailyEntity.class,
            MetricsMaintainTeamDailyEntity.class,
            MetricsMaintainMonthlyEntity.class,
            // 排行
            MetricsTopDailyEntity.class,
            MetricsTopWorkOrderEntity.class,
            // 工序
            MetricsProcedureHourlyEntity.class,
            // 人员
            MetricsStaffDailyEntity.class,
            MetricsStaffWorkOrderDailyEntity.class,
            // 工厂
            MetricsIncreaseBaseWeeklyEntity.class,
            MetricsIncreaseOrderWeeklyEntity.class,
            MetricsWorkCenterMonthlyEntity.class,
            // 异常
            MetricsExceptionClassifyDailyEntity.class,
            MetricsExceptionClassifyMonthlyEntity.class
    );

    private static final List<String> TIME_DIMENSION_SET = Arrays.asList("record_time", "record_date", "record_month");


    /**
     * 插入缺失列
     *
     * @param entityClasses 类列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void supplementMetricsTableConfig(List<? extends Class<?>> entityClasses) {
        List<TableEntity> configsToAdd = supplementMetricsTableConfigInner(entityClasses);
        if (!CollUtil.isEmpty(configsToAdd)) {
            log.info("发现{}个字段配置需要补充", configsToAdd.size());
            tableService.saveBatch(configsToAdd);
        } else {
            log.info("所有字段配置均已存在，无需补充");
        }
    }

    private List<TableEntity> supplementMetricsTableConfigInner(List<? extends Class<?>> entityClasses) {
        if (CollUtil.isEmpty(entityClasses)) {
            return Collections.emptyList();
        }
        // 获取所有需要处理的表名
        List<String> tableNames = entityClasses.stream()
                .map(clazz -> clazz.getAnnotation(TableName.class))
                .filter(Objects::nonNull)
                .map(TableName::value)
                .collect(Collectors.toList());

        // 获取现有配置
        List<TableEntity> existingConfigs = tableService.lambdaQuery()
                .eq(TableEntity::getTableSchema, TABLE_SCHEMA)
                .in(TableEntity::getTableName, tableNames)
                .list();

        // 按表名分组现有配置
        Map<String, List<TableEntity>> existingConfigMap = existingConfigs.stream()
                .collect(Collectors.groupingBy(TableEntity::getTableName));


        // 遍历每个Entity类检查配置
        List<TableEntity> configsToAdd = new ArrayList<>();
        for (Class<?> entityClass : entityClasses) {
            TableName tableNameAnnotation = entityClass.getAnnotation(TableName.class);
            if (tableNameAnnotation == null) {
                continue;
            }

            String tableName = tableNameAnnotation.value();
            List<TableEntity> tableConfigs = existingConfigMap.getOrDefault(tableName, new ArrayList<>());
            Map<String, TableEntity> fieldConfigMap = tableConfigs.stream()
                    .collect(Collectors.toMap(TableEntity::getFieldCode, config -> config));

            // 获取表注释
            String tableRemark = getTableRemark(tableName);
            Map<String, String> nameCommentMap = tableMapper.getColumnMetaDate(TABLE_SCHEMA, tableName).stream().collect(Collectors.toMap(TableColumnVO::getColumnName, TableColumnVO::getColumnComment));
            // 获取类的所有字段
            List<Field> fields = MetricsUtils.getAllInstanceFieldsParentFirst(entityClass);
            for (Field field : fields) {
                TableField tableField = field.getAnnotation(TableField.class);
                // 跳过不需要映射到数据库的字段
                if (tableField == null || !tableField.exist()) {
                    continue;
                }

                String fieldCode = getFieldCode(field);
                if (fieldCode != null && !fieldConfigMap.containsKey(fieldCode)) {
                    // 该字段在配置表中不存在，需要添加
                    String fieldComment = nameCommentMap.get(fieldCode);
                    configsToAdd.add(createTableConfig(tableName, tableRemark, field, fieldCode, fieldComment));
                }
            }
        }
        return configsToAdd;
    }

    @Transactional(rollbackFor = Exception.class)
    public void supplementMetricsTableConfigColumn(List<? extends Class<?>> entityClasses) {
        List<TableEntity> existingConfigs = supplementMetricsTableConfigColumnInner(entityClasses);
        updateConfig(existingConfigs);
    }

    private List<TableEntity> supplementMetricsTableConfigColumnInner(List<? extends Class<?>> entityClasses) {
        if (CollUtil.isEmpty(entityClasses)) {
            return Collections.emptyList();
        }
        // 获取所有需要处理的表名
        List<String> tableNames = entityClasses.stream()
                .map(clazz -> clazz.getAnnotation(TableName.class))
                .filter(Objects::nonNull)
                .map(TableName::value)
                .collect(Collectors.toList());
        // 获取现有配置
        return tableService.lambdaQuery()
                .eq(TableEntity::getTableSchema, TABLE_SCHEMA)
                .in(TableEntity::getTableName, tableNames)
                .ne(TableEntity::getFieldCode, "id")
                .list();
    }

    private void updateConfig(List<TableEntity> existingConfigs) {
        for (TableEntity config : existingConfigs) {
            String fieldRemark = config.getFieldRemark();
            // 备注包含"附属信息"， 则认为就是附属信息
            if(StrUtil.isNotBlank(fieldRemark) && fieldRemark.contains(TableColumnDefineEnum.ATTACHMENT.getName())) {
                config.setFieldDefine(TableColumnDefineEnum.ATTACHMENT);
            }
            // 备注包含"维度"， 则认为就是维度
            else if(StrUtil.isNotBlank(fieldRemark) && fieldRemark.contains(TableColumnDefineEnum.DIMENSION.getName())) {
                config.setFieldDefine(TableColumnDefineEnum.DIMENSION);
            }
            // 备注包含"指标"， 则认为就是指标
            else if(StrUtil.isNotBlank(fieldRemark) && fieldRemark.contains(TableColumnDefineEnum.TARGET.getName())) {
                config.setFieldDefine(TableColumnDefineEnum.TARGET);
            }
            if (config.getFieldDefine() == null) {
                config.setFieldDefine(buildFieldDefine(config.getFieldCode()));
            }
            if (config.getFieldRemark() == null) {
                config.setFieldRemark(buildFieldRemark(config));
            }
        }
        tableService.updateBatchById(existingConfigs);
    }



    /**
     * 获取字段的数据库列名
     */
    private String getFieldCode(Field field) {
        TableField tableField = field.getAnnotation(TableField.class);
        if (tableField != null) {
            return Optional.ofNullable(tableField.value()).map(e -> e.replaceAll("`", "")).orElse(null);
        }
        // 如果没有TableField注解，使用字段名的下划线形式
        return StrUtil.toUnderlineCase(field.getName());
    }

    /**
     * 从information_schema获取表注释
     */
    private String getTableRemark(String tableName) {
        return tableMapper.getTableComment(TABLE_SCHEMA, tableName);
    }

    /**
     * 创建字段配置
     */
    private TableEntity createTableConfig(String tableName, String tableRemark, Field field, String fieldCode, String fieldComment) {
        // 根据字段类型判断数据库字段类型
        TableFieldTypeEnum fieldType = getFieldType(field.getType());
        String fieldName = fieldCode;
        String fieldRemark = null;
        if(StringUtil.isNotBlank(fieldComment)) {
            String[] splitComment = splitComment(fieldComment);
            fieldName = splitComment[0];
            fieldRemark = splitComment[1];
        }

        TableEntity r = TableEntity.builder()
                .tableSchema(TABLE_SCHEMA)
                .tableName(tableName)
                .tableRemark(tableRemark)
                .fieldCode(fieldCode)
                .fieldName(fieldName)
                .fieldType(fieldType.getType())
                .fieldLength(fieldType.getDefaultLength())
                .fieldPoint(fieldType.getDefaultPoint())
                .fieldRemark(fieldRemark)
                .fieldDefine(buildFieldDefine(fieldCode))
                .build();
        if (r.getFieldRemark() == null) {
            r.setFieldRemark(buildFieldRemark(r));
        }
        return r;
    }


    /**
     * 获取字段定义类型
     */
    private TableColumnDefineEnum buildFieldDefine(String fieldCode) {
        if (TIME_DIMENSION_SET.contains(fieldCode)) {
            return TableColumnDefineEnum.TIME_DIMENSION;

        } else if ( fieldCode.endsWith("id")
                || fieldCode.endsWith("code")
                || fieldCode.endsWith("number")
                || fieldCode.endsWith("business_unit_name")
        ) {
            return TableColumnDefineEnum.DIMENSION;

        } else if (fieldCode.endsWith("quantity")
                || fieldCode.endsWith("rate")
                || fieldCode.endsWith("count")
                || fieldCode.endsWith("hour")
                || fieldCode.endsWith("per")
                || fieldCode.endsWith("capacity")
                || fieldCode.endsWith("hours")
                || fieldCode.endsWith("rank")
                || fieldCode.endsWith("duration_h")
                || fieldCode.endsWith("duration_m")
                || fieldCode.endsWith("_consumption")
                || fieldCode.endsWith("average_delivered_period")
                || fieldCode.endsWith("average_delay_day")
        ) {
            return TableColumnDefineEnum.TARGET;

        } else {
            return TableColumnDefineEnum.ATTACHMENT;
        }
    }
    private String buildFieldRemark(TableEntity tableColumn) {
        if(TIME_DIMENSION_SET.contains(tableColumn.getFieldCode())) {
            String tableName = tableColumn.getTableName();
            if(tableName.contains("daily")) {
                return "日期，数据库实际值为yyyy-MM-dd";
            }
            if(tableName.contains("monthly")) {
                return "月份，数据库实际值为yyyy-MM-01";
            }
            if(tableName.contains("hourly") || tableName.contains("10min")) {
                return "小时及以下，数据库实际值为yyyy-MM-dd HH:mm:ss";
            }
        }
        return null;
    }

    /**
     * 分隔注释 - 这里需要定义标准：如果是备注，用[]包起来
     * eg: "维修合格数 [没有维修结果的均算合格]" ->  "维修合格数" + "没有维修结果的均算合格"
     */
    private static String[] splitComment(String input) {
        if (input == null){
            return new String[]{"", ""};
        }
        // 将中文方括号替换为英文方括号
        String normalized = input.replace('【', '[').replace('】', ']');
        int openIndex = normalized.indexOf('[');
        int closeIndex = normalized.lastIndexOf(']');

        if (openIndex != -1 && closeIndex != -1 && closeIndex > openIndex) {
            String outside = normalized.substring(0, openIndex).trim();
            String inside = normalized.substring(openIndex + 1, closeIndex).trim();
            return new String[]{outside, inside};
        }
        // 如果没有括号，则原样返回
        return new String[]{input.trim(), ""};
    }



    /**
     * 获取字段类型
     */
    private TableFieldTypeEnum getFieldType(Class<?> fieldType) {
        if (Integer.class.isAssignableFrom(fieldType) || int.class.isAssignableFrom(fieldType)) {
            return TableFieldTypeEnum.INT;
        } else if (Double.class.isAssignableFrom(fieldType) || double.class.isAssignableFrom(fieldType)) {
            return TableFieldTypeEnum.DOUBLE;
        } else if (java.util.Date.class.isAssignableFrom(fieldType)) {
            return TableFieldTypeEnum.DATETIME;
        } else {
            return TableFieldTypeEnum.VARCHAR;
        }
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            metricsTableConfigInitializer.supplementMetricsTableConfig(TARGET_CLASSES);
            metricsTableConfigInitializer.supplementMetricsTableConfigColumn(TARGET_CLASSES);
        }catch (Exception e) {
            log.error("尝试插入/刷新指标定义异常，但不影响使用.", e);
        }
    }

    @Data
    @ToString
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TableConfigColumn {
        private List<String> defineSql;
    }

}
