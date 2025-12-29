package com.yelink.dfs.service.screen;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.screen.ComponentDataEntity;
import com.yelink.dfscommon.dto.ImportProgressDTO;

import java.io.InputStream;


/**
 * Service
 *
 * @author yijx
 * @Date 2021-10-25 12:44
 */
public interface ComponentDataService extends IService<ComponentDataEntity> {

    /**
     * 假数据导入
     * @param originalFilename
     * @param inputStream
     * @param username
     * @param dataEntity
     */
    void sycImportData(String originalFilename, InputStream inputStream, String username, ComponentDataEntity dataEntity);

    /**
     * 获取导入的进度
     * @param appId
     * @param componentId
     * @return
     */
    ImportProgressDTO importProgress(String appId, String componentId);
}
