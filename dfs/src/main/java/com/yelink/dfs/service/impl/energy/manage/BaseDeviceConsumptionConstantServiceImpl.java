package com.yelink.dfs.service.impl.energy.manage;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.energy.manage.BaseDeviceConsumptionConstantEntity;
import com.yelink.dfs.service.energy.manage.BaseDeviceConsumptionConstantService;

import java.lang.reflect.ParameterizedType;
import java.util.Date;
import java.util.Optional;

/**
 * 通用的 能耗实时
 *
 * @author idea
 */
public abstract class BaseDeviceConsumptionConstantServiceImpl<M extends BaseMapper<T>, T extends BaseDeviceConsumptionConstantEntity<T>> extends ServiceImpl<M, T> implements BaseDeviceConsumptionConstantService<T> {

    public final Class<T> tClass;


    @SuppressWarnings("unchecked")
    public BaseDeviceConsumptionConstantServiceImpl() {
        ParameterizedType type = (ParameterizedType) this.getClass().getGenericSuperclass();
        tClass = (Class<T>) type.getActualTypeArguments()[1];
    }

    @Override
    public Double getNewVal(Integer deviceId, Date startTime, Date endTime) {
        LambdaQueryWrapper<T> wrapper = Wrappers.lambdaQuery(tClass);
        T one = this.getOne(wrapper
                .eq(T::getDeviceId, deviceId)
                .between(T::getRecordDate, startTime, endTime)
                .orderByDesc(T::getRecordDate)
                .orderByDesc(T::getId)
                .last("limit 1")
        );
        return Optional.ofNullable(one).map(T::getConsumption).orElse(null);
    }
}
