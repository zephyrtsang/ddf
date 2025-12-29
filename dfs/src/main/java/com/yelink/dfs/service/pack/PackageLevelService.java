package com.yelink.dfs.service.pack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.pack.PackageLevelEntity;
import com.yelink.dfs.entity.pack.PackageSchemeEntity;

import java.util.List;
import java.util.Map;


/**
 * 包装方案Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
public interface PackageLevelService extends IService<PackageLevelEntity> {


    List<PackageLevelEntity> getBySchemeCode(String schemeCode);

    Boolean deleteBySchemeCode(String schemeCode);

    /**
     * 通过包装层级id获取对应包装方案的所有的包装层级
     *
     * @param packageLevelId
     * @return
     */
    List<PackageLevelEntity> listPackageLevelByPackageLevelId(Integer packageLevelId);

    List<PackageLevelEntity> getLevels(List<String> schemeCodes);

    void showName(List<PackageLevelEntity> list);

    void add(List<PackageLevelEntity> packageLevelEntities, PackageSchemeEntity schemeEntity);

    /**
     * 根据层级ID查询同层所有的被包装物料
     * @param packageLevelId
     * @return
     */
    List<PackageLevelEntity> getSameLevelMaterials(Integer packageLevelId);

    /**
     * 查询包装方案的最大层级数
     * @param schemeCode
     * @return
     */
    Integer getMaxLevel(String schemeCode);

    /**
     * 查询本层总包装系数
     * @param schemeCodes
     * @return
     */
    Map<Integer, Double> getLevelTotalPackageFactor(List<String> schemeCodes);
}
