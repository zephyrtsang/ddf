package com.yelink.dfs.service.task;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.task.OrderCategoryEntity;

import java.util.Collection;
import java.util.List;
import java.util.Map;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
public interface OrderCategoryService extends IService<OrderCategoryEntity> {

    /**
     * 查询单据类型
     *
     * @param entity
     * @return
     */
    List<OrderCategoryEntity> getList(OrderCategoryEntity entity);

    /**
     * 新增单据类型
     *
     * @param entity
     */
    void add(OrderCategoryEntity entity);

    /**
     * 更新单据类型信息
     *
     * @param entity
     */
    void updateByCategory(OrderCategoryEntity entity);

    /**
     * 删除单据信息
     *
     * @param orderCategory
     */
    void deleteByOrderCategory(String orderCategory);

    /**
     * 获取 编码-名称 映射
     * @param codes 编码集合
     * @return map
     */
    Map<String, String> getCodeNameMap(Collection<String> codes);
    Map<String, String> getCodeNameMap();
}

