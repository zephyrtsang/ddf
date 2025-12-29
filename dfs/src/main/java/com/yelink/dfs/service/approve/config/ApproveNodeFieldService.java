package com.yelink.dfs.service.approve.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.approve.config.ApproveNodeFieldEntity;
import com.yelink.dfs.entity.approve.config.dto.ApproveFullPathCodeDTO;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
public interface ApproveNodeFieldService extends IService<ApproveNodeFieldEntity> {

    List<ApproveNodeFieldEntity> getNodeModuleField(ApproveFullPathCodeDTO dto);
}
