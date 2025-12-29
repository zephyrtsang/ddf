package com.yelink.dfs.service.impl.meta;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.meta.MetaTableEntity;
import com.yelink.dfs.mapper.meta.MetaTableMapper;
import com.yelink.dfs.service.meta.MetaTableService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author idea
 */
@Slf4j
@Service
public class MetaTableServiceImpl extends ServiceImpl<MetaTableMapper, MetaTableEntity> implements MetaTableService {
}
