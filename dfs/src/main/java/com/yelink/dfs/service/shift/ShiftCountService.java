package com.yelink.dfs.service.shift;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.shift.ShiftCountEntity;
import com.yelink.dfs.entity.shift.ShiftInputFinishDTO;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-26 21:44
 */
public interface ShiftCountService extends IService<ShiftCountEntity> {

    /**
     * 查询当班产量
     *
     * @return
     */
    ShiftInputFinishDTO getCurrentShiftCount();
}
