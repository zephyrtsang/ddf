package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.dto.MaterialAttributeTypeSelectDTO;
import com.yelink.dfscommon.common.service.ImportDataService;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeTypeEntity;

import java.io.InputStream;
import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
public interface MaterialAttributeTypeService extends IService<MaterialAttributeTypeEntity>, ImportDataService {

    List<MaterialAttributeTypeEntity> getTree();

    /**
     * 查询属性分类列表
     * @param selectDTO
     * @return
     */
    Page<MaterialAttributeTypeEntity> getList(MaterialAttributeTypeSelectDTO selectDTO);

    void delete(Integer id);

    MaterialAttributeTypeEntity detail(Integer id);

    void saveEntity(MaterialAttributeTypeEntity entity);

    void updateEntity(MaterialAttributeTypeEntity entity);

    void seqAdjust(List<MaterialAttributeTypeEntity> list);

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
