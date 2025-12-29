package com.yelink.dfs.mapper.common;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfscommon.entity.dfs.OperationLogEntity;
import org.springframework.stereotype.Repository;

/**
 * DictMapper
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Repository
public interface OperationLogMapper extends BaseMapper<OperationLogEntity> {
    /**
     * 根据日期分组查询总数量
     *
     * @return
     */
    int selectCountByDate();
}
