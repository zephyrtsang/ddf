package com.yelink.dfs.service.impl.common.config;

import com.yelink.dfs.service.common.config.QueryFieldConfigService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.swagger.service.QueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * @author zhenghengqiu
 * @since 2023-04-19 10:48:30
 */
@Slf4j
@Service
public class QueryServiceImpl implements QueryService {

    @Resource
    private QueryFieldConfigService queryFieldConfigService;

    @Override
    public List<com.yelink.swagger.entity.QueryFieldConfigEntity> getFieldList() {
        return JacksonUtil.convertArray(queryFieldConfigService.getList(), com.yelink.swagger.entity.QueryFieldConfigEntity.class);
    }
}

