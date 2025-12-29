package com.yelink.dfs.service.code;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.ScanCodeRuleEntity;
import com.yelink.dfs.entity.code.ScanCodeRuleResolverEntity;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
public interface ScanCodeRuleResolverService extends IService<ScanCodeRuleResolverEntity> {

    void add(ScanCodeRuleEntity entity);

    /**
     * 校验并获取解码列表
     * @param entity
     * @return
     */
    List<ScanCodeRuleResolverEntity> getResolverEntities(ScanCodeRuleEntity entity);

    Map<String, List<ScanCodeRuleResolverEntity>> getResolverRuleMap(Integer codeRuleId);
}
