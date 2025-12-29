package com.yelink.dfs.service.pack;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.pack.PackageSchemeEntity;
import com.yelink.dfs.entity.pack.dto.PackageSchemeDTO;
import com.yelink.dfs.entity.pack.dto.PackageSchemeRelateDataDTO;

import java.util.List;


/**
 * 包装方案Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
public interface PackageSchemeService extends IService<PackageSchemeEntity> {


    /**
     * 查询列表
     *
     * @param dto
     * @return
     */
    Page<PackageSchemeEntity> getList(PackageSchemeDTO dto);


    /**
     * 新增
     *
     * @param entity
     */
    PackageSchemeEntity addEntity(PackageSchemeEntity entity);

    /**
     * 修改
     *
     * @param entity
     */
    Boolean updateEntity(PackageSchemeEntity entity);


    PackageSchemeEntity getDetailById(Integer id);

    Boolean deleteById(Integer id);

    List<PackageSchemeRelateDataDTO> dataImpactAnalysis(String code);

    PackageSchemeEntity getDetailByCode(String code);

    List<PackageSchemeEntity> getDetailByCodes(List<String> codes);
}
