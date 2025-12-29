package com.yelink.dfs.service.pack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.pack.PackageSchemeMaterialEntity;

import java.util.List;


/**
 * 包装方案Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
public interface PackageSchemeMaterialService extends IService<PackageSchemeMaterialEntity> {

    List<PackageSchemeMaterialEntity> getMaterials(List<String> schemeCodes);
}
