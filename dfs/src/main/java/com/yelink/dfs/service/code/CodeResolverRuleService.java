package com.yelink.dfs.service.code;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.CodeResolverRuleEntity;
import com.yelink.dfs.open.v2.code.dto.CodeResolverRuleQueryDTO;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
public interface CodeResolverRuleService extends IService<CodeResolverRuleEntity> {

    /**
     * 获取条码解析规则列表
     *
     * @param code
     * @param name
     * @param codePrefix
     * @param lineId
     * @param currentPage
     * @param size
     * @return
     */
    Page<CodeResolverRuleEntity> list(String code, String name, String codePrefix, Integer lineId,Integer currentPage, Integer size);


    /**
     * 添加条码解析规则
     *
     * @param codeResolverRuleEntity
     */
     void add(CodeResolverRuleEntity codeResolverRuleEntity);

    /**
     * 修改条码解析规则
     *
     * @param codeResolverRuleEntity
     */
    void edit(CodeResolverRuleEntity codeResolverRuleEntity);

    Page<CodeResolverRuleEntity> getList(CodeResolverRuleQueryDTO dto);
}
