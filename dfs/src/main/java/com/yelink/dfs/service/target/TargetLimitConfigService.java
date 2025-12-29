package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.target.TargetLimitTypeEnum;
import com.yelink.dfs.entity.target.TargetLimitConfigEntity;

import java.util.List;

/**
 * 指标限制配置
 * @author shiqidi
 */
public interface TargetLimitConfigService extends IService<TargetLimitConfigEntity> {

    /**
     * 获取配置列表
     * @param type 类型
     * @return  配置列表
     */
    List<TargetLimitConfigEntity> listByType(TargetLimitTypeEnum type);
}
