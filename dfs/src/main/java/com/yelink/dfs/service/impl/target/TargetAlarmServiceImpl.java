package com.yelink.dfs.service.impl.target;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.sys.TableFieldTypeEnum;
import com.yelink.dfs.constant.sys.TableIndexTypeEnum;
import com.yelink.dfs.constant.target.OperatorEnum;
import com.yelink.dfs.constant.target.TargetAlarmRuleTypeEnum;
import com.yelink.dfs.constant.target.TargetAlarmTypeEnum;
import com.yelink.dfs.constant.target.TargetModelDataSourceTypeEnum;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.common.ApiTransformInvoker;
import com.yelink.dfs.entity.common.TableEntity;
import com.yelink.dfs.entity.common.TableIndexEntity;
import com.yelink.dfs.entity.common.TargetTableConfigVO;
import com.yelink.dfs.entity.target.TargetAlarmEntity;
import com.yelink.dfs.entity.target.TargetAlarmRuleEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetModelTableRelatedEntity;
import com.yelink.dfs.entity.target.dto.TargetAlarmAddDTO;
import com.yelink.dfs.entity.target.dto.TargetAlarmRuleDTO;
import com.yelink.dfs.entity.target.dto.TargetAlarmSelectDTO;
import com.yelink.dfs.entity.target.dto.TargetAlarmUpdateDTO;
import com.yelink.dfs.entity.target.vo.TargetAlarmVO;
import com.yelink.dfs.mapper.target.TargetAlarmMapper;
import com.yelink.dfs.service.alarm.AlarmDefinitionService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.common.TargetThresholdCommonService;
import com.yelink.dfs.service.sys.TableIndexService;
import com.yelink.dfs.service.sys.TableService;
import com.yelink.dfs.service.target.TargetAlarmRuleService;
import com.yelink.dfs.service.target.TargetAlarmService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.TargetModelTableRelatedService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.ParserSensorDataUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Service
@Slf4j
public class TargetAlarmServiceImpl extends ServiceImpl<TargetAlarmMapper, TargetAlarmEntity> implements TargetAlarmService {

    @Resource
    private TargetAlarmRuleService targetAlarmRuleService;
    @Resource
    private TargetModelService targetModelService;
    @Resource
    private AlarmDefinitionService alarmDefinitionService;
    @Resource
    private TableService tableService;
    @Resource
    private TableIndexService tableIndexService;
    @Resource
    private TargetModelTableRelatedService targetModelTableRelatedService;
    @Resource
    @Lazy
    private TargetThresholdCommonService targetThresholdCommonService;
    @Resource
    @Lazy
    private AlarmService alarmService;

    @Override
    public void detail(Integer id) {

    }

