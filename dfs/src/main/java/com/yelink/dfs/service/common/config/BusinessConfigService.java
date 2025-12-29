package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.entity.dfs.BusinessConfigEntity;
import com.yelink.dfscommon.entity.dfs.BusinessConfigValueEntity;

import java.util.List;
import java.util.Map;

/**
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface BusinessConfigService extends IService<BusinessConfigEntity> {

    List<BusinessConfigEntity> getTreeByFullPathCode(String fullPathCode, Boolean isSetValue);

    BusinessConfigEntity getEntityById(Integer id);

    BusinessConfigEntity updateEntityById(BusinessConfigEntity configEntity);

    void verifyData(List<BusinessConfigValueEntity> valueList);

    void verifyCode(BusinessConfigEntity configEntity);

    BusinessConfigEntity saveEntity(BusinessConfigEntity configEntity);

    void deleteById(Integer id);

    /**
     * 查询某节点及节点下所有子节点的配置值，并包装成map返回，value是json格式数据
     *
     * @param dto
     * @return
     */
    Map<String, String> getValueMap(FullPathCodeDTO dto);

    /**
     * 查询某节点及节点下所有子节点的配置值，并包装成实体类返回
     *
     * @param dto
     * @return
     */
    <T> T getValueDto(FullPathCodeDTO dto, Class<T> clazz);

    /**
     * 查询某节点及节点下所有子节点的配置值，并包装成实体类列表返回
     * 响应结果实体需要继承BusinessConfigDTO
     *
     * @param dto
     * @param clazz
     * @return
     */
    <T extends FullPathCodeDTO> List<T> getValueDtoList(FullPathCodeDTO dto, Class<T> clazz);

    /**
     * 批量添加
     * @param list
     */
    void batchAdd(List<BusinessConfigEntity> list);
}

