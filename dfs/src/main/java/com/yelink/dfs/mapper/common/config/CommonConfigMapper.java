package com.yelink.dfs.mapper.common.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.common.config.CommonConfigEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 统一配置,业务配置表(DfsCommonConfig)表数据库访问层
 *
 * @author makejava
 * @since 2022-09-21 10:48:29
 */
@Mapper
public interface CommonConfigMapper extends BaseMapper<CommonConfigEntity> {

}

