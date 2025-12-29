package com.yelink.dfs.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.TableEntity;
import com.yelink.dfs.entity.sys.dto.ReturnSqlDTO;
import com.yelink.dfs.entity.sys.dto.SelectSqlDTO;
import com.yelink.dfs.entity.sys.dto.TableCreateOrUpdateDTO;
import com.yelink.dfs.entity.sys.dto.TableDeleteDTO;
import com.yelink.dfs.entity.sys.dto.TableSelectDTO;
import com.yelink.dfscommon.dto.CommonTableDTO;
import com.yelink.dfscommon.dto.dfs.TargetFieldOptionDTO;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.metrics.api.dto.TableColumnDTO;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * TableService
 *
 * @author zhuang
 * @Date 2021-04-25
 */
public interface TableService extends IService<TableEntity> {
    /**
     * 分页查询dfs数据库表信息
     *
     * @param page         分页
     * @param tableName    表名
     * @param tableComment 表中文名
     * @return List<CommonTableDTO>
     */
    Page<CommonTableDTO> getDfsTableList(Page page, String tableName, String tableComment);

    /**
     * 获取dfs数据库表信息
     *
     * @return List<CommonTableDTO>
     */
    List<CommonTableDTO> getAllDfsTable();

    /**
     * 清理数据
     *
     * @param tableName 数据库表名
     * @param time      时间
     */
    void cleanDfsData(String tableName, String time);

    /**
     * 查询表结构列表
     *
     * @return
     */
    Page<TableEntity> getTableConfList(TableSelectDTO selectDTO);


    /**
     * 添加表结构
     *
     * @param
     */
    void createTableStructure(TableCreateOrUpdateDTO createDto);

    /**
     * 更新表结构
     *
     * @return
     */
    void updateTableStructure(TableCreateOrUpdateDTO dto);

    /**
     * 删除表结构
     *
     * @return
     */
    void deleteTableStructure(TableDeleteDTO deleteDTO);

    /**
     * 添加表视图
     *
     * @param
     */
    void createTableView(String tableSchema, String tableName, String script);

    /**
     * 删除表视图
     *
     * @param
     */
    void deleteTableView(String tableSchema, String tableName);

    /**
     * 检验查询sql的合法性
     *
     * @return
     */
    ReturnSqlDTO sqlIsValid(SelectSqlDTO dto);

    /**
     * 格式化触发时间
     * select * from user where ${time > @TRIGGER_TIME}  -> select * from user where time > '2021-04-25 10:00:00'
     * @param sql 原始语句
     * @param triggerTime 时间 不传则 -> select * from user where 1 = 1'
     * @return 格式化后的语句
     */
    String formatTriggerTime(String sql, Date triggerTime);
    /**
     * 创建表索引
     *
     * @param
     * @return
     */
    void dropAndCreateTableIndex(TableCreateOrUpdateDTO dto);

    /**
     * 执行sql，将查询的数据插入到对应表中
     */
    void insertOrUpdateData(String tableSchema, String tableName, String sql);

    /**
     * 将集合转换成插入sql语句 并执行
     * @param tableSchema 库
     * @param tableName 表
     * @param collection 要插入/更新的 集合
     */
    void insertOrUpdateData(String tableSchema, String tableName, Collection<Map<String, Object>> collection);

    /**
     * 删除表
     */
    void dropTable(String tableSchema, String tableName);

    /**
     * 添加表结构定义
     */
    void saveTableConf(TableCreateOrUpdateDTO tableDTO);

    /**
     * sql数据预览，预览5条数据
     *
     * @return
     */
    List<LinkedHashMap<String, Object>> dataPreview(SelectSqlDTO dto);

    /**
     * 设置表字段的取值范围
     *
     * @return
     */
    void setFieldValue(TargetFieldOptionDTO dto);

    /**
     * 获取表字段的取值配置
     *
     * @return
     */
    TargetFieldOptionDTO getFieldValueDetail(Integer id);

    List<TableEntity> getTableConfigs(String tableSchema, String tableName);

    List<LinkedHashMap<String, Object>> executeQuerySql(String selectSql);

    /**
     * 格式化查询结果
     * @param records sql查询的结果集
     * @param <C> 列
     * @param <R> 行
     */
    default <C extends Collection<R>, R extends Map<String, Object>> void formatterQueryR(C records){
        for (R record : records) {
            record.replaceAll((key, value) -> {
                if (value instanceof Date && !(value instanceof Timestamp)) {
                    return DateUtil.dateStr((Date) value);
                }
                return value;
            });
        }
    }

    void refreshTable(List<TableColumnDTO> refreshList);
}
