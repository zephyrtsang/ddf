package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.dto.common.config.FieldMappingSelectDTO;
import com.yelink.dfscommon.entity.dfs.FieldMappingEntity;

import java.util.List;

/**
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface FieldMappingService extends IService<FieldMappingEntity> {

    /**
     * 获取字段下推映射关系列表
     *
     * @param selectDTO
     */
    List<FieldMappingEntity> getFieldMappingList(FieldMappingSelectDTO selectDTO);

}

