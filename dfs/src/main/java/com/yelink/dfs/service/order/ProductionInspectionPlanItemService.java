package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.ProductionInspectionPlanItemEntity;

import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-06 18:04
 */
public interface ProductionInspectionPlanItemService extends IService<ProductionInspectionPlanItemEntity> {
    /**
     * 通过生产检查方案id删除绑定关系
     *
     * @param planId
     */
    void deleteByPlanId(Integer planId);

    /**
     * 通过方案id获取绑定的数据
     *
     * @param planId
     * @return
     */
    List<ProductionInspectionPlanItemEntity> getByPlanId(Integer planId);
}
