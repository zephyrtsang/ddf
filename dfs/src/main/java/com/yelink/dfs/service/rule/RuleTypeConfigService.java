package com.yelink.dfs.service.rule;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.rule.RuleTypeConfigEntity;
import com.yelink.dfs.open.v2.rule.dto.ParentRuleTypeConfigInsertDTO;
import com.yelink.dfs.open.v1.rule.dto.RuleTypeConfigInsertDTO;

import java.util.List;

/**
 * 编码规则类型配置服务接口
 */
public interface RuleTypeConfigService extends IService<RuleTypeConfigEntity> {

    /**
     * 根据类型获取规则类型配置
     */
    RuleTypeConfigEntity getByType(String type);

    /**
     * 获取所有规则类型配置
     */
    List<RuleTypeConfigEntity> getAllRuleTypes();

    /**
     * 根据类型获取模块名称
     */
    String getModuleNameByType(String type);

    /**
     * 新增编码规则类型配置，并更新规则类型下所需的编码规则组成信息和编码规则的归一方式信息
     *
     * @param dto 规则类型配置信息
     */
    void addRuleTypeConfig(RuleTypeConfigInsertDTO dto);

    /**
     * 更新编码规则类型配置，并更新规则类型下所需的编码规则组成信息和编码规则的归一方式信息
     * 注意：默认的系统数据不允许修改
     *
     * @param dto 规则类型配置信息
     */
    void updateRuleTypeConfig(RuleTypeConfigInsertDTO dto);

    /**
     * 新增父级菜单类型配置
     */
    void addParentRuleTypeConfig(List<ParentRuleTypeConfigInsertDTO> dtos);
}