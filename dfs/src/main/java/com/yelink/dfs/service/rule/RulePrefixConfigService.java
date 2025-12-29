package com.yelink.dfs.service.rule;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.rule.RulePrefixDTO;
import com.yelink.dfs.entity.rule.RulePrefixConfigEntity;
import com.yelink.dfscommon.constant.dfs.rule.NumberRulesConfigEntity;

import java.util.List;
import java.util.Map;

/**
 * 编码规则前缀配置服务接口
 */
public interface RulePrefixConfigService extends IService<RulePrefixConfigEntity> {

    /**
     * 根据编码获取配置
     */
    RulePrefixConfigEntity getByCode(String code);

    /**
     * 根据编码规则类型查询所有对应的组成信息
     */
    List<RulePrefixDTO> getByRuleType(String ruleType);

    /**
     * 获取所有配置
     */
    List<RulePrefixDTO> listAll();

    /**
     * 获取规则扩展信息
     */
    List<Map<String, String>> getRuleExtendList(String prefixCode);
}