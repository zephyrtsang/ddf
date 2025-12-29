package com.yelink.dfs.service.impl.rule;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.rule.AutoIncrementConfigEntity;
import com.yelink.dfs.entity.rule.RulePrefixConfigEntity;
import com.yelink.dfs.entity.rule.RuleTypeConfigEntity;
import com.yelink.dfs.entity.rule.RuleTypeParentConfig;
import com.yelink.dfs.mapper.rule.RuleTypeConfigMapper;
import com.yelink.dfs.open.v2.rule.dto.ParentRuleTypeConfigInsertDTO;
import com.yelink.dfs.open.v1.rule.dto.RuleTypeConfigInsertDTO;
import com.yelink.dfs.service.rule.RuleAutoIncrementConfigService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.rule.RulePrefixConfigService;
import com.yelink.dfs.service.rule.RuleTypeConfigService;
import com.yelink.dfs.service.rule.RuleTypeParentConfigService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.rule.NumberRuleCodeDTO;
import com.yelink.dfscommon.constant.dfs.rule.NumberRulesConfigEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 规则类型配置服务实现类
 */
@Slf4j
@Service
public class RuleTypeConfigServiceImpl extends ServiceImpl<RuleTypeConfigMapper, RuleTypeConfigEntity> implements RuleTypeConfigService {

    @Resource
    private RulePrefixConfigService rulePrefixConfigService;
    @Resource
    private RuleAutoIncrementConfigService ruleAutoIncrementConfigService;
    @Resource
    @Lazy
    private NumberRuleService numberRuleService;
    @Resource
    @Lazy
    private RuleTypeParentConfigService ruleTypeParentConfigService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRuleTypeConfig(RuleTypeConfigInsertDTO dto) {
        // 检查type是否已存在
        if (this.lambdaQuery().eq(RuleTypeConfigEntity::getType, dto.getType()).exists()) {
            throw new ResponseException("该类型编码已存在");
        }
        Date date = new Date();

        // 2. 保存规则类型配置
        RuleTypeConfigEntity typeConfig = new RuleTypeConfigEntity();
        typeConfig.setType(dto.getType());
        typeConfig.setModuleName(dto.getModuleName());
        typeConfig.setParentTypeCode(Objects.isNull(dto.getParentTypeCode()) ? "OTHER" : dto.getParentTypeCode());
        typeConfig.setCreateTime(date);
        typeConfig.setUpdateTime(date);
        typeConfig.setRemark(dto.getRemark());
        typeConfig.setTypeCode(dto.getType());
        this.save(typeConfig);

        // 添加默认组成信息配置
        List<RuleTypeConfigInsertDTO.RulePrefixConfigDTO> prefixConfigs = CollectionUtils.isEmpty(dto.getPrefixConfigs()) ? new ArrayList<>() : dto.getPrefixConfigs();
        // 人工输入
        prefixConfigs.add(createPrefixConfig("1", "人工输入", null, 1));
        // 当前日期
        prefixConfigs.add(createPrefixConfig("2", "当前日期", "formatCurrentDate", 0));
        // 自动生成序号
        prefixConfigs.add(createPrefixConfig("4", "自动生成序号", null, 0));
        // 固定信息
        prefixConfigs.add(createPrefixConfig("5", "固定信息", null, 0));
        dto.setPrefixConfigs(prefixConfigs);

        // 添加默认归一方式配置
        List<RuleTypeConfigInsertDTO.AutoIncrementConfigDTO> incrementConfigs = CollectionUtils.isEmpty(dto.getIncrementConfigs()) ? new ArrayList<>() : dto.getIncrementConfigs();
        // 跨天归1
        incrementConfigs.add(createIncrementConfig("day", "跨天归1"));
        // 跨月归1
        incrementConfigs.add(createIncrementConfig("month", "跨月归1"));
        // 跨年归1
        incrementConfigs.add(createIncrementConfig("year", "跨年归1"));
        // 不归一
        incrementConfigs.add(createIncrementConfig("noCross", "不归一"));
        dto.setIncrementConfigs(incrementConfigs);

        // 插入/更新组成信息数据
        saveOrUpdateRuleInfoConfig(dto, date);

        // 插入/更新归一方式数据
        saveOrUpdateAutoIncrementConfig(dto, date);

        // 新增一条默认的编码规则实例
        numberRuleService.save(NumberRulesConfigEntity.builder()
                .type(dto.getType())
                .name("编码规则")
                .prefixDetail(getNumberRulePrefixDetail())
                .isDefault(true)
                .createTime(date)
                .build());
    }

