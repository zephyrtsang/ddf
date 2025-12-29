package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.dto.MaterialAttributeSelectDTO;
import com.yelink.dfscommon.common.service.ImportDataService;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.entity.common.BatchChangeStateDTO;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeEntity;

import java.io.InputStream;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
public interface MaterialAttributeService extends IService<MaterialAttributeEntity>, ImportDataService {

    Page<MaterialAttributeEntity> getList(MaterialAttributeSelectDTO selectDTO);

    void saveEntity(MaterialAttributeEntity entity);

    void updateEntity(MaterialAttributeEntity entity);

    void delete(Integer id);

    MaterialAttributeEntity detail(Integer id);

    Boolean batchUpdateState(BatchChangeStateDTO batchApprovalDTO, String username);

    /**
     * 异步导入数据
     * @param fileName
     * @param inputStream
     * @param operationUsername
     */
    void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey);

    /**
     * 获取保存的进度对象
     * @return
     */
    ImportProgressDTO importProgress();
}
