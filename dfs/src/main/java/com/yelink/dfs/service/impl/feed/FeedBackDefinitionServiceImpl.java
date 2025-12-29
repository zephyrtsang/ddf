package com.yelink.dfs.service.impl.feed;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.feed.FeedBackDefinitionEntity;
import com.yelink.dfs.mapper.feed.FeedBackDefinitionMapper;
import com.yelink.dfs.service.feed.FeedBackDefinitionService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @author yangyang
 * @Date 2022/3/29 18:03
 */
@Slf4j
@AllArgsConstructor
@Service
public class FeedBackDefinitionServiceImpl extends ServiceImpl<FeedBackDefinitionMapper, FeedBackDefinitionEntity> implements FeedBackDefinitionService {


    private SysUserService sysUserService;

    /**
     * 查询品质反馈列表
     *
     * @param feedBackDefinitionEntity
     * @return
     */
    @Override
    public Page<FeedBackDefinitionEntity> getList(FeedBackDefinitionEntity feedBackDefinitionEntity) {
        LambdaQueryWrapper<FeedBackDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(wrapper, FeedBackDefinitionEntity::getMaterialCode, feedBackDefinitionEntity.getMaterialCode());
        WrapperUtil.like(wrapper, FeedBackDefinitionEntity::getMaterialName, feedBackDefinitionEntity.getMaterialName());
        if (StringUtils.isNotBlank(feedBackDefinitionEntity.getTypes())) {
            String[] split = feedBackDefinitionEntity.getTypes().split(Constant.SEP);
            wrapper.in(FeedBackDefinitionEntity::getType, Arrays.asList(split));
        }
        WrapperUtil.like(wrapper, FeedBackDefinitionEntity::getStandard, feedBackDefinitionEntity.getStandard());
        wrapper.orderByDesc(FeedBackDefinitionEntity::getCreateTime);
        Page<FeedBackDefinitionEntity> page = new Page<>();
        if (feedBackDefinitionEntity.getCurrentPage() == null || feedBackDefinitionEntity.getSize() == null) {
            List<FeedBackDefinitionEntity> list = list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(feedBackDefinitionEntity.getCurrentPage(), feedBackDefinitionEntity.getSize()), wrapper);
        }
        for (FeedBackDefinitionEntity feedBackDefinitionEntityTemp : page.getRecords()) {
            feedBackDefinitionEntityTemp.setCreateBy(sysUserService.getNicknameByUsername(feedBackDefinitionEntityTemp.getCreateBy()));
            feedBackDefinitionEntityTemp.setUpdateBy(sysUserService.getNicknameByUsername(feedBackDefinitionEntityTemp.getUpdateBy()));
        }
        return page;

    }
}
