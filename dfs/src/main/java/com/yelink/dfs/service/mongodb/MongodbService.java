package com.yelink.dfs.service.mongodb;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.open.v1.mongodb.dto.ConditionDTO;
import com.yelink.dfs.open.v1.mongodb.dto.SortDTO;

import java.util.List;
import java.util.Map;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-02 12:09
 */
public interface MongodbService {

    /**
     * 分页查询
     *
     * @param conditions
     * @param sort
     * @param collectionName
     * @param current
     * @param size
     * @return
     */
    Page<Map> page(List<ConditionDTO> conditions, SortDTO sort, String collectionName, Integer current, Integer size);

    <T> Page<T> page(List<ConditionDTO> conditions, SortDTO sort, Class<T> tClass, Integer current, Integer size);

    /**
     * 条件查询一个
     *
     * @param conditions
     * @param sort
     * @param collectionName
     * @return
     */
    Map findOne(List<ConditionDTO> conditions, SortDTO sort, String collectionName);

    /**
     * 条件查询一个
     *
     * @param conditions
     * @param sort
     * @param tClass
     * @param <T>
     * @return
     */
    <T> T findOne(List<ConditionDTO> conditions, SortDTO sort, Class<T> tClass);


    /**
     * 通过id查询
     *
     * @param id
     * @param collectionName
     * @return
     */
    Map findById(String id, String collectionName);

    /**
     * 新增
     *
     * @param object
     * @param collectionName
     * @return
     */
    Object add(Object object, String collectionName);

    /**
     * 根据id覆盖更新
     *
     * @param object
     * @param collectionName
     */
    void updateAllById(Object object, String collectionName);

    /**
     * 根据条件覆盖更新
     *
     * @param object
     * @param collectionName
     * @param conditions
     */
    void updateAllByConditions(Object object, String collectionName, List<ConditionDTO> conditions);

    /**
     * 根据id部分更新
     *
     * @param object
     * @param collectionName
     */
    void updateSectionalById(Object object, String collectionName);

    /**
     * 根据条件部分更新
     *
     * @param object
     * @param collectionName
     * @param conditions
     */
    void updateSectionalByConditions(Object object, String collectionName, List<ConditionDTO> conditions);

    /**
     * 根据id删除
     *
     * @param id
     * @param collectionName
     */
    void deleteById(String id, String collectionName);

    /**
     * 根据条件删除
     *
     * @param collectionName
     * @param conditions
     */
    void deleteByConditions(String collectionName, List<ConditionDTO> conditions);

    /**
     * 添加索引
     *
     * @param fields
     * @param collectionName
     */
    void addIndices(String fields, String collectionName);

    /**
     * 创建时序数据库
     *
     * @param timeFiled
     * @param collectionStr
     * @param metaField
     */
    void createTimeSeriesDataBase(String timeFiled, String metaField, String collectionStr);

    void createDeviceTimeSeriesDataBase(String timeFiled, String metaField, String collectionStr);

    /**
     * 添加索引
     *
     * @param field
     * @param collectionName
     */
    void addIndex(String field, String collectionName);
}
