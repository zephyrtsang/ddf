package com.yelink.dfs.mapper.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.product.ProcedurePostEntity;

/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
public interface ProcedurePostMapper extends BaseMapper<ProcedurePostEntity> {

    /**
     * 根据岗位ID查询生效的工艺工序数量
     *
     * @param postId
     * @return
     */
    Long getReleasedCountByPostId(Integer postId);
}
