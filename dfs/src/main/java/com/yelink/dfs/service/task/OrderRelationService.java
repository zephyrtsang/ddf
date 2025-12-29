package com.yelink.dfs.service.task;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.task.OrderRelationEntity;
import com.yelink.dfs.entity.task.dto.OrderRelationDeleteDTO;
import com.yelink.dfs.entity.task.dto.OrderRelationSelectDTO;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
public interface OrderRelationService extends IService<OrderRelationEntity> {

    /**
     * 查询单据关系
     *
     * @param dto
     * @return
     */
    List<OrderRelationEntity> getList(OrderRelationSelectDTO dto);

    /**
     * 添加单据关系
     *
     * @param entity
     */
    void add(OrderRelationEntity entity);

    /**
     * 根据条件更新
     *
     * @param entity
     */
    void updateByCondition(OrderRelationEntity entity);

    /**
     * 删除单据关系
     * @param dto
     */
    void delete(OrderRelationDeleteDTO dto);
}

