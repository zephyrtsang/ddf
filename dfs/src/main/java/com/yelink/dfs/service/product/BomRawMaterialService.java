package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfscommon.dto.dfs.BomRawMaterialsQuantityDTO;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-10 13:16
 */
public interface BomRawMaterialService extends IService<BomRawMaterialEntity> {
    /**
     * 通过bom_id获取bom关联的原料信息
     * @param bomId
     * @return
     */
    List<BomRawMaterialEntity> getListByBomId(Integer bomId);

    /**
     * 过滤联产品和副产品(均为产出品)  的原料信息
     * @param bomId
     * @return
     */
    List<BomRawMaterialEntity> getListByBomIdFilterOutputProduct(Integer bomId);

    /**
     * 通过bomId移除绑定的原料
     * @param id
     */
    void removeByBomId(Integer id);

    /**
     * 获取BOM清单中物料的领料申请数量、领料数量、退料数量、当前领用数量。
     *
     * @param workOrderNumber 生产工单号
     * @param bomRawMaterials List
     * @return List<BomRawMaterialsQuantityDTO>
     */
    List<BomRawMaterialsQuantityDTO> getBomRawMaterialsQuantity(String workOrderNumber, List<BomRawMaterialsQuantityDTO> bomRawMaterials);

}
