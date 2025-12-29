package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.open.v2.material.dto.AuxiliaryAttrSkuQueryDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuAndAttrDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuInsertResDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrSkuEntity;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
public interface MaterialAuxiliaryAttrSkuService extends IService<MaterialAuxiliaryAttrSkuEntity> {
    List<MaterialAuxiliaryAttrSkuEntity> getAttrList(MaterialSkuAndAttrDTO skuDTO);

    MaterialSkuInsertResDTO add(List<MaterialAuxiliaryAttrSkuEntity> list, String username);

    /**
     * 给指定物料增加sku配置
     * @param materialCode
     * @param attrValueNames  特征值列表
     * @param username
     * @return
     */
    MaterialSkuInsertResDTO add(String materialCode, Set<String> attrValueNames,String username);

    /**
     * 事务传播途径不同
     */
    MaterialSkuInsertResDTO addByNewTrans(String materialCode, List<String> attrValueNames,String username);

    List<MaterialAuxiliaryAttrSkuEntity> selectSkuList(List<String> materialCodes, List<MaterialSkuSelectDTO> auxiliaryAttrs, Integer skuConditionSize);

    void syncSku(List<MaterialAuxiliaryAttrSkuEntity> list);


    Page<MaterialAuxiliaryAttrSkuEntity> getAttrList2(@Valid AuxiliaryAttrSkuQueryDTO dto);
}
