package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.BindEntity;
import com.yelink.dfs.entity.target.TargetInstanceCollectEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-08 10:06
 */
public interface TargetInstanceCollectService extends IService<TargetInstanceCollectEntity> {


    /**
     * 查询该个体已绑定的所有采集器
     *
     * @param instanceType 实例类型
     * @param instanceId   实例Id
     * @return
     */
    List<BindEntity> getAllCollector(String instanceType, Integer instanceId, String targetName);
}
