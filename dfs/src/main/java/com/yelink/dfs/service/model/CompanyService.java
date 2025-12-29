package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.CompanyEntity;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:01
 */
public interface CompanyService extends IService<CompanyEntity> {

    /**
     * 获取公司信息
     *
     * @return
     */
    CompanyEntity detail();

    /**
     * 更新公司信息
     *
     * @param companyEntity
     * @return
     */
    void updateEntity(CompanyEntity companyEntity);
}
