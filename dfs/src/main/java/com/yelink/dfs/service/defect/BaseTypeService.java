package com.yelink.dfs.service.defect;

import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;

import java.util.List;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-22 14:32
 */
public interface BaseTypeService {

    /**
     * 获取类型列表
     *
     * @param typeCode
     * @return
     */
    List<TypeEnumDTO> getTypeList(String typeCode, String name);

    /**
     * 添加所有类型
     *
     * @param list
     * @param typeCode
     */
    void addTypeList(List<TypeEnumDTO> list, String typeCode);

    /**
     * 删除所有类型
     *
     * @param typeCode
     */
    void removeAllType(String typeCode);

    /**
     * 添加单个类型
     *
     * @param typeCode
     * @param dto
     * @param username
     */
    void addType(String typeCode, TypeEnumDTO dto, String username);

    /**
     * 修改单个类型
     *
     * @param typeCode
     * @param dto
     * @param username
     */
    void updateType(String typeCode, TypeEnumDTO dto, String username);

    /**
     * 删除单个类型
     *
     * @param typeCode
     * @param code
     */
    void removeTypeByCode(String typeCode, String code);

    /**
     * 获取名称
     *
     * @param typeCode
     * @param code
     * @return
     */
    DictEntity getEntityByCode(String typeCode, String code);

    DictEntity getEntityByName(String typeCode, String name);

    /**
     * 获取不良类型名称
     *
     * @param defectType
     * @return
     */
    String getDefectTypeNameByCode(String defectType);

    String getDefectTypeByName(String defectType);

    /**
     * 获取维修类型名称
     *
     * @param maintainType
     * @return
     */
    String getMaintainTypeNameByCode(String maintainType);

    String getMaintainTypeByName(String maintainTypeName);

    List<String> getDefectTypesByLikeName(String defectTypeName);
}
