package com.yelink.dfs.service.code;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeExtendEntity;

import java.util.List;

/**
 * @author Generated
 * @Description 条码扩展表服务接口
 * @Date 2024
 */
public interface ProductFlowCodeExtendService extends IService<ProductFlowCodeExtendEntity> {

    /**
     * 保存扩展信息
     * @param newEntity
     */
    void save(ProductFlowCodeEntity newEntity);

    /**
     * 设置扩展信息
     * @param codeEntities
     */
    void setExtendEntity(List<ProductFlowCodeEntity> codeEntities);

    /**
     * 保存扩展信息
     * @param codeEntities
     */
    void saveOrUpdateBatch(List<ProductFlowCodeEntity> codeEntities);
}
