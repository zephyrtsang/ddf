package com.yelink.dfs.mapper.supplier;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.supplier.SupplierMaterialEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * SupplierMaterialMapper
 *
 * @author zhuangweiqin
 * @Date 2021-04-07 15:26
 */
public interface SupplierMaterialMapper extends BaseMapper<SupplierMaterialEntity> {

    Page<SupplierMaterialEntity> getList(String sql, Page<Object> page);

    /**
     * 查询供应商未绑定的物料列表
     *
     * @param supplierId 供应商ID
     * @return 未绑定的物料列表
     */
    List<MaterialEntity> getNotExistMaterials(@Param("supplierId") Integer supplierId);
}
