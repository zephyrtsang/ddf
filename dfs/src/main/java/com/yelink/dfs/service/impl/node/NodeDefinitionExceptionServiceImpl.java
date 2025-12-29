package com.yelink.dfs.service.impl.node;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.node.NodeDefinitionExceptionEntity;
import com.yelink.dfs.mapper.node.NodeDefinitionExceptionMapper;
import com.yelink.dfs.service.node.NodeDefinitionExceptionService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-22 10:34
 */
@Service
public class NodeDefinitionExceptionServiceImpl extends ServiceImpl<NodeDefinitionExceptionMapper, NodeDefinitionExceptionEntity> implements NodeDefinitionExceptionService {

    @Override
    public List<NodeDefinitionExceptionEntity> getEntityByExceptionId(Integer exceptionId) {
        QueryWrapper<NodeDefinitionExceptionEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(NodeDefinitionExceptionEntity::getNodeExceptionId, exceptionId);
        return this.list(wrapper);
    }

    @Override
    public List<NodeDefinitionExceptionEntity> getListByNodeDefinitionId(Integer nodeDefinitionId) {
        QueryWrapper<NodeDefinitionExceptionEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(NodeDefinitionExceptionEntity::getNodeDefinitionId, nodeDefinitionId);
        return this.list(wrapper);
    }
}
