package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeListEntity;
import com.yelink.dfs.entity.product.dto.MaterialAttributeListDTO;
import com.yelink.dfs.entity.product.dto.MaterialAttributeListDefaultConfigDTO;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
public interface MaterialAttributeListService extends IService<MaterialAttributeListEntity> {

    /**
     * 获取物料属性清单
     * @param materialCodes
     * @return
     */
    List<MaterialAttributeListEntity> getList(List<String> materialCodes);

    /**
     * 根据物料类型获取所有物料属性合集
     *
     * @return
     */
     List<MaterialAttributeEntity> listByMaterialType(Integer materialTypeId);

    /**
     * 根据物料获取对应属性
     *
     * @param materialCode
     * @return
     */
     List<MaterialAttributeListEntity> listAttributeByMaterial(String materialCode);
    /**
     * 保存
     * @param dto
     */
    void save(MaterialAttributeListDTO dto);

    /**
     * 添加默认项
     * @param dto
     */
    void addDefaultConfig(MaterialAttributeListDefaultConfigDTO dto);
}
