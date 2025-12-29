package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderMaterialListMaterialEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/1 14:51
 */
public interface WorkOrderMaterialListMaterialService extends IService<WorkOrderMaterialListMaterialEntity> {

    /**
     * 查询对应 用料清单物料
     *
     * @param materialListId 生产订单用料清单id
     * @return
     */
    List<WorkOrderMaterialListMaterialEntity> listMaterialListMaterials(Integer materialListId);

    /**
     * 调整用料清单物料的位置，呈现标准件与替代件的子父级关系
     *
     * @param
     * @return
     */
    List<WorkOrderMaterialListMaterialEntity> sortMaterialEntities(List<WorkOrderMaterialListMaterialEntity> materialEntities);

    /**
     * 计算未领数量、累计计划数量、累计领用数量
     */
    void calQuantity(WorkOrderMaterialListMaterialEntity materialEntity);

    /**
     * 处理和排序物料行（包括BOM信息、库存信息等完整处理）
     *
     * @param materials 物料行列表
     * @return 处理后的物料行列表
     */
    List<WorkOrderMaterialListMaterialEntity> processAndSortMaterials(List<WorkOrderMaterialListMaterialEntity> materials);

    /**
     * 批量计算未领数量、累计计划数量、累计领用数量
     *
     * @param materials 物料行列表
     */
    void batchCalQuantity(List<WorkOrderMaterialListMaterialEntity> materials);
}
