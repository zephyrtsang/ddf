package com.yelink.dfs.service.pack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.pack.PackageOrderEntity;
import com.yelink.dfs.entity.pack.PackageOrderFacEntity;

import java.util.List;


/**
 * 包装方案Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
public interface PackageOrderFacService extends IService<PackageOrderFacEntity> {

    /**
     * 保存工单工位关联信息
     *
     * @param entity
     */
    void add(PackageOrderEntity entity);

    List<PackageOrderFacEntity> getList(List<Integer> packageOrderIds);
}
