package com.yelink.dfs.service.impl.node;


import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.node.NodeDefinitionExceptionEntity;
import com.yelink.dfs.entity.node.NodeExceptionEntity;
import com.yelink.dfs.mapper.node.NodeExceptionMapper;
import com.yelink.dfs.service.node.NodeDefinitionExceptionService;
import com.yelink.dfs.service.node.NodeExceptionService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-22 10:34
 */
@Service
@AllArgsConstructor
public class NodeExceptionServiceImpl extends ServiceImpl<NodeExceptionMapper, NodeExceptionEntity> implements NodeExceptionService {
    private SysUserService userService;
    private NodeDefinitionExceptionService nodeDefinitionExceptionService;

    @Override
    public Page<NodeExceptionEntity> getList(Integer size, Integer current, String nodeExceptionName) {
        LambdaQueryWrapper<NodeExceptionEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(wrapper, NodeExceptionEntity::getNodeExceptionDescribe, nodeExceptionName);
        wrapper.orderByDesc(NodeExceptionEntity::getCreateTime);
        wrapper.orderByDesc(NodeExceptionEntity::getId);
        Page<NodeExceptionEntity> page = new Page<>();
        if (current == null || size == null) {
            List<NodeExceptionEntity> list = list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(current, size), wrapper);
        }
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            page.getRecords().forEach(this::showName);
        }
        return page;
    }

    /**
     * 展示创建人、修改人名称
     *
     * @param entity
     */
    private void showName(NodeExceptionEntity entity) {
        String createByName = userService.getNicknameByUsername(entity.getCreateBy());
        entity.setCreateByName(createByName);
        String updateByName = userService.getNicknameByUsername(entity.getUpdateBy());
        entity.setUpdateByName(updateByName);

    }

    @Override
    public Boolean add(NodeExceptionEntity entity) {
        //校验节点异常代号的唯一性
        QueryWrapper<NodeExceptionEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(NodeExceptionEntity::getNodeExceptionCode, entity.getNodeExceptionCode());
        NodeExceptionEntity one = this.getOne(wrapper);
        //重复则提示
        if (one != null) {
            throw new ResponseException(RespCodeEnum.NODE_EXCEPTION_CODE_REPEAT);
        }
        return this.save(entity);
    }

    @Override
    public Boolean edit(NodeExceptionEntity entity) {
        return this.updateById(entity);
    }

    @Override
    public Boolean delete(Integer id) {
        //删除之前需校验，如果有被引用则不让删除
        List<NodeDefinitionExceptionEntity> list = nodeDefinitionExceptionService.getEntityByExceptionId(id);
        if (!CollectionUtils.isEmpty(list)) {
            throw new ResponseException(RespCodeEnum.NODE_EXCEPTION_CODE_REFERENCED);
        }
        return this.removeById(id);
    }
}
