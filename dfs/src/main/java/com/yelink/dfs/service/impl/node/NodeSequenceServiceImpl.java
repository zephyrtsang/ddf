package com.yelink.dfs.service.impl.node;


import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.node.NodeSequenceEntity;
import com.yelink.dfs.mapper.node.NodeSequenceMapper;
import com.yelink.dfs.service.node.NodeSequenceService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-22 10:34
 */
@Service
@AllArgsConstructor
public class NodeSequenceServiceImpl extends ServiceImpl<NodeSequenceMapper, NodeSequenceEntity> implements NodeSequenceService {

    @Override
    public void insert(String configureCode, List<NodeSequenceEntity> nodeSequenceList, String username) {
        if (!CollectionUtils.isEmpty(nodeSequenceList)) {
            Date now = new Date();
            for (NodeSequenceEntity nodeSequenceEntity : nodeSequenceList) {
                nodeSequenceEntity.setId(null);
                nodeSequenceEntity.setNodeConfigureCode(configureCode);
                nodeSequenceEntity.setCreateBy(username);
                nodeSequenceEntity.setCreateTime(now);
            }
            this.saveBatch(nodeSequenceList);
        }
    }

    @Override
    public void deleteByNodeConfigureCode(String configureCode) {
        QueryWrapper<NodeSequenceEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(NodeSequenceEntity::getNodeConfigureCode, configureCode);
        this.remove(wrapper);
    }

    @Override
    public List<NodeSequenceEntity> selectByNodeConfigureCode(String configureCode) {
        QueryWrapper<NodeSequenceEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(NodeSequenceEntity::getNodeConfigureCode, configureCode)
                .orderByAsc(NodeSequenceEntity::getSequence);
        return this.list(wrapper);
    }

    @Override
    public List<NodeSequenceEntity> listBy(String nodeConfigureCode, boolean isSelect) {
        QueryWrapper<NodeSequenceEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .eq(NodeSequenceEntity::getNodeConfigureCode, nodeConfigureCode)
                .eq(NodeSequenceEntity::getIsSelect,true)
                .orderByAsc(NodeSequenceEntity::getSequence);
        return this.list(wrapper);
    }
}
