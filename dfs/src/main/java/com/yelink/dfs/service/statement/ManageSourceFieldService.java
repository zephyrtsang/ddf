package com.yelink.dfs.service.statement;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.statement.ManageSourceFieldEntity;

import java.util.List;

/**
 * 报表数据源字段表(DfsManageSourceField)表服务接口
 *
 * @author makejava
 * @since 2024-07-09 15:45:47
 */
public interface ManageSourceFieldService extends IService<ManageSourceFieldEntity> {

    /**
     * 自定义数据源中表对应的字段
     */
    List<ManageSourceFieldEntity> listTableFields(String tableSchema, String tableName);

    /**
     * 自定义数据源中表对应的字段
     */
    List<ManageSourceFieldEntity> listTableFields(String sourceCode);
}

