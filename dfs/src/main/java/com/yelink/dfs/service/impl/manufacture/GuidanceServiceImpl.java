package com.yelink.dfs.service.impl.manufacture;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.manufacture.GuidanceEntity;
import com.yelink.dfs.mapper.manufacture.GuidanceMapper;
import com.yelink.dfs.service.manufacture.GuidanceService;
import com.yelink.dfscommon.utils.WrapperUtil;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:14
 */
@Service
public class GuidanceServiceImpl extends ServiceImpl<GuidanceMapper, GuidanceEntity> implements GuidanceService {

    @Override
    public Page<GuidanceEntity> getList(String code, String title, Integer current, Integer size) {

        QueryWrapper<GuidanceEntity> wrapper = new QueryWrapper<>();
        LambdaQueryWrapper<GuidanceEntity> lambda = wrapper.lambda();
        WrapperUtil.eq(lambda, GuidanceEntity::getProductCode, code);
        WrapperUtil.like(lambda, GuidanceEntity::getTitle, title);
        return this.page(new Page<>(current, size), wrapper);
    }
}
