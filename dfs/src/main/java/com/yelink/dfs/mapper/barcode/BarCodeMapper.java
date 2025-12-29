package com.yelink.dfs.mapper.barcode;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * BarCodeMapper
 *
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Repository
public interface BarCodeMapper extends BaseMapper<BarCodeEntity> {
    /**
     * 查询批次关联的单据号
     *
     * @param relatedType 关联单据类型
     * @return
     */
    List<String> getRelationNumberListByRelatedType(String relatedType, String relationNumber);

    Page<BarCodeEntity> getList(String sql, Page<BarCodeEntity> page);
}
