package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.ProductionInspectionProjectTeamEntity;
import com.yelink.dfs.entity.order.dto.ProductionInspectionProjectTeamSelectDTO;


/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-06 18:04
 */
public interface ProductionInspectionProjectTeamService extends IService<ProductionInspectionProjectTeamEntity> {
    /**
     * 列表
     * 
     * @param selectDTO
     * @return
     */
    Page<ProductionInspectionProjectTeamEntity> getList(ProductionInspectionProjectTeamSelectDTO selectDTO);

    /**
     * 新增
     *
     * @param entity
     * @return
     */
    Boolean add(ProductionInspectionProjectTeamEntity entity);

    /**
     * 编辑
     *
     * @param entity
     * @return
     */
    Boolean edit(ProductionInspectionProjectTeamEntity entity);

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
    ProductionInspectionProjectTeamEntity getEntityById(Integer id);

}
