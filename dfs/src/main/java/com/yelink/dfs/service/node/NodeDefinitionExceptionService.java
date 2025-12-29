package com.yelink.dfs.service.node;


import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.node.NodeDefinitionExceptionEntity;

import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-22 10:34
 */
public interface NodeDefinitionExceptionService extends IService<NodeDefinitionExceptionEntity> {
    /**
     * 通过节点异常Id获取绑定的数据
     *
     * @param exceptionId
     * @return
     */
    List<NodeDefinitionExceptionEntity> getEntityByExceptionId(Integer exceptionId);

    /**
     * 通过节点定义id获取绑定的数据
     *
     * @param id
     * @return
     */
    List<NodeDefinitionExceptionEntity> getListByNodeDefinitionId(Integer id);
}
