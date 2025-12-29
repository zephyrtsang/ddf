package com.yelink.dfs.service.statement.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.statement.ManageSourceParamEntity;
import com.yelink.dfs.mapper.statement.ManageSourceParamMapper;
import com.yelink.dfs.service.statement.ManageSourceParamService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 报表api数据源查询参数(DfsManageSourceParam)表服务实现类
 *
 * @author makejava
 * @since 2024-07-09 15:45:48
 */
@Service
public class ManageSourceParamServiceImpl extends ServiceImpl<ManageSourceParamMapper, ManageSourceParamEntity> implements ManageSourceParamService {


    @Override
    public List<ManageSourceParamEntity> listParamFields(String sourceCode) {
        List<ManageSourceParamEntity> params = this.lambdaQuery()
                .eq(ManageSourceParamEntity::getSourceCode, sourceCode)
                .list();
        return params;
    }
}

