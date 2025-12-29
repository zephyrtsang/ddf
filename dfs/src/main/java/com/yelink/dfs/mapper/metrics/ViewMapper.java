package com.yelink.dfs.mapper.metrics;

import com.yelink.dfs.open.v1.metrics.dto.TableColumn;
import com.yelink.dfs.open.v1.metrics.dto.TableDefinition;
import com.yelink.dfs.open.v1.metrics.dto.View;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface ViewMapper {

    @Select("SELECT * FROM information_schema.views WHERE table_schema = 'dfs_metrics'")
    List<View> getViews();

    @Select("SELECT * FROM information_schema.tables WHERE table_type='BASE TABLE' and table_schema = 'dfs_metrics'")
    List<TableDefinition> getTables();

    @Select("SELECT * FROM information_schema.columns WHERE table_schema = #{dataBase} and table_name = #{tableName}")
    List<TableColumn> getTableColumn(@Param("dataBase") String dataBase, @Param("tableName") String tableName);

    @Select("SELECT TABLE_COMMENT FROM INFORMATION_SCHEMA.TABLES WHERE table_schema = #{dataBase} and table_name = #{tableName}")
    String getTableComment(@Param("dataBase") String dataBase, @Param("tableName") String tableName);

    @Select("SELECT * FROM ${wholeTableName} limit 10")
    List<Map<String, Object>> select10(@Param("wholeTableName") String wholeTableName);

    @Select("SHOW CREATE TABLE ${wholeTableName}")
    Map<String, String> getDefinition(@Param("wholeTableName") String tableName);
}
