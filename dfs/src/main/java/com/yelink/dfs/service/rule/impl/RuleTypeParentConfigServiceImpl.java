package com.yelink.dfs.service.rule.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.rule.RuleTypeConfigEntity;
import com.yelink.dfs.entity.rule.RuleTypeParentConfig;
import com.yelink.dfs.mapper.rule.RuleTypeParentConfigMapper;
import com.yelink.dfs.service.rule.RuleTypeConfigService;
import com.yelink.dfs.service.rule.RuleTypeParentConfigService;
import com.yelink.dfs.vo.rule.RuleTypeTreeVO;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 编码规则父级类型Service实现类
 */
@Service
public class RuleTypeParentConfigServiceImpl extends ServiceImpl<RuleTypeParentConfigMapper, RuleTypeParentConfig> implements RuleTypeParentConfigService {
    @Resource
    @Lazy
    private RuleTypeConfigService ruleTypeConfigService;
    @Resource
    @Lazy
    private RuleTypeParentConfigService ruleTypeParentConfigService;

    @Override
    public List<RuleTypeTreeVO> getRuleTypeTree() {
        // 1. 获取所有父级类型
        List<RuleTypeParentConfig> parentConfigs = ruleTypeParentConfigService.list();
        if (CollectionUtils.isEmpty(parentConfigs)) {
            return Collections.emptyList();
        }

        // 2. 获取所有子级类型
        List<RuleTypeConfigEntity> childConfigs = ruleTypeConfigService.getAllRuleTypes();

        // 3. 构建树形结构
        List<RuleTypeTreeVO> treeList = new ArrayList<>();

        // 4. 遍历父级节点
        for (RuleTypeParentConfig parent : parentConfigs) {
            RuleTypeTreeVO parentNode = new RuleTypeTreeVO();
            parentNode.setType(parent.getType());
            parentNode.setName(parent.getName());
            parentNode.setIsParent(true);

            // 5. 查找该父级下的所有子节点
            List<RuleTypeTreeVO> children = childConfigs.stream()
                    .filter(child -> parent.getType().equals(child.getParentTypeCode()))
                    .map(child -> {
                        RuleTypeTreeVO childNode = new RuleTypeTreeVO();
                        childNode.setType(String.valueOf(child.getType()));
                        childNode.setName(child.getModuleName());
                        childNode.setIsParent(false);
                        childNode.setChildren(null);
                        childNode.setRemark(child.getRemark());
                        return childNode;
                    })
                    .collect(Collectors.toList());

            parentNode.setChildren(children);
            treeList.add(parentNode);
        }
        return treeList;
    }
}