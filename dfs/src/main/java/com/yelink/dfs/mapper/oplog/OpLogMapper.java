package com.yelink.dfs.mapper.oplog;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.oplog.OpLogEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志Mapper
 * 
 * @author yelink
 * @version 2.0.0
 */
@Mapper
public interface OpLogMapper extends BaseMapper<OpLogEntity> {
}

