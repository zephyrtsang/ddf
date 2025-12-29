package com.yelink.dfs.service.sys;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.sys.SysRouteEntity;
import com.yelink.dfs.open.v1.sys.dto.SysRouteAndPermissionInsertDTO;
import com.yelink.dfs.open.v1.sys.dto.SysRouteAndPermissionUpdateDTO;
import com.yelink.dfs.open.v1.sys.dto.SysRouteAndPermissionVO;

import java.util.List;

/**
 * @author zhuang
 * @Date 2021-04-25
 */
public interface SysRouteService extends IService<SysRouteEntity> {


    SysRouteEntity saveOrUpdateRoutes(SysRouteEntity sysRouteEntity);

    SysRouteEntity getRouteInfoByPath(String path);

    JSONArray getRoutes();

    void analysisRouteInfo(List<SysRouteEntity> list);

    SysRouteEntity updateRouteInfo(SysRouteEntity sysRouteEntity);

    SysRouteEntity removeByPath(String path);

    void batchAddRoutes(List<SysRouteEntity> sysRouteEntities);

    /**
     * 新增路由和权限菜单
     *
     * @return
     */
    void addRouteAndPermission(SysRouteAndPermissionInsertDTO insertDTO);

    /**
     * 修改路由和权限菜单
     *
     * @return
     */
    void updateRouteAndPermission(SysRouteAndPermissionUpdateDTO updateDTO);

    /**
     * 删除路由和权限菜单
     *
     * @return
     */
    void deleteRouteAndPermission(String path);

    /**
     * 通过path查询路由和权限信息
     *
     * @param path 路径
     * @return
     */
    SysRouteAndPermissionVO getRouteAndPermissionDetail(String path);
}
