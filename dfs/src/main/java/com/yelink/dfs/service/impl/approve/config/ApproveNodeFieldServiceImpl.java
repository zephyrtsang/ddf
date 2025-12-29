package com.yelink.dfs.service.impl.approve.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.approve.config.ApproveNodeFieldEntity;
import com.yelink.dfs.entity.approve.config.dto.ApproveFullPathCodeDTO;
import com.yelink.dfs.mapper.approve.config.ApproveNodeFieldMapper;
import com.yelink.dfs.service.approve.config.ApproveNodeFieldService;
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
public class ApproveNodeFieldServiceImpl extends ServiceImpl<ApproveNodeFieldMapper, ApproveNodeFieldEntity> implements ApproveNodeFieldService {

    @Override
    public List<ApproveNodeFieldEntity> getNodeModuleField(ApproveFullPathCodeDTO dto) {
        return this.lambdaQuery().eq(ApproveNodeFieldEntity::getFullPathCode, dto.getFullPathCode())
                .list();
    }
}
