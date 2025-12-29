package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.dto.AuxiliaryAttrValueSelectDTO;
import com.yelink.dfs.open.v2.material.dto.AuxiliaryAttrValueQueryDTO;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrValueEntity;

import java.util.List;


/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
public interface AuxiliaryAttrValueService extends IService<AuxiliaryAttrValueEntity> {

    /**
     * 查询特征值列表
     *
     * @param valueDTO
     * @return
     */
    List<AuxiliaryAttrValueEntity> getList(AuxiliaryAttrValueSelectDTO valueDTO);

    /**
     * 保存
     * @param entity
     */
    void add(AuxiliaryAttrEntity entity);

    Page<AuxiliaryAttrValueEntity> getList2(AuxiliaryAttrValueQueryDTO dto);
}
