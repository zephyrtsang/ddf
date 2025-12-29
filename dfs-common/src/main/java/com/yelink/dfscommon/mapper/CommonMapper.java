package com.yelink.dfscommon.mapper;

import com.yelink.dfscommon.dto.DataDelSchema;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * @author idea
 */
public interface CommonMapper {

    /**
     * 截断表
     * @param tableName 表名
     */
    @Update("truncate table ${tableName}")
    void truncateTable(@Param("tableName") String tableName);

    /**
     * 删除表
     * @param tableName 表名
     */
    @Delete("drop table ${tableName}")
    void dropTable(@Param("tableName") String tableName);

    /**
     * 查当前库中是否存在某张表
     * @param tableName 表名
     * @return 是否存在
     */
    @Select("SELECT count(1) from information_schema.`TABLES` WHERE table_name = #{tableName} and table_schema = ( SELECT DATABASE () ) LIMIT 1")
    Boolean exitTable(@Param("tableName") String tableName);

    /**
     * 查当前库中的表
     * @return 所有表集合
     */
    @Select("SELECT `TABLE_NAME` from information_schema.`TABLES` WHERE table_schema = ( SELECT DATABASE () ) ")
    List<String> allTable();

    /**
     * 查表行数的计数
     * @param tableName 表名
     * @return 表行数的计数
     */
    @Select("SELECT IFNULL(SUM(`table_rows`),0) FROM `information_schema`.`tables` WHERE `table_name` = #{tableName}")
    long tableRowCount(@Param("tableName") String tableName);

    /**
     * 查某张表的某一列 包含某些值的个数
     * @param dto 入参
     * @return 计数
     */
    @Select("<script>" +
            "SELECT count(1) FROM ${dto.tableSchema}.${dto.tableName} WHERE ${dto.columnName} in \n" +
            "<foreach collection='dto.values' index='index' item='item' open='(' separator=',' close=')'>#{item}</foreach> \n" +
            "</script>"
    )
    long countData(@Param("dto") DataDelSchema dto);

    /**
     * 查某张表的某一列 包含某些值的数据
     * @param dto 入参
     * @return 所包含的行数据
     */
    @Select("<script>" +
            "SELECT * FROM ${dto.tableSchema}.${dto.tableName} WHERE ${dto.columnName} in \n" +
            "<foreach collection='dto.values' index='index' item='item' open='(' separator=',' close=')'>#{item}</foreach> \n" +
            "</script>"
    )
    List<Map<String, Object>> listData(@Param("dto") DataDelSchema dto);

    /**
     * 删除某张表的某一列 包含某些值
     * @param dto 入参
     * @return 影响行数
     */
    @Delete("<script>" +
            "DELETE FROM ${dto.tableSchema}.${dto.tableName} WHERE ${dto.columnName} in \n" +
            "<foreach collection='dto.values' index='index' item='item' open='(' separator=',' close=')'>#{item}</foreach> \n" +
            "</script>"
    )
    long deleteDate(@Param("dto") DataDelSchema dto);


    /**
     * 查个库是否存在
     * @param dbName 入参
     * @return 计数
     */
    @Select("SELECT count(1) FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME = #{dbName};")
    long countDb(@Param("dbName") String dbName);
}
