package com.yelink.dfs.service.impl.target;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetModelTagEntity;
import com.yelink.dfs.entity.target.TargetTagEntity;
import com.yelink.dfs.mapper.target.TargetModelTagMapper;
import com.yelink.dfs.service.target.TargetModelTagService;
import com.yelink.dfs.service.target.TargetTagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 指标标签
 * @author shiqidi
 */
@Service
@Slf4j
public class TargetModelTagServiceImpl extends ServiceImpl<TargetModelTagMapper, TargetModelTagEntity> implements TargetModelTagService {

    @Resource
    private TargetTagService targetTagService;

    @Override
    public void removeByTargetModelId(Integer targetModelId) {
        this.lambdaUpdate().eq(TargetModelTagEntity::getTargetModelId, targetModelId).remove();
    }

    @Override
    public void setTargetTags(List<TargetModelEntity> targetModels) {
        if(CollUtil.isEmpty(targetModels)) {
            return;
        }
        List<Integer> targetModelIds = targetModels.stream().map(TargetModelEntity::getId).collect(Collectors.toList());
        // 关联表
        List<TargetModelTagEntity> targetModelTags = this.lambdaQuery().in(TargetModelTagEntity::getTargetModelId, targetModelIds).list();
        List<String> tagCodes = targetModelTags.stream().map(TargetModelTagEntity::getTargetTagCode).collect(Collectors.toList());
        Map<String, TargetTagEntity> codeMap = targetTagService.codeMap(tagCodes);
        //
        Map<Integer, List<TargetTagEntity>> targetModelIdTagsGroup = targetModelTags.stream().collect(Collectors.groupingBy(
                TargetModelTagEntity::getTargetModelId,
                Collectors.mapping(e -> codeMap.get(e.getTargetTagCode()), Collectors.toList())
        ));
        for (TargetModelEntity targetModel : targetModels) {
            List<TargetTagEntity> tags = targetModelIdTagsGroup.get(targetModel.getId());
            targetModel.setTargetTags(tags);
        }
    }
}
