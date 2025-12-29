package com.yelink.dfs.mapper.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.product.ProcedureDefCapacityLabelRelationEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工序定义和能力标签关联表Mapper接口
 */
@Mapper
public interface ProcedureDefCapacityLabelRelationMapper extends BaseMapper<ProcedureDefCapacityLabelRelationEntity> {
}