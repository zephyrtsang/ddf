package com.yelink.dfs.service.impl.meta;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.meta.MetaDefEntity;
import com.yelink.dfs.mapper.meta.MetaDefMapper;
import com.yelink.dfs.service.meta.MetaDefService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author idea
 */
@Slf4j
@Service
public class MetaDefServiceImpl extends ServiceImpl<MetaDefMapper, MetaDefEntity> implements MetaDefService{
}
