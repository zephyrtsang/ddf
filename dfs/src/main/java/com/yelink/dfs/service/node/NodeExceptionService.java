package com.yelink.dfs.service.node;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.node.NodeExceptionEntity;


/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-22 10:34
 */
public interface NodeExceptionService extends IService<NodeExceptionEntity> {
    /**
     * 节点异常列表
     *
     * @param size
     * @param current
     * @param nodeExceptionName
     * @return
     */
    Page<NodeExceptionEntity> getList(Integer size, Integer current, String nodeExceptionName);

    /**
     * 新增
     *
     * @param entity
     * @return
     */
    Boolean add(NodeExceptionEntity entity);

    /***
     * 编辑
     * @param entity
     * @return
     */
    Boolean edit(NodeExceptionEntity entity);

    /**
     * 删除
     *
     * @param id
     * @return
     */
    Boolean delete(Integer id);
}
