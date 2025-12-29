package com.yelink.dfs.service.common;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.config.dto.FileImportConfigEditDTO;
import com.yelink.dfscommon.entity.dfs.DictFileEntity;
import com.yelink.dfscommon.entity.dfs.FileImportConfigEntity;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
public interface FileImportConfigService extends IService<FileImportConfigEntity> {

    /**
     * 编辑
     * @param params 入参
     */
    void edit(List<FileImportConfigEditDTO> params);
}