    @Override
    public List<TargetAlarmVO> getList(TargetAlarmSelectDTO dto) {
        List<TargetAlarmEntity> originTargetAlarms = this.lambdaQuery().eq(TargetAlarmEntity::getTargetName, dto.getTargetName()).list();
        List<TargetAlarmVO> targetAlarms = JacksonUtil.convertArray(originTargetAlarms, TargetAlarmVO.class);
        if(CollUtil.isNotEmpty(targetAlarms)) {
            List<String> alarmDefinitionCodes = targetAlarms.stream().map(TargetAlarmVO::getAlarmDefinitionCode).distinct().collect(Collectors.toList());
            // 查告警
            List<AlarmDefinitionEntity> alarmDefinitions = alarmDefinitionService.lambdaQuery().in(AlarmDefinitionEntity::getAlarmDefinitionCode, alarmDefinitionCodes).list();
            Map<String, AlarmDefinitionEntity> alarmDefinitionCodeMap = alarmDefinitions.stream().collect(Collectors.toMap(AlarmDefinitionEntity::getAlarmDefinitionCode, Function.identity()));

            // 查规则：子项
            List<Integer> targetAlarmIds = targetAlarms.stream().map(TargetAlarmVO::getId).collect(Collectors.toList());
            List<TargetAlarmRuleEntity> allTargetAlarmRules = targetAlarmRuleService.lambdaQuery().in(TargetAlarmRuleEntity::getTargetAlarmId, targetAlarmIds).list();
            Map<Integer, List<TargetAlarmRuleEntity>> targetAlarmIdRuleGroup = allTargetAlarmRules.stream().collect(Collectors.groupingBy(TargetAlarmRuleEntity::getTargetAlarmId));
            // 赋值
            for (TargetAlarmVO targetAlarm : targetAlarms) {
                if (StringUtils.isNotBlank(targetAlarm.getAlarmDetails())) {
                    targetAlarm.setAlarmDetailList(JacksonUtil.parseArray(targetAlarm.getAlarmDetails(), String.class));
                }
                AlarmDefinitionEntity alarmDefinition = alarmDefinitionCodeMap.get(targetAlarm.getAlarmDefinitionCode());
                if(alarmDefinition != null) {
                    targetAlarm.setAlarmDefinitionName(alarmDefinition.getAlarmDefinitionName());
                }
                List<TargetAlarmRuleEntity> targetAlarmRules = targetAlarmIdRuleGroup.getOrDefault(targetAlarm.getId(), Collections.emptyList());
                targetAlarm.setRules(JacksonUtil.convertArray(targetAlarmRules, TargetAlarmRuleDTO.class));
            }
        }
        return targetAlarms;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(TargetAlarmAddDTO dto) {
        checkDTO(dto);
        TargetAlarmEntity targetAlarm = TargetAlarmEntity.builder()
                .targetName(dto.getTargetName())
                .alarmDefinitionCode(dto.getAlarmDefinitionCode())
                .type(dto.getType())
                .build();
        if (CollUtil.isNotEmpty(dto.getAlarmDetailList())) {
            targetAlarm.setAlarmDetails(JacksonUtil.toJSONString(dto.getAlarmDetailList()));
        }
        if(dto.getType() == TargetAlarmTypeEnum.RULE) {
            targetAlarm.setRuleType(dto.getRuleType());
            this.save(targetAlarm);
            this.addTargetRules(dto, targetAlarm);
        }else {
            targetAlarm.setScript(dto.getScript());
            this.save(targetAlarm);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(TargetAlarmUpdateDTO dto) {
        TargetAlarmEntity targetAlarm = this.getById(dto.getId());
        if(targetAlarm == null) {
            throw new ResponseException("该指标告警不存在");
        }
        checkDTO(dto);
        targetAlarm.setAlarmDefinitionCode(dto.getAlarmDefinitionCode());
        targetAlarm.setType(dto.getType());
        if (CollUtil.isNotEmpty(dto.getAlarmDetailList())) {
            targetAlarm.setAlarmDetails(JacksonUtil.toJSONString(dto.getAlarmDetailList()));
        }

        removeTargetRules(targetAlarm.getId());
        if(dto.getType() == TargetAlarmTypeEnum.RULE) {
            targetAlarm.setRuleType(dto.getRuleType());
            targetAlarm.setScript(null);
            this.addTargetRules(dto, targetAlarm);
        }else {
            targetAlarm.setRuleType(null);
            targetAlarm.setScript(dto.getScript());
        }
        this.updateById(targetAlarm);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        this.removeById(id);
        targetAlarmRuleService.lambdaUpdate().eq(TargetAlarmRuleEntity::getTargetAlarmId, id).remove();
    }

    private void checkDTO(TargetAlarmAddDTO dto) {
        TargetModelEntity targetModel = targetModelService.getByTargetName(dto.getTargetName());
        if(targetModel == null) {
            throw new ResponseException("找不到指标：" + dto.getTargetName());
        }
        if(TargetModelDataSourceTypeEnum.VIEW.getCode().equals(targetModel.getDataSourceType())) {
            throw new ResponseException("视图指标不能设置告警");
        }
        // 找指标表
        TargetModelTableRelatedEntity tableRelate = targetModelTableRelatedService.lambdaQuery().eq(TargetModelTableRelatedEntity::getTargetName, dto.getTargetName()).last("limit 1").one();
        if(tableRelate == null) {
            throw new ResponseException("该指标关联的目标表不存在");
        }
        List<TableEntity> tableConfigs = tableService.getTableConfigs(tableRelate.getTableSchema(), tableRelate.getTableName());
        // 校验规则
        if(dto.getType() == TargetAlarmTypeEnum.RULE) {
            if(dto.getRuleType() == null) {
                throw new ResponseException("指标告警类型为'规则'时, 规则类型不能为空");
            }
            List<TargetAlarmRuleDTO> rules = dto.getRules();
            if(rules == null) {
                dto.setRules(Collections.emptyList());
            }else {
                Map<String, TableEntity> fieldCodeMap = tableConfigs.stream().collect(Collectors.toMap(TableEntity::getFieldCode, Function.identity()));
                for (TargetAlarmRuleDTO rule : rules) {
                    TableEntity tableConfig = fieldCodeMap.get(rule.getFieldCode());
                    if(tableConfig == null) {
                        throw new ResponseException("字段:[" + rule.getFieldCode() + "]不存在");
                    }
                    if(TableFieldTypeEnum.isNumberType(tableConfig.getFieldType())) {
                        // 类型是数字
                        // 比较值不是数值
                        if(!StringUtils.isNumeric(rule.getCompareValue())) {
                            throw new ResponseException("字段:[" + rule.getFieldCode() + "]比较值必须为数值");
                        }
                    } else if (TableFieldTypeEnum.isDateType(tableConfig.getFieldType())) {
                        // 类型是日期
                        // 比较值不是日期格式
                        if (!DateUtil.isRightDateStr(rule.getCompareValue(), DateUtil.DATE_FORMAT) && !DateUtil.isRightDateStr(rule.getCompareValue(), DateUtil.DATETIME_FORMAT)) {
                            throw new ResponseException("字段:[" + rule.getFieldCode() + "]比较值必须为YYYY-MM-DD日期格式");
                        }
                    }else {
                        // 类型是字符串
                        // 不是字符串的操作符
                        if(OperatorEnum.notStringOperator(rule.getOperator())) {
                            throw new ResponseException("字段:[" + rule.getFieldCode() + "]不支持使用非字符串操作符");
                        }
                    }
                }
            }
        }

        // 校验脚本
        if(dto.getType() == TargetAlarmTypeEnum.SCRIPT) {
            if(StringUtils.isBlank(dto.getScript())) {
                throw new ResponseException("指标告警类型为'脚本'时,脚本不能为空");
            }
            // 模拟一个数据
            Map<String, Object> scriptInput = tableConfigs.stream().collect(Collectors.toMap(TableEntity::getFieldCode, e -> {
                if (TableFieldTypeEnum.isNumberType(e.getFieldType())) {
                    return 0;
                } else if (TableFieldTypeEnum.isDateType(e.getFieldType())){
                    return "2024-01-01 12:00:00";
                } else {
                    return "";
                }
            }));
            Object o = ApiTransformInvoker.jsTransform(dto.getScript(), scriptInput, "指标告警脚本:" + JacksonUtil.toJSONString(scriptInput));
            if(!(o instanceof Boolean)) {
                throw new ResponseException("脚本返回值必须是布尔类型");
            }
        }
        // 校验告警id
        boolean existsDefinitionCode = alarmDefinitionService.lambdaQuery().eq(AlarmDefinitionEntity::getAlarmDefinitionCode, dto.getAlarmDefinitionCode()).exists();
        if(!existsDefinitionCode) {
            throw new ResponseException("告警定义不存在");
        }
    }
    private void addTargetRules(TargetAlarmAddDTO dto, TargetAlarmEntity targetAlarm) {
        removeTargetRules(targetAlarm.getId());
        List<TargetAlarmRuleEntity> rules = dto.getRules().stream().map(e -> TargetAlarmRuleEntity.builder()
                .targetAlarmId(targetAlarm.getId())
                .fieldCode(e.getFieldCode())
                .operator(e.getOperator())
                .compareValue(e.getCompareValue())
                .build()
        ).collect(Collectors.toList());
        targetAlarmRuleService.saveBatch(rules);
    }

    private void removeTargetRules(Integer targetAlarmId) {
        targetAlarmRuleService.lambdaUpdate().eq(TargetAlarmRuleEntity::getTargetAlarmId, targetAlarmId).remove();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByTargetName(String targetName) {
        List<TargetAlarmEntity> targetAlarms = lambdaQuery().eq(TargetAlarmEntity::getTargetName, targetName).list();
        List<Integer> targetAlarmIds = targetAlarms.stream().map(TargetAlarmEntity::getId).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(targetAlarmIds)) {
            targetAlarmRuleService.lambdaUpdate().in(TargetAlarmRuleEntity::getTargetAlarmId, targetAlarmIds).remove();
            this.removeByIds(targetAlarmIds);
        }
    }

    @Override
    public void triggerAlarmInner(TargetModelEntity targetModel, List<?> originTargetDataList) {
        TargetTableConfigVO tableConfig = checkTrigger(targetModel, originTargetDataList);
        if (tableConfig == null) {
            return;
        };
        // 内置指标的数据集转换, 换成Map<String, String> key 是下划线形式
        List<LinkedHashMap<String, Object>> targetDataList = originTargetDataList.stream()
                .map(e -> {
                    Map<String, Object> innerMap = JacksonUtil.convertObject(e, new TypeReference<Map<String, Object>>() {});
                    return innerMap.entrySet().stream()
                            .collect(Collectors.toMap(entry-> StrUtil.toUnderlineCase(entry.getKey()), Map.Entry::getValue, (v1, v2) -> v1, LinkedHashMap::new));
                }).collect(Collectors.toList());
        dealTrigger(targetModel, tableConfig, targetDataList);
    }


    @Override
    public void triggerDiyAlarm(TargetModelEntity targetModel, List<LinkedHashMap<String, Object>> originTargetDataList) {
        TargetTableConfigVO tableConfig = checkTrigger(targetModel, originTargetDataList);
        if (tableConfig == null) {
            return;
        };
        List<TableEntity> tableColumns = tableConfig.getTableColumns();
        // 这里需要做个转换, 修改targetData每个属性的key, 按照顺序与tableConfigs的顺序一致
        if(originTargetDataList.get(0).size() != tableColumns.size()) {
            log.warn("指标名:{}. 告警的数据集字段与指标表的字段不匹配, 本次放弃告警处理", targetModel.getTargetCnname());
            return;
        }
        List<LinkedHashMap<String, Object>> targetDataList = new ArrayList<>();
        for (LinkedHashMap<String, Object> originTargetData : originTargetDataList) {
            LinkedHashMap<String, Object> targetData = new LinkedHashMap<>();
            int i = 0;
            for (Map.Entry<String, Object> originEntry : originTargetData.entrySet()) {
                targetData.put(tableColumns.get(i++).getFieldCode(), originEntry.getValue());
            }
            targetDataList.add(targetData);
        }
        dealTrigger(targetModel, tableConfig, targetDataList);
    }

    private TargetTableConfigVO checkTrigger(TargetModelEntity targetModel, Collection<?> originTargetDataList) {
        if(CollUtil.isEmpty(originTargetDataList) || targetModel == null) {
            return null;
        }
        // 获取表定义
        TargetModelTableRelatedEntity tableRelate = targetModelTableRelatedService.lambdaQuery().eq(TargetModelTableRelatedEntity::getTargetName, targetModel.getTargetName()).last("limit 1").one();
        if(tableRelate == null) {
            return null;
        }
        return TargetTableConfigVO.builder()
                .tableRelate(tableRelate)
                .tableColumns(tableService.getTableConfigs(tableRelate.getTableSchema(), tableRelate.getTableName()))
                .tableIndexes(tableIndexService.lambdaQuery()
                        .eq(TableIndexEntity::getTableSchema, tableRelate.getTableSchema())
                        .eq(TableIndexEntity::getTableName, tableRelate.getTableName())
                        .list())
                .build();
    }

    private void dealTrigger(TargetModelEntity targetModel, TargetTableConfigVO tableConfig, List<LinkedHashMap<String, Object>> targetDataList) {
        log.info("开始触发指标告警, 指标名:{}, 本次需判断{}条数据.", targetModel.getTargetCnname(), targetDataList.size());
        Map<String, TableEntity> fileCodeMap = tableConfig.getTableColumns().stream().collect(Collectors.toMap(TableEntity::getFieldCode, Function.identity()));
        // 获取所有指标告警
        List<TargetAlarmVO> targetAlarms = getList(TargetAlarmSelectDTO.builder().targetName(targetModel.getTargetName()).build());
        if(CollUtil.isEmpty(targetAlarms)) {
            return;
        }
        int triggerCount = 0;
        for (TargetAlarmVO targetAlarm : targetAlarms) {
            // 所有数据都进行一次判断
            for (Map<String, Object> targetData : targetDataList) {
                // 上报告警
                boolean trigger = false;
                // 规则的
                if(targetAlarm.getType() == TargetAlarmTypeEnum.RULE) {
                    List<TargetAlarmRuleDTO> rules = targetAlarm.getRules();
                    // '全或'  或者 '全且'
                    List<Boolean> ruleResults = rules.stream().map(rule -> {
                        TableEntity tableColumn = fileCodeMap.get(rule.getFieldCode());
                        Object targetVal = targetData.get(rule.getFieldCode());
                        return compareValue(targetVal, rule, tableColumn);
                    }).collect(Collectors.toList());
                    if (targetAlarm.getRuleType() == TargetAlarmRuleTypeEnum.AND) {
                        trigger = ruleResults.stream().allMatch(e -> e);
                    }else {
                        trigger = ruleResults.stream().anyMatch(e -> e);
                    }

                // 脚本
                }else {
                    try {
                        Object o = ApiTransformInvoker.jsTransform(targetAlarm.getScript(), targetData, "指标告警脚本:" + JacksonUtil.toJSONString(targetData));
                        if(!(o instanceof Boolean)) {
                            log.error("指标告警脚本执行结果不是布尔值");
                        }else {
                            trigger = (Boolean) o;
                        }
                    }catch (Exception e) {
                        e.printStackTrace();
                        log.error("指标告警脚本执行异常: {}", e.getMessage());
                    }
                }
                String aggregateCode = buildAggregateCode(targetModel, targetAlarm, targetData, tableConfig);
                if (aggregateCode == null) {
                    continue;
                }
                if(trigger) {
                    // 上报告警
                    triggerCount++;
                    alarmService.dealAlarm(targetModel, targetAlarm, targetData, aggregateCode, fileCodeMap);
                }else {
                    targetThresholdCommonService.delRecoveryAlarm(aggregateCode);
                }
            }
        }
        log.info("结束触发指标告警, 指标名:{}. 本次总共触发{}个告警配置", targetModel.getTargetCnname(), triggerCount);
    }

    private boolean compareValue(Object targetVal, TargetAlarmRuleDTO rule, TableEntity tableColumn) {
        OperatorEnum operator = rule.getOperator();
        String compareValue = rule.getCompareValue();
        if(tableColumn == null) {
            log.warn("表字段[{}]的配置不存在 ", rule.getFieldCode());
            return false;
        }
        String fieldType = tableColumn.getFieldType();
        // 类型是数字
        if(TableFieldTypeEnum.isNumberType(fieldType)) {
            // 指标值 与 对比值 不是数值。直接返回false
            if(!(targetVal instanceof Number)) {
                log.error("表字段[{}]的指标值不是数值", rule.getFieldCode());
                return false;
            }
            if(!MathUtil.isNumberBy(compareValue)) {
                log.error("表字段[{}]的对比值不是数值", rule.getFieldCode());
                return false;
            }
            int comp = new BigDecimal(targetVal.toString()).compareTo(new BigDecimal(compareValue));
            switch (operator) {
                case EQ:
                    return comp == 0;
                case NE:
                    return comp != 0;
                case GE:
                    return comp >= 0;
                case GT:
                    return comp > 0;
                case LE:
                    return comp <= 0;
                case LT:
                    return comp < 0;
                default:
                    return false;
            }
        } else if (TableFieldTypeEnum.isDateType(fieldType)) {
            //对比日期类型
            //指标值和对比值为空时，直接返回false
            if (StringUtils.isBlank(targetVal.toString()) || StringUtils.isBlank(compareValue)) {
                return false;
            }
            Date targetDate = DateUtil.parseToDate(targetVal.toString());
            if (targetDate == null) {
                log.error("表字段[{}]的指标值不是日期", rule.getFieldCode());
                return false;
            }
            Date compareDate = DateUtil.parseToDate(compareValue);
            if (compareDate == null) {
                log.error("表字段[{}]的对比值不是日期", rule.getFieldCode());
                return false;
            }
            // 对比日期
            int comp = targetDate.compareTo(compareDate);
            switch (operator) {
                case EQ:
                    return comp == 0;
                case NE:
                    return comp != 0;
                case GE:
                    return comp >= 0;
                case GT:
                    return comp > 0;
                case LE:
                    return comp <= 0;
                case LT:
                    return comp < 0;
                default:
                    return false;
            }
        }else {
            // 字符类的
            switch (operator) {
                case EQ:
                    return Objects.equals(targetVal, compareValue);
                case NE:
                    return !Objects.equals(targetVal, compareValue);
                default:
                    return false;
            }
        }
    }

    /**
     * 上报告警
     */
    private String buildAggregateCode(TargetModelEntity targetModel, TargetAlarmVO targetAlarm, Map<String, Object> targetData, TargetTableConfigVO tableConfig) {
        // 警告聚合码
        Object id;
        switch (TargetModelDataSourceTypeEnum.getByCode(targetModel.getDataSourceType())) {
            case INNER:
                id = targetData.get("id");
                if(id == null) {
                    log.warn("内部指标[{}]对应的数据表[{}]找不到id", targetModel.getTargetCnname(), tableConfig.getTableRelate().getTableName());
                    return null;
                }
                break;
            case SQL:
                TableIndexEntity tableIndex = tableConfig.getTableIndexes().stream()
                        .filter(o -> o.getIndexType().equals(TableIndexTypeEnum.UNIQUE.getCode()))
                        .findFirst().orElse(null);
                if(tableIndex == null) {
                    log.warn("内部指标[{}]对应的数据表[{}]找不到唯一索引", targetModel.getTargetCnname(), tableConfig.getTableRelate().getTableName());
                    return null;
                }
                String[] indexFields = tableIndex.getIndexField().split(Constant.SEP);

                List<String> ids = new ArrayList<>();
                for (String indexField : indexFields) {
                    // 不包含key, 不是val为null
                    if (!targetData.containsKey(indexField)) {
                        log.warn("内部指标[{}]对应的数据表[{}]唯一索引中的字段[{}]不存在", targetModel.getTargetCnname(), tableConfig.getTableRelate().getTableName(), indexField);
                        return null;
                    }
                    Object o = targetData.get(indexField);
                    String subId;
                    if (o == null) {
                        subId = null;
                    }else{
                        String oStr = o.toString();
                        subId = oStr.length() > 15? String.valueOf(ParserSensorDataUtil.ELFHash(oStr)) : oStr;
                    }
                    ids.add(subId);
                }
                id = String.join(Constant.UNDERLINE, ids);
                break;
            default:
                log.warn("指标[{}]不支持上报告警", targetModel.getTargetCnname());
                return null;
        }
        return formatAggregateCode(targetModel.getTargetName(), targetAlarm.getAlarmDefinitionCode(), id);


    }
    private String formatAggregateCode(String targetName, String alarmDefinitionCode, Object id) {
        return "GROUP"
                + Constant.COLON + targetName
                + Constant.COLON + alarmDefinitionCode
                + Constant.COLON + id.toString();
    }
}
