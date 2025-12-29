package com.yelink.dfs.service.impl.approve.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.approve.config.ApproveNodeModuleEntity;
import com.yelink.dfs.entity.approve.config.dto.ApproveFullPathCodeDTO;
import com.yelink.dfs.mapper.approve.config.ApproveNodeModuleMapper;
import com.yelink.dfs.service.approve.config.ApproveNodeModuleService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Service
@AllArgsConstructor
public class ApproveNodeModuleServiceImpl extends ServiceImpl<ApproveNodeModuleMapper, ApproveNodeModuleEntity> implements ApproveNodeModuleService {

    @Override
    public List<ApproveNodeModuleEntity> getNodeModule(ApproveFullPathCodeDTO dto) {
        return this.lambdaQuery().eq(ApproveNodeModuleEntity::getFullPathCode, dto.getFullPathCode())
                .orderByAsc(ApproveNodeModuleEntity::getSeq)
                .list();
    }

}
