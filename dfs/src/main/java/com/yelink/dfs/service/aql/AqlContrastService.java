package com.yelink.dfs.service.aql;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.aql.AqlContrastEntity;

/**
 * @author yangyang
 * @Date 2021/11/4 10:15
 */
public interface AqlContrastService extends IService<AqlContrastEntity> {

    AqlContrastEntity getByScopeCode(String scopeCode);
}