    /**
     * 组装编码规则json
     * // {"autoIncrementConfigureType":"Constants.SEPcode":2,"example":"20240813Constants.SEPinitValue":1,"name":"当前日期Constants.SEPrule":"yyyyMMddConstants.SEPuuid":""},
     * // {"autoIncrementConfigureType":"dayConstants.SEPcode":4,"example":"001Constants.SEPinitValue":1,"name":"自动生成序号Constants.SEPrule":"3Constants.SEPuuid":"c5ada309-f3ce-4bbd-b41c-9ddbe91d28dd"}]
     */
    private static String getNumberRulePrefixDetail() {
        List<NumberRuleCodeDTO> prefixDetailList = new ArrayList<>();
        NumberRuleCodeDTO dateDto = NumberRuleCodeDTO.builder().code("2").name("当前日期").rule("yyyyMMdd").initValue(1).example("20240813").build();
        NumberRuleCodeDTO autoSeqDto = NumberRuleCodeDTO.builder().code("4").name("自动生成序号").autoIncrementConfigureType("day").uuid(UUID.randomUUID().toString()).rule("3").initValue(1).example("001").build();
        prefixDetailList.add(dateDto);
        prefixDetailList.add(autoSeqDto);
        return JacksonUtil.toJSONString(prefixDetailList);
    }

    /**
     * 插入/更新归一方式数据
     */
    private void saveOrUpdateAutoIncrementConfig(RuleTypeConfigInsertDTO dto, Date date) {
        List<String> existingCodes = dto.getIncrementConfigs().stream()
                .map(RuleTypeConfigInsertDTO.AutoIncrementConfigDTO::getCode)
                .collect(Collectors.toList());
        Map<String, AutoIncrementConfigEntity> existingIncrementMap = ruleAutoIncrementConfigService.lambdaQuery()
                .in(AutoIncrementConfigEntity::getCode, existingCodes)
                .list()
                .stream()
                .collect(Collectors.toMap(AutoIncrementConfigEntity::getCode, entity -> entity));

        List<AutoIncrementConfigEntity> incrementConfigsToSave = new ArrayList<>();
        List<AutoIncrementConfigEntity> incrementConfigsToUpdate = new ArrayList<>();

        for (RuleTypeConfigInsertDTO.AutoIncrementConfigDTO incrementDto : dto.getIncrementConfigs()) {
            AutoIncrementConfigEntity existingConfig = existingIncrementMap.get(incrementDto.getCode());
            if (existingConfig != null) {
                // 更新已存在的配置
                String newAllowRuleTypes = mergeAllowRuleTypes(existingConfig.getAllowRuleTypes(), String.valueOf(dto.getType()));
                existingConfig.setAllowRuleTypes(newAllowRuleTypes);
                existingConfig.setUpdateTime(date);
                incrementConfigsToUpdate.add(existingConfig);
            } else {
                // 创建新的配置
                AutoIncrementConfigEntity incrementConfig = new AutoIncrementConfigEntity();
                incrementConfig.setCode(incrementDto.getCode());
                incrementConfig.setName(incrementDto.getName());
                incrementConfig.setNeedOtherRuleCodes(incrementDto.getNeedOtherRuleCodes());
                incrementConfig.setAllowRuleTypes(String.valueOf(dto.getType()));
                incrementConfig.setCreateTime(date);
                incrementConfig.setUpdateTime(date);
                incrementConfigsToSave.add(incrementConfig);
            }
        }

        if (!incrementConfigsToSave.isEmpty()) {
            ruleAutoIncrementConfigService.saveBatch(incrementConfigsToSave);
        }
        if (!incrementConfigsToUpdate.isEmpty()) {
            ruleAutoIncrementConfigService.updateBatchById(incrementConfigsToUpdate);
        }
    }

