package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.MaterialConfigFieldEntity;
import com.yelink.dfs.entity.product.MaterialTypeConfigFieldEntity;
import com.yelink.dfscommon.dto.common.config.FormFieldOptionDTO;
import com.yelink.dfscommon.dto.common.config.FormFieldRuleSycnDTO;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-19 16:35
 */
public interface MaterialConfigFieldService extends IService<MaterialConfigFieldEntity> {

    /**
     * 更新物料类型字段配置
     *
     * @return
     */
    void update(MaterialConfigFieldEntity entity);

    /**
     * 设置类信息中物料扩展字段 @ExcelProperty注解的value值
     * 例：@ExcelProperty(value = "扩展字段1") 改成 @ExcelProperty(value = "扩展字段11111")
     *
     * @param exportClass
     */
    void setExcelPropertyAnnotationVale(Class<?> exportClass);

    /**
     * 同步修改到全局配置
     * @param materialTypeConfigFieldEntityList
     */
    void syncUpdate(List<MaterialTypeConfigFieldEntity> materialTypeConfigFieldEntityList);

    /**
     * 同步物料类型配置扩展字段的取值配置
     *
     * @param
     * @return
     */
    void sycnMaterialTypeOptionConf(FormFieldRuleSycnDTO sycnDTO);

    FormFieldOptionDTO getOptionConf(Integer id);

    /**
     * 批量更新物料类型字段配置
     *
     * @return
     */
    void batchUpdate(List<MaterialConfigFieldEntity> list);
}
