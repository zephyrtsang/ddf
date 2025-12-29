package com.yelink.dfs.service.impl.target;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.TargetModelTagEntity;
import com.yelink.dfs.entity.target.TargetTagEntity;
import com.yelink.dfs.entity.target.dto.TargetTagInsertDTO;
import com.yelink.dfs.entity.target.dto.TargetTagUpdateDTO;
import com.yelink.dfs.mapper.target.TargetTagMapper;
import com.yelink.dfs.service.target.TargetModelTagService;
import com.yelink.dfs.service.target.TargetTagService;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 指标标签
 * @author shiqidi
 */
@Service
@Slf4j
public class TargetTagServiceImpl extends ServiceImpl<TargetTagMapper, TargetTagEntity> implements TargetTagService {

    @Resource
    private TargetModelTagService targetModelTagService;

    @Override
    public void add(TargetTagInsertDTO dto) {
        TargetTagEntity tag = BeanUtil.copyProperties(dto, TargetTagEntity.class);
        tag.setCreateTime(new Date());
        this.save(tag);
    }

    @Override
    public void update(TargetTagUpdateDTO dto) {
        TargetTagEntity tag = BeanUtil.copyProperties(dto, TargetTagEntity.class);
        tag.setUpdateTime(new Date());
        this.updateById(tag);
    }

    @Override
    public void delete(Integer id) {
        TargetTagEntity tag = getById(id);
        if(tag == null) {
            return;
        }
        if(Boolean.TRUE.equals(tag.getIsInner())) {
            throw new ResponseException("系统内置标签, 不可删除");
        }
        boolean exists = targetModelTagService.lambdaQuery().eq(TargetModelTagEntity::getTargetTagCode, tag.getCode()).exists();
        if(exists) {
            throw new ResponseException("该标签已被引用，无法删除");
        }
        removeById(id);
        targetModelTagService.lambdaUpdate().eq(TargetModelTagEntity::getTargetTagCode, tag.getCode()).remove();
    }

    @Override
    public Map<String, TargetTagEntity> codeMap(List<String> codes) {
        List<TargetTagEntity> list = CollUtil.isEmpty(codes)? Collections.emptyList() : this.lambdaQuery().in(TargetTagEntity::getCode, codes).list();
        return list.stream().collect(Collectors.toMap(TargetTagEntity::getCode, Function.identity()));
    }
}
