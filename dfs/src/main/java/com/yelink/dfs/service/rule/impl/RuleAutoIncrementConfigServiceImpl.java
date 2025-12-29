package com.yelink.dfs.service.rule.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.rule.AutoIncrementConfigEntity;
import com.yelink.dfs.mapper.rule.AutoIncrementConfigMapper;
import com.yelink.dfs.service.rule.RuleAutoIncrementConfigService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.dfs.CompatorStateEnumDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 自增序号配置服务实现类
 */
@Service
public class RuleAutoIncrementConfigServiceImpl extends ServiceImpl<AutoIncrementConfigMapper, AutoIncrementConfigEntity> implements RuleAutoIncrementConfigService {

    @Override
    public AutoIncrementConfigEntity getByCode(String code) {
        return this.getOne(new LambdaQueryWrapper<AutoIncrementConfigEntity>()
                .eq(AutoIncrementConfigEntity::getCode, code));
    }

    @Override
    public List<CompatorStateEnumDTO> getByRuleType(String ruleType) {
        List<CompatorStateEnumDTO> list = new ArrayList<>();
        List<AutoIncrementConfigEntity> configs = this.list();

        for (AutoIncrementConfigEntity config : configs) {
            if (StringUtils.isNotBlank(config.getAllowRuleTypes())) {
                List<String> allowTypes = Arrays.stream(config.getAllowRuleTypes().split(Constants.SEP))
                        .collect(Collectors.toList());
                if (allowTypes.contains(ruleType)) {
                    list.add(CompatorStateEnumDTO.builder()
                            .code(config.getCode())
                            .name(config.getName())
                            .build());
                }
            }
        }
        return list;
    }

    @Override
    public List<CompatorStateEnumDTO> listAll() {
        List<AutoIncrementConfigEntity> configs = this.list();
        return configs.stream()
                .map(config -> CompatorStateEnumDTO.builder()
                        .code(config.getCode())
                        .name(config.getName())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getNeedOtherRuleCodeByCode(String code) {
        List<String> list = new ArrayList<>();
        if (StringUtils.isBlank(code)) {
            return list;
        }
        AutoIncrementConfigEntity config = this.getByCode(code);
        if (config == null || StringUtils.isBlank(config.getNeedOtherRuleCodes())) {
            return list;
        }
        return Arrays.stream(config.getNeedOtherRuleCodes().split(Constants.SEP))
                .collect(Collectors.toList());
    }
}