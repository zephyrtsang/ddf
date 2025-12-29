package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.common.config.PageRedirectParamMapper;
import com.yelink.dfs.service.common.config.PageRedirectParamService;
import com.yelink.dfscommon.entity.dfs.PageRedirectParamEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author zhenghengqiu
 * @since 2023-04-19 10:48:30
 */
@AllArgsConstructor
@Slf4j
@Service
public class PageRedirectParamServiceImpl extends ServiceImpl<PageRedirectParamMapper, PageRedirectParamEntity> implements PageRedirectParamService {

}