    /**
     * 插入/更新组成信息数据
     */
    private void saveOrUpdateRuleInfoConfig(RuleTypeConfigInsertDTO dto, Date date) {
        List<String> existingCodes = dto.getPrefixConfigs().stream()
                .map(RuleTypeConfigInsertDTO.RulePrefixConfigDTO::getCode)
                .collect(Collectors.toList());
        Map<String, RulePrefixConfigEntity> existingPrefixMap = rulePrefixConfigService.lambdaQuery()
                .in(RulePrefixConfigEntity::getCode, existingCodes)
                .list()
                .stream()
                .collect(Collectors.toMap(RulePrefixConfigEntity::getCode, entity -> entity));

        List<RulePrefixConfigEntity> prefixConfigsToSave = new ArrayList<>();
        List<RulePrefixConfigEntity> prefixConfigsToUpdate = new ArrayList<>();

        for (RuleTypeConfigInsertDTO.RulePrefixConfigDTO prefixDto : dto.getPrefixConfigs()) {
            RulePrefixConfigEntity existingConfig = existingPrefixMap.get(prefixDto.getCode());
            if (existingConfig != null) {
                // 更新已存在的配置
                String newAllowRuleTypes = mergeAllowRuleTypes(existingConfig.getAllowRuleTypes(), String.valueOf(dto.getType()));
                existingConfig.setAllowRuleTypes(newAllowRuleTypes);
                existingConfig.setUpdateTime(date);
                prefixConfigsToUpdate.add(existingConfig);
            } else {
                // 创建新的配置
                RulePrefixConfigEntity prefixConfig = new RulePrefixConfigEntity();
                prefixConfig.setCode(prefixDto.getCode());
                prefixConfig.setType(prefixDto.getType());
                prefixConfig.setInput(prefixDto.getInput());
                prefixConfig.setAllowRuleTypes(String.valueOf(dto.getType()));
                prefixConfig.setCreateTime(date);
                prefixConfig.setUpdateTime(date);
                prefixConfigsToSave.add(prefixConfig);
            }
        }

        if (!prefixConfigsToSave.isEmpty()) {
            rulePrefixConfigService.saveBatch(prefixConfigsToSave);
        }
        if (!prefixConfigsToUpdate.isEmpty()) {
            rulePrefixConfigService.updateBatchById(prefixConfigsToUpdate);
        }
    }

    /**
     * 合并允许的规则类型，去重并按照升序排序
     *
     * @param existingTypes 已存在的规则类型，逗号分隔
     * @param newType       新的规则类型
     * @return 合并后的规则类型字符串
     */
    private String mergeAllowRuleTypes(String existingTypes, String newType) {
        Set<String> typeSet = new HashSet<>();
        if (StringUtils.isNotBlank(existingTypes)) {
            typeSet.addAll(Arrays.asList(existingTypes.split(Constants.SEP)));
        }
        typeSet.add(newType);

        return typeSet.stream()
                .sorted()
                .collect(Collectors.joining(Constants.SEP));
    }

    /**
     * 创建前缀配置
     */
    private RuleTypeConfigInsertDTO.RulePrefixConfigDTO createPrefixConfig(String code, String type, String implName, Integer input) {
        return RuleTypeConfigInsertDTO.RulePrefixConfigDTO.builder()
                .code(code)
                .type(type)
                .input(Objects.isNull(input) ? 0 : input)
                .build();
    }

