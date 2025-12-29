package com.yelink.dfs.mapper.sys;


import java.util.List;

/**
 * TableMapper
 *
 * @author zhuang
 * @Date 2021-4-25
 */
public interface RunSqlMapper {

    /**
     * 运行sql脚本
     *
     * @param sqlStr
     */
    void runSqlBySqlStr(String sqlStr);

    /**
     * 运行sql脚本
     *
     * @param sqlList
     */
    void runSqlBySqlList(List<String> sqlList);

    /**
     * 清空表数据
     *
     * @param database
     * @return
     */
    List<String> truncateAllTable(String database);
}
