package com.yelink.dfs.service.impl.manufacture;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.manufacture.WeighingEntity;
import com.yelink.dfs.mapper.manufacture.WeighingMapper;
import com.yelink.dfs.service.manufacture.WeighingService;
import com.yelink.dfscommon.utils.WrapperUtil;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-22 16:01
 */
@Service
public class WeighingServiceImpl extends ServiceImpl<WeighingMapper, WeighingEntity> implements WeighingService {


    /**
     * @param batchNumber 批次编号
     * @param carNum      车牌号
     * @param driverName  司机姓名
     * @param current     当前页
     * @param size        分页大小
     * @return
     */
    @Override
    public Page<WeighingEntity> list(String batchNumber, String carNum, String driverName, Long start, Long end, Integer current, Integer size) {
        QueryWrapper<WeighingEntity> wrapper = new QueryWrapper<>();
        LambdaQueryWrapper<WeighingEntity> lambda = wrapper.lambda();
        WrapperUtil.eq(lambda, WeighingEntity::getBatchNumber, batchNumber);
        WrapperUtil.eq(lambda, WeighingEntity::getCarNumber, carNum);
        WrapperUtil.like(lambda, WeighingEntity::getDriverName, driverName);
        if (start != null && end != null) {
            Date startDate = new Date(start);
            Date endDate = new Date(end);
            lambda.between(WeighingEntity::getCreateTime, startDate, endDate);
        }
        lambda.orderByDesc(WeighingEntity::getCreateTime)
                .orderByDesc(WeighingEntity::getWeighingId);
        return this.page(new Page(current, size), wrapper);
    }
}
