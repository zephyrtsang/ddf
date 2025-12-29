package com.yelink.dfs.mapper.pack;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.pack.PackageOrderEntity;

/**
 * FlightConfigurationMapper
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
public interface PackageOrderMapper extends BaseMapper<PackageOrderEntity> {

    /**
     * 根据ID查询工单（不走mybatis plus缓存）
     * @param id
     * @return
     */
    PackageOrderEntity selectByIdNoCache(Integer id);
}
