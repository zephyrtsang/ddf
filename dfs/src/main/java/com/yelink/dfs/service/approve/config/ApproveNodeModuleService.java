package com.yelink.dfs.service.approve.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.approve.config.ApproveNodeModuleEntity;
import com.yelink.dfs.entity.approve.config.dto.ApproveFullPathCodeDTO;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
public interface ApproveNodeModuleService extends IService<ApproveNodeModuleEntity> {

    /**
     * 查询审批节点模块信息
     *
     * @param dto
     * @return
     */
    List<ApproveNodeModuleEntity> getNodeModule(ApproveFullPathCodeDTO dto);

}
