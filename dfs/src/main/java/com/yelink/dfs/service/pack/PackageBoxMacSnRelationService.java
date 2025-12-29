package com.yelink.dfs.service.pack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.pack.PackageBoxMacSnRelationEntity;

import java.util.List;

/**
 * @description:
 * @author: shuang
 * @time: 2023/3/3
 */
public interface PackageBoxMacSnRelationService extends IService<PackageBoxMacSnRelationEntity> {

    /**
     * 保存关联关系
     *
     * @param boxId 箱id
     * @param boxNumber
     * @param nameplateSn
     */
    void saveRelation(Integer boxId, String boxNumber, String nameplateSn);

    /**
     * 保存关联关系(包装工单)
     *
     * @param boxId 箱id
     * @param boxNumber
     * @param nameplateSn
     */
    void savePackageOrderRelation(Integer boxId, String boxNumber, String nameplateSn);

    /**
     * listRelation
     *
     * @param boxNumber
     * @param nameplateSn
     * @return
     */
    List<PackageBoxMacSnRelationEntity> listRelation(String boxNumber, String nameplateSn);
}
