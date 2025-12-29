package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.ProductionInspectionPlanEntity;
import com.yelink.dfs.entity.order.dto.ProductionInspectionPlanSelectDTO;


/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-06 18:04
 */
public interface ProductionInspectionPlanService extends IService<ProductionInspectionPlanEntity> {
    /**
     * 列表
     * 
     * @param selectDTO
     * @return
     */
    Page<ProductionInspectionPlanEntity> getList(ProductionInspectionPlanSelectDTO selectDTO);

    /**
     * 新增
     *
     * @param entity
     * @return
     */
    Boolean add(ProductionInspectionPlanEntity entity);

    /**
     * 编辑
     *
     * @param entity
     * @return
     */
    Boolean edit(ProductionInspectionPlanEntity entity);

    /**
     * 删除
     *
     * @param id
     * @return
     */
    Boolean delete(Integer id);

    /**
     * 详情
     *
     * @param id
     * @return
     */
    ProductionInspectionPlanEntity getEntityById(Integer id);

}
