package com.yelink.dfs.service.statement.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.statement.ManageSourceFieldEntity;
import com.yelink.dfs.mapper.statement.ManageSourceFieldMapper;
import com.yelink.dfs.service.statement.ManageSourceFieldService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 报表数据源字段表(DfsManageSourceField)表服务实现类
 *
 * @author makejava
 * @since 2024-07-09 15:45:48
 */
@Service
public class ManageSourceFieldServiceImpl extends ServiceImpl<ManageSourceFieldMapper, ManageSourceFieldEntity> implements ManageSourceFieldService {

    @Override
    public List<ManageSourceFieldEntity> listTableFields(String tableSchema, String tableName) {
        List<ManageSourceFieldEntity> fields = this.lambdaQuery()
                .eq(ManageSourceFieldEntity::getTableSchema, tableSchema)
                .eq(ManageSourceFieldEntity::getTableName, tableName)
                .orderByAsc(ManageSourceFieldEntity::getId)
                .list();
        return fields;
    }

    @Override
    public List<ManageSourceFieldEntity> listTableFields(String sourceCode) {
        List<ManageSourceFieldEntity> fields = this.lambdaQuery()
                .eq(ManageSourceFieldEntity::getSourceCode, sourceCode)
                .orderByAsc(ManageSourceFieldEntity::getId)
                .list();
        return fields;
    }
}

