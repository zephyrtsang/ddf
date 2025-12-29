package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.entity.dfs.FormFieldModuleConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;

import java.util.List;
import java.util.Set;

/**
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface FormFieldModuleConfigService extends IService<FormFieldModuleConfigEntity> {

    List<FormFieldModuleConfigEntity> moduleListByFullPathCode(FullPathCodeDTO dto);

    void upsert(List<FormFieldModuleConfigEntity> list);

    void saveModules(List<FormFieldRuleConfigEntity> list);
}

