package com.yelink.dfs.mapper.capacity;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.capacity.CapacityEntity;
import org.springframework.stereotype.Repository;

/**
 * CapacityMapper
 *
 * @author xiong
 * @Date 2021-08-18 16:12
 */
@Repository
public interface CapacityMapper extends BaseMapper<CapacityEntity> {
//    /**
//     * 通过产线、物料获取最新的产能
//     * @param productBasicUnitId 生产基本单元id
//     * @param materialCode 物料编码
//     * @return
//     */
//    CapacityEntity getCapacity(Integer productBasicUnitId, String materialCode);

}
