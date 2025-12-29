package com.yelink.dfs.service.impl.task;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.task.dto.OrderRelationSelectDTO;
import com.yelink.dfs.mapper.task.OrderRelationMapper;
import com.yelink.dfs.service.task.OrderRelationService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfs.entity.task.OrderRelationEntity;
import com.yelink.dfs.entity.task.dto.OrderRelationDeleteDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@AllArgsConstructor
@Slf4j
@Service
public class OrderRelationServiceImpl extends ServiceImpl<OrderRelationMapper, OrderRelationEntity> implements OrderRelationService {

    @Override
    public List<OrderRelationEntity> getList(OrderRelationSelectDTO dto) {
        return this.lambdaQuery()
                .eq(StringUtils.isNotBlank(dto.getUpstreamOrderCategory()), OrderRelationEntity::getUpstreamOrderCategory, dto.getUpstreamOrderCategory())
                .eq(StringUtils.isNotBlank(dto.getDownstreamOrderCategory()), OrderRelationEntity::getDownstreamOrderCategory, dto.getDownstreamOrderCategory())
                .list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(OrderRelationEntity entity) {
        OrderRelationEntity one = this.lambdaQuery()
                .eq(OrderRelationEntity::getUpstreamOrderCategory, entity.getUpstreamOrderCategory())
                .eq(OrderRelationEntity::getDownstreamOrderCategory, entity.getDownstreamOrderCategory())
                .one();
        if (one != null) {
            throw new ResponseException(RespCodeEnum.ORDER_RELATION_EXIST);
        }
        entity.setIsSysData(false);
        save(entity);
        // 先插入后再检验
        checkCycle(entity);
    }

    @Override
    public void updateByCondition(OrderRelationEntity entity) {
        OrderRelationEntity one = this.getById(entity.getId());
        if(one == null) {
            throw new ResponseException(RespCodeEnum.ORDER_RELATION_NOT_EXIST);
        }
        if (one.getIsSysData()) {
            throw new ResponseException(RespCodeEnum.SYS_DATA_MODIFY_FORBIDDEN);
        }
        checkCycle(entity);
        updateById(entity);
    }

    @Override
    public void delete(OrderRelationDeleteDTO dto) {
        OrderRelationEntity one;
        //通过id删除
        if (dto.getId() != null) {
            one = this.getById(dto.getId());
        } else if (StringUtils.isBlank(dto.getUpstreamOrderCategory()) && StringUtils.isBlank(dto.getDownstreamOrderCategory())) {
            //通过上下游单据删除
            one = this.lambdaQuery()
                    .eq(OrderRelationEntity::getUpstreamOrderCategory, dto.getUpstreamOrderCategory())
                    .eq(OrderRelationEntity::getDownstreamOrderCategory, dto.getDownstreamOrderCategory()).one();
        } else {
            throw new ResponseException(RespCodeEnum.PARAM_EXCEPTION);
        }

        if (one == null) {
            return;
        }
        if (one.getIsSysData()) {
            throw new ResponseException(RespCodeEnum.SYS_DATA_DELETE_FORBIDDEN);
        }
        this.removeById(one.getId());
    }

    /**
     * 校验是否会循环
     * @param target 目标关系
     */
    private void checkCycle(OrderRelationEntity target) {
        Set<String> existUniCode = new HashSet<>();
        innerCheckCycle(target, existUniCode);
    }

    private void innerCheckCycle(OrderRelationEntity target, Set<String> existUniCode) {
        // 直接一直往下找即可
        List<OrderRelationEntity> nextRelations = this.lambdaQuery()
                .eq(OrderRelationEntity::getUpstreamOrderCategory, target.getDownstreamOrderCategory())
                .list();
        for (OrderRelationEntity nextRelation : nextRelations) {
            if(existUniCode.contains(nextRelation.buildUniCode())) {
                throw new ResponseException(RespCodeEnum.ORDER_RELATION_IS_CYCLE);
            }
            existUniCode.add(nextRelation.buildUniCode());
            innerCheckCycle(nextRelation, existUniCode);
        }
    }

}

