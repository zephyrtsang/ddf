package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.order.tmp.TmpMaterialReadinessInspectionEntity;
import org.springframework.stereotype.Repository;

/**
 * TmpMaterialReadinessInspectionMapper
 *
 * @author xiong
 * @Date 2021-08-24 15:48
 */
@Repository
public interface TmpMaterialReadinessInspectionMapper extends BaseMapper<TmpMaterialReadinessInspectionEntity> {

    /**
     * 清空临时表信息
     * @param
     * @return
     */
    void truncateTmpStockTable();
}
