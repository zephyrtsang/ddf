package com.yelink.dfs.service.supplier;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.supplier.SupplierMaterialEntity;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialQueryDTO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierMaterialVO;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.entity.dfs.supplier.SupplierMaterialSelectDTO;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-07 15:26
 */
public interface SupplierMaterialService extends IService<SupplierMaterialEntity> {

    /**
     * 删除供应商物料
     *
     * @param materialId
     * @param supplierId
     */
    SupplierMaterialEntity removeEntityById(Integer materialId, Integer supplierId);

    /**
     * 通过供应商id删除关联关系
     *
     * @param supplierId
     */
    void removeBySupplierId(Integer supplierId);

    /**
     * 通过供应商id删除关联关系
     *
     * @param materialId
     */
    void removeByMaterialId(Integer materialId);

    /**
     * 查询供应商物料清单列表
     *
     * @param
     * @return
     */
    Page<SupplierMaterialEntity> getSupplierMaterialListByCondition(SupplierMaterialSelectDTO dto);

    List<CommonType> getMaterialAllState();

    Page<SupplierMaterialVO> getSupplierMaterialList2(SupplierMaterialQueryDTO dto);
}
