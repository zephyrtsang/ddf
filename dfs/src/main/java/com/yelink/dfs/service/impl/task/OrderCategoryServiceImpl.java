package com.yelink.dfs.service.impl.task;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.task.OrderCategoryMapper;
import com.yelink.dfs.service.task.OrderCategoryService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfs.entity.task.OrderCategoryEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@AllArgsConstructor
@Slf4j
@Service
public class OrderCategoryServiceImpl extends ServiceImpl<OrderCategoryMapper, OrderCategoryEntity> implements OrderCategoryService {

    @Override
    public List<OrderCategoryEntity> getList(OrderCategoryEntity entity) {
        return this.lambdaQuery()
                .eq(StringUtils.isNotBlank(entity.getOrderCategory()), OrderCategoryEntity::getOrderCategory, entity.getOrderCategory())
                .list();
    }

    @Override
    public void add(OrderCategoryEntity entity) {
        OrderCategoryEntity one = this.lambdaQuery().eq(OrderCategoryEntity::getOrderCategory, entity.getOrderCategory()).one();
        if (one != null) {
            throw new ResponseException(RespCodeEnum.ORDER_TYPE_EXIST);
        }
        one = this.lambdaQuery().eq(OrderCategoryEntity::getOrderName, entity.getOrderName()).one();
        if (one != null) {
            throw new ResponseException(RespCodeEnum.ORDER_CATEGORY_NAME_EXIST);
        }
        entity.setIsSysData(false);
        this.save(entity);
    }

    @Override
    public void updateByCategory(OrderCategoryEntity entity) {
        OrderCategoryEntity one = this.lambdaQuery().eq(OrderCategoryEntity::getOrderCategory, entity.getOrderCategory()).one();
        if (one == null) {
            throw new ResponseException(RespCodeEnum.ORDER_CATEGORY_NOT_EXIST);
        }

        if (one.getIsSysData()) {
            throw new ResponseException(RespCodeEnum.SYS_DATA_MODIFY_FORBIDDEN);
        }

        //修改名字需要判断名字是否重复
        if (StringUtils.isNotBlank(entity.getOrderName())) {
            one = this.lambdaQuery().eq(OrderCategoryEntity::getOrderName, entity.getOrderName()).one();
            if (one != null && !one.getOrderCategory().equals(entity.getOrderCategory())) {
                throw new ResponseException(RespCodeEnum.ORDER_CATEGORY_NAME_EXIST);
            }
        }

        this.lambdaUpdate().eq(OrderCategoryEntity::getOrderCategory, entity.getOrderCategory()).update(entity);
    }

    @Override
    public void deleteByOrderCategory(String orderCategory) {
        OrderCategoryEntity one = this.lambdaQuery().eq(OrderCategoryEntity::getOrderCategory, orderCategory).one();
        if (one == null) {
            throw new ResponseException(RespCodeEnum.ORDER_CATEGORY_NOT_EXIST);
        }

        if (one.getIsSysData()) {
            throw new ResponseException(RespCodeEnum.SYS_DATA_MODIFY_FORBIDDEN);
        }

        this.lambdaUpdate().eq(OrderCategoryEntity::getOrderCategory, orderCategory).remove();
    }

    @Override
    public Map<String, String> getCodeNameMap(Collection<String> codes) {
        if(CollUtil.isEmpty(codes)) {
            return new HashMap<>(16);
        }
        return this.lambdaQuery().in(OrderCategoryEntity::getOrderCategory, codes).list().stream().collect(Collectors.toMap(OrderCategoryEntity::getOrderCategory, OrderCategoryEntity::getOrderName));
    }

    @Override
    public Map<String, String> getCodeNameMap() {
        return this.lambdaQuery().list().stream().collect(Collectors.toMap(OrderCategoryEntity::getOrderCategory, OrderCategoryEntity::getOrderName));

    }
}

