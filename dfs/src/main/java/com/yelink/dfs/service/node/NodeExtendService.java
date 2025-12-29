package com.yelink.dfs.service.node;


import com.yelink.dfs.entity.node.NodeProcessReportRecordEntity;

import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-22 10:34
 */
public interface NodeExtendService {

    /**
     * 通过数据源获取数据列表
     *
     * @param dataSource
     * @param entity
     * @return
     */
    List<String> getFledValues(String dataSource, NodeProcessReportRecordEntity entity);
}