    /**
     * 创建自增序号配置
     */
    private RuleTypeConfigInsertDTO.AutoIncrementConfigDTO createIncrementConfig(String code, String name) {
        return RuleTypeConfigInsertDTO.AutoIncrementConfigDTO.builder().code(code).name(name).build();
    }

    @Override
    public RuleTypeConfigEntity getByType(String type) {
        if (type == null) {
            return null;
        }
        return this.lambdaQuery().eq(RuleTypeConfigEntity::getType, type).one();
    }

    @Override
    public List<RuleTypeConfigEntity> getAllRuleTypes() {
        return this.list();
    }

    @Override
    public String getModuleNameByType(String type) {
        if (type == null) {
            return null;
        }
        RuleTypeConfigEntity config = this.getByType(type);
        return config != null ? config.getModuleName() : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRuleTypeConfig(RuleTypeConfigInsertDTO dto) {
        // 1. 检查type是否存在
        RuleTypeConfigEntity existingConfig = this.lambdaQuery()
                .eq(RuleTypeConfigEntity::getType, dto.getType())
                .one();
        if (existingConfig == null) {
            throw new ResponseException("该类型编码不存在");
        }
        Date date = new Date();

        // 3. 更新规则类型配置
        existingConfig.setModuleName(dto.getModuleName());
        existingConfig.setParentTypeCode(Objects.isNull(dto.getParentTypeCode()) ? "OTHER" : dto.getParentTypeCode());
        existingConfig.setUpdateTime(date);
        this.updateById(existingConfig);

        // 插入/更新组成信息配置
        saveOrUpdateRuleInfoConfig(dto, date);
        // 插入/更新归一方式数据
        saveOrUpdateAutoIncrementConfig(dto, date);
    }

    @Override
    public void addParentRuleTypeConfig(List<ParentRuleTypeConfigInsertDTO> dtos) {
        // 编码和名称都不能重复
        // 1. 检查编码是否重复
        List<String> types = dtos.stream().map(ParentRuleTypeConfigInsertDTO::getParentType).collect(Collectors.toList());
        if (types.size() != new HashSet<>(types).size()) {
            throw new ResponseException("父级类型编码存在重复");
        }

        // 2. 检查名称是否重复
        List<String> names = dtos.stream().map(ParentRuleTypeConfigInsertDTO::getParentModuleName).collect(Collectors.toList());
        if (names.size() != new HashSet<>(names).size()) {
            throw new ResponseException("父级类型名称存在重复");
        }

        // 3. 检查编码是否已存在
        List<RuleTypeParentConfig> existingConfigs = ruleTypeParentConfigService.lambdaQuery().in(RuleTypeParentConfig::getType, types).list();
        if (!CollectionUtils.isEmpty(existingConfigs)) {
            throw new ResponseException("父级类型编码已存在：" + existingConfigs.stream().map(RuleTypeParentConfig::getType).collect(Collectors.joining(Constants.SEP)));
        }

        // 4. 检查名称是否已存在
        existingConfigs = ruleTypeParentConfigService.lambdaQuery().in(RuleTypeParentConfig::getName, names).list();
        if (!CollectionUtils.isEmpty(existingConfigs)) {
            throw new ResponseException("父级类型名称已存在：" + existingConfigs.stream().map(RuleTypeParentConfig::getName).collect(Collectors.joining(Constants.SEP)));
        }

        // 5. 批量新增父级类型配置
        List<RuleTypeParentConfig> configs = dtos.stream()
                .map(dto -> {
                    RuleTypeParentConfig config = new RuleTypeParentConfig();
                    config.setType(dto.getParentType());
                    config.setName(dto.getParentModuleName());
                    return config;
                })
                .collect(Collectors.toList());

        ruleTypeParentConfigService.saveBatch(configs);
    }
}