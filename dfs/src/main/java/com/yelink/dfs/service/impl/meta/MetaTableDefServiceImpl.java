package com.yelink.dfs.service.impl.meta;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.meta.MetaTableDefEntity;
import com.yelink.dfs.mapper.meta.MetaTableDefMapper;
import com.yelink.dfs.service.meta.MetaTableDefService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author idea
 */
@Slf4j
@Service
public class MetaTableDefServiceImpl extends ServiceImpl<MetaTableDefMapper, MetaTableDefEntity> implements MetaTableDefService {
}
