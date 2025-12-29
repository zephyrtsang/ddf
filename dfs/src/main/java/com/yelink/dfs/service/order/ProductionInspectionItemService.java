package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.ProductionInspectionItemEntity;
import com.yelink.dfs.entity.order.dto.ProductionInspectionItemSelectDTO;


/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-06 18:04
 */
public interface ProductionInspectionItemService extends IService<ProductionInspectionItemEntity> {
    /**
     * 列表
     * 
     * @param selectDTO
     * @return
     */
    Page<ProductionInspectionItemEntity> getList(ProductionInspectionItemSelectDTO selectDTO);

    /**
     * 新增
     *
     * @param entity
     * @return
     */
    Boolean add(ProductionInspectionItemEntity entity);

    /**
     * 编辑
     *
     * @param entity
     * @return
     */
    Boolean edit(ProductionInspectionItemEntity entity);

    /**
     * 详情
     *
     * @param id
     * @return
     */
    ProductionInspectionItemEntity getEntityById(Integer id);

    /**
     * 删除
     *
     * @param id
     * @return
     */
    Boolean delete(Integer id);
}
