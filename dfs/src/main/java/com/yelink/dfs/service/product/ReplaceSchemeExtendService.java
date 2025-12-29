package com.yelink.dfs.service.product;

import com.yelink.dfs.entity.product.ReplaceSchemeEntity;
import com.yelink.dfscommon.common.service.ImportDataExtendService;

/**
 * @description: 接口
 * @author: shuang
 * @time: 2023/2/22
 */
public interface ReplaceSchemeExtendService extends ImportDataExtendService {
    /**
     * 获取详情
     *
     * @param id
     * @return
     */
    ReplaceSchemeEntity detail(Integer id);
}
