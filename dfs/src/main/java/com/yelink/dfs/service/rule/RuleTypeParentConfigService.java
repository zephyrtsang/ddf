package com.yelink.dfs.service.rule;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.rule.RuleTypeParentConfig;
import com.yelink.dfs.vo.rule.RuleTypeTreeVO;

import java.util.List;

/**
 * 编码规则父级类型Service接口
 */
public interface RuleTypeParentConfigService extends IService<RuleTypeParentConfig> {

    List<RuleTypeTreeVO> getRuleTypeTree();

}