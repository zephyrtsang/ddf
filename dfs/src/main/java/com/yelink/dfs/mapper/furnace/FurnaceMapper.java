package com.yelink.dfs.mapper.furnace;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.furnace.FurnaceEntity;
import org.springframework.stereotype.Repository;

/**
 * FurnaceMapper
 *
 * @author xiong
 * @Date 2021-08-03 12:02
 */
@Repository
public interface FurnaceMapper extends BaseMapper<FurnaceEntity> {

    /**
     * 获取当天之前最新的炉次
     */
    FurnaceEntity getNewestFurnaceNotIncludeToday();

}
