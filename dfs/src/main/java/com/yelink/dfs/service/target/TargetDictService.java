package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.TargetDictEntity;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-01 15:10
 */
public interface TargetDictService extends IService<TargetDictEntity> {
    /**
     * 通过指标名查询指标
     *
     * @param targetName
     * @return
     */
    TargetDictEntity getByTargetName(String targetName);
}
