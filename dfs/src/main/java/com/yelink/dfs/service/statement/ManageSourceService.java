package com.yelink.dfs.service.statement;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.yelink.dfs.entity.statement.ManageSourceEntity;

import java.util.List;

/**
 * 报表数据源(DfsManageSource)表服务接口
 *
 * @author makejava
 * @since 2024-06-26 10:32:10
 */
public interface ManageSourceService extends IService<ManageSourceEntity> {

    /**
     * 查询可以添加自定义数据源的自定义指标
     */
    List<JSONObject> listTarget(String sourceType);

    /**
     * 新增
     *      这个方法后续不用管,注意是给之前版本的Java脚本执行的
     * @param source
     */
    @Deprecated
    void addDataSource(List<ManageSourceEntity> source);

    /**
     * 新增
     */
    void addDataSource2(List<ManageSourceEntity> source);

    /**
     * 分页查询自定义数据源
     */
    Page<ManageSourceEntity> listBySourceType(Integer current, Integer size, String sourceType);

    /**
     * 编辑/更新自定义数据源
     */
    void updateDataSource(ManageSourceEntity manageSource);

    /**
     * 详情
     */
    ManageSourceEntity dataSourceDetail(String sourceCode);

    /**
     * 删除自定义数据源
     */
    void deleteDataSource(List<String> sourceCodes);


    /**
     * 测试数据装换
     */
    List<JsonNode> testTransform(ManageSourceEntity source);
}

