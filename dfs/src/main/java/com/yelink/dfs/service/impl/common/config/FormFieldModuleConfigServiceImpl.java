package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.mapper.common.config.FormFieldModuleConfigMapper;
import com.yelink.dfs.service.common.config.FormFieldModuleConfigService;
import com.yelink.dfscommon.constant.dfs.FormParentModuleEnum;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.entity.dfs.FormFieldModuleConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author zhenghengqiu
 * @since 2023-04-19 10:48:30
 */
@Slf4j
@Service
public class FormFieldModuleConfigServiceImpl extends ServiceImpl<FormFieldModuleConfigMapper, FormFieldModuleConfigEntity> implements FormFieldModuleConfigService {

    @Override
    public List<FormFieldModuleConfigEntity> moduleListByFullPathCode(FullPathCodeDTO dto) {
        return this.lambdaQuery().eq(FormFieldModuleConfigEntity::getFullPathCode, dto.getFullPathCode())
                .orderByAsc(FormFieldModuleConfigEntity::getSort).list();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void upsert(List<FormFieldModuleConfigEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (FormFieldModuleConfigEntity entity : list) {
            FormFieldModuleConfigEntity one = this.lambdaQuery().select(FormFieldModuleConfigEntity::getId)
                    .eq(FormFieldModuleConfigEntity::getFullPathCode, entity.getFullPathCode())
                    .eq(FormFieldModuleConfigEntity::getModuleCode, entity.getModuleCode())
                    .one();
            entity.setId(one != null ? one.getId() : null);
        }
        this.saveOrUpdateBatch(list);
    }

    @Override
    public void saveModules(List<FormFieldRuleConfigEntity> ruleList) {
        if (CollectionUtils.isEmpty(ruleList)) {
            return;
        }
        Set<String> fullPathCodes = ruleList.stream().map(FormFieldRuleConfigEntity::getFullPathCode).collect(Collectors.toSet());
        Set<String> moduleCodes = ruleList.stream().map(FormFieldRuleConfigEntity::getModuleCode).collect(Collectors.toSet());
        Set<String> fullModuleSet = this.lambdaQuery().in(FormFieldModuleConfigEntity::getFullPathCode, fullPathCodes)
                .in(FormFieldModuleConfigEntity::getModuleCode, moduleCodes)
                .list()
                .stream().map(o -> o.getFullPathCode() + Constant.UNDERLINE + o.getModuleCode()).collect(Collectors.toSet());
        List<FormFieldModuleConfigEntity> list = new ArrayList<>();
        for (FormFieldRuleConfigEntity ruleEntity : ruleList) {
            String fullModuleKey = ruleEntity.getFullPathCode() + Constant.UNDERLINE + ruleEntity.getModuleCode();
            if (fullModuleSet.contains(fullModuleKey)) {
                continue;
            }
            FormFieldModuleConfigEntity build = FormFieldModuleConfigEntity.builder()
                    .fullPathCode(ruleEntity.getFullPathCode())
                    .fieldNameFullPathCode(ruleEntity.getFieldNameFullPathCode())
                    .parentModuleCode(ruleEntity.getParentModuleCode())
                    .parentModuleName(FormParentModuleEnum.getNameByCode(ruleEntity.getParentModuleCode()))
                    .moduleCode(ruleEntity.getModuleCode()).haveSaveButton(true).haveAddButton(false).build();
            list.add(build);
            fullModuleSet.add(fullModuleKey);
        }
        this.saveBatch(list);
    }
}

