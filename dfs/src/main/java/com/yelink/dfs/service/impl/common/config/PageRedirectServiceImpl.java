package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.mapper.common.config.PageRedirectMapper;
import com.yelink.dfs.service.common.config.PageRedirectParamService;
import com.yelink.dfs.service.common.config.PageRedirectService;
import com.yelink.dfscommon.constant.PageRedirectTagEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.common.config.PageRedirectParamDTO;
import com.yelink.dfscommon.dto.common.config.PageRedirectSelectDTO;
import com.yelink.dfscommon.entity.dfs.PageRedirectEntity;
import com.yelink.dfscommon.entity.dfs.PageRedirectParamEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhenghengqiu
 * @since 2023-04-19 10:48:30
 */
@Slf4j
@Service
public class PageRedirectServiceImpl extends ServiceImpl<PageRedirectMapper, PageRedirectEntity> implements PageRedirectService {

    @Autowired
    private PageRedirectParamService paramService;

    @Override
    public Page<PageRedirectEntity> getPage(PageRedirectSelectDTO selectDTO) {
        Page<PageRedirectEntity> page = selectDTO.buildPage();

        LambdaQueryWrapper<PageRedirectEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(selectDTO.getState()), PageRedirectEntity::getState, selectDTO.getState())
                .like(StringUtils.isNotBlank(selectDTO.getRedirectCode()), PageRedirectEntity::getRedirectCode, selectDTO.getRedirectCode())
                .like(StringUtils.isNotBlank(selectDTO.getRedirectLocation()), PageRedirectEntity::getRedirectLocation, selectDTO.getRedirectLocation())
                .eq(StringUtils.isNotBlank(selectDTO.getTag()),PageRedirectEntity::getTag,selectDTO.getTag());
        if(StringUtils.isNotBlank(selectDTO.getTags())) {
            wrapper .in(PageRedirectEntity::getTag, selectDTO.getTags().split(Constant.SEP));
        }
        page = this.page(page, wrapper);
        for (PageRedirectEntity record : page.getRecords()) {
            record.setParams(paramService.lambdaQuery().eq(PageRedirectParamEntity::getRedirectCode, record.getRedirectCode()).list());
            record.setTagName(PageRedirectTagEnum.getNameByCode(record.getTag()));
        }
        return page;
    }

    @Override
    public void insert(PageRedirectEntity entity) {
        // 校验编码是否重复
        Long count = this.lambdaQuery().eq(PageRedirectEntity::getRedirectCode, entity.getRedirectCode()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.REDIRECT_CODE_IS_DUPLICATE);
        }
        this.save(entity);
        entity.getParams().forEach(param -> param.setRedirectCode(entity.getRedirectCode()));
        paramService.saveBatch(entity.getParams());
    }

    @Override
    public void update(PageRedirectEntity entity) {
        // 校验编码是否重复
        Long count = this.lambdaQuery()
                .ne(PageRedirectEntity::getId, entity.getId())
                .eq(PageRedirectEntity::getRedirectCode, entity.getRedirectCode()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.REDIRECT_CODE_IS_DUPLICATE);
        }
        this.updateById(entity);
        paramService.lambdaUpdate().eq(PageRedirectParamEntity::getRedirectCode, entity.getRedirectCode()).remove();
        entity.getParams().forEach(param -> param.setRedirectCode(entity.getRedirectCode()));
        paramService.saveBatch(entity.getParams());
    }

    @Override
    public void delete(PageRedirectParamDTO paramDTO) {
        this.lambdaUpdate().eq(PageRedirectEntity::getRedirectCode, paramDTO.getRedirectCode()).remove();
        paramService.lambdaUpdate().eq(PageRedirectParamEntity::getRedirectCode, paramDTO.getRedirectCode()).remove();
    }

    @Override
    public PageRedirectEntity detail(PageRedirectParamDTO paramDTO) {
        PageRedirectEntity entity = this.lambdaQuery().eq(PageRedirectEntity::getRedirectCode, paramDTO.getRedirectCode()).one();
        List<PageRedirectParamEntity> paramEntities = paramService.lambdaQuery()
                .eq(PageRedirectParamEntity::getRedirectCode, paramDTO.getRedirectCode())
                .list();
        entity.setParams(paramEntities);
        return entity;
    }


}

