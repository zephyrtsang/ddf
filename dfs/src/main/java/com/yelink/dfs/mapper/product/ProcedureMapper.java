package com.yelink.dfs.mapper.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.product.ProcedureEntity;
import org.springframework.stereotype.Repository;

/**
 * ProcedureMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-08 09:31
 */
@Repository
public interface ProcedureMapper extends BaseMapper<ProcedureEntity> {

    Long countByWorkCenterId(Integer workCenterId);

    /**
     * 查询工序列表
     * @param sql
     * @param page
     * @return
     */
    Page<ProcedureEntity> getList(String sql, Page<Object> page);
}
