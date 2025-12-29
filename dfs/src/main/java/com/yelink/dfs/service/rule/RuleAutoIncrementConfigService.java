package com.yelink.dfs.service.rule;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.rule.AutoIncrementConfigEntity;
import com.yelink.dfscommon.constant.dfs.CompatorStateEnumDTO;

import java.util.List;

/**
 * 自增序号配置服务接口
 */
public interface RuleAutoIncrementConfigService extends IService<AutoIncrementConfigEntity> {

    /**
     * 根据编码获取配置
     */
    AutoIncrementConfigEntity getByCode(String code);

    /**
     * 根据编码规则类型查询所有对应的归一信息
     */
    List<CompatorStateEnumDTO> getByRuleType(String ruleType);

    /**
     * 获取所有配置
     */
    List<CompatorStateEnumDTO> listAll();

    /**
     * 通过编号获取按xx归一所需其他组成信息
     */
    List<String> getNeedOtherRuleCodeByCode(String code);
}