package com.yelink.dfs.service.common.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.common.DictFileMapper;
import com.yelink.dfs.service.common.DictFileService;
import com.yelink.dfscommon.entity.dfs.DictFileEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 字典表附属表
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Service
@AllArgsConstructor
public class DictFileServiceImpl extends ServiceImpl<DictFileMapper, DictFileEntity> implements DictFileService {


}
