package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.MaterialConfigFieldEntity;
import com.yelink.dfs.entity.product.MaterialTypeConfigFieldEntity;
import com.yelink.dfs.open.v2.common.config.vo.MaterialExtendUsingFieldVO;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-19 16:35
 */
public interface MaterialTypeConfigFieldService extends IService<MaterialTypeConfigFieldEntity> {

    /**
     * 增加物料类型可配置字段配置
     *
     * @param materialTypeId   物料类型id
     * @param materialTypeName 物料类型名称
     */
    void addMaterialTypeFieldConfig(Integer materialTypeId, String materialTypeName, String userName, List<MaterialTypeConfigFieldEntity> materialTypeConfigFieldEntityList);

    /**
     * 获取没有启用的物料字段
     *
     * @return
     */
    List<String> getNoEnableMaterialFields();

    /**
     * 获取有启用字段全集
     *
     * @return
     */
    List<MaterialExtendUsingFieldVO> listUsing();

    /**
     * 查询启用状态的物料扩展字段
     *
     * @return
     */
    List<MaterialExtendUsingFieldVO> getMaterialExtendField();

    /**
     * 查询对应物料类型的字段配置
     *
     * @return
     */
    List<MaterialTypeConfigFieldEntity> detailByMaterialTypeId(Integer materialTypeId);

    List<MaterialConfigFieldEntity> list(Integer isUsing);
}
