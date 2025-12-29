package com.yelink.dfs.service.impl.common;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.common.ColumnConfigurationDefaultEntity;
import com.yelink.dfs.entity.common.ColumnConfigurationDetailEntity;
import com.yelink.dfs.entity.common.ColumnConfigurationEntity;
import com.yelink.dfs.mapper.common.ColumnConfigurationDefaultMapper;
import com.yelink.dfs.mapper.common.ColumnConfigurationMapper;
import com.yelink.dfs.service.common.ColumnConfigurationDefaultService;
import com.yelink.dfs.service.common.ColumnConfigurationDetailService;
import com.yelink.dfs.service.common.ColumnConfigurationService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class ColumnConfigurationDefaultServiceImpl extends ServiceImpl<ColumnConfigurationDefaultMapper, ColumnConfigurationDefaultEntity> implements ColumnConfigurationDefaultService {



}
