package com.yelink.dfs.service.impl.sys;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.sys.SysRouteEntity;
import com.yelink.dfs.entity.sys.dto.SysRouteMetaDTO;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.mapper.sys.SysRouteMapper;
import com.yelink.dfs.open.v1.sys.dto.SysRouteAndPermissionInsertDTO;
import com.yelink.dfs.open.v1.sys.dto.SysRouteAndPermissionUpdateDTO;
import com.yelink.dfs.open.v1.sys.dto.SysRouteAndPermissionVO;
import com.yelink.dfs.service.sys.SysRouteService;
import com.yelink.dfs.service.user.SysPermissionService;
import com.yelink.dfs.utils.NacosUtil;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 前端路由
 *
 * @author zhuang
 * @Date 2021/4/25
 */
@Service
@AllArgsConstructor
@Slf4j
public class SysRouteServiceImpl extends ServiceImpl<SysRouteMapper, SysRouteEntity> implements SysRouteService {

    private SysPermissionService sysPermissionService;

    @Override
    public SysRouteEntity saveOrUpdateRoutes(SysRouteEntity sysRouteEntity) {
        LambdaQueryWrapper<SysRouteEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRouteEntity::getPath, sysRouteEntity.getPath());
        long count = this.count(queryWrapper);
        if (count > 0) {
            throw new ResponseException("路径重复：" + sysRouteEntity.getPath());
        }
        this.saveOrUpdate(sysRouteEntity);
        return this.getById(sysRouteEntity.getId());
    }

    @Override
    public SysRouteEntity getRouteInfoByPath(String path) {
        LambdaQueryWrapper<SysRouteEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRouteEntity::getPath, path);
        return this.getOne(queryWrapper);
    }

    @Override
    public JSONArray getRoutes() {
        List<String> serviceNames = NacosUtil.getServiceNames();
        // 获取一级菜单
        LambdaQueryWrapper<SysRouteEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRouteEntity::getType, 0)
                .in(!CollectionUtils.isEmpty(serviceNames), SysRouteEntity::getServiceName, serviceNames);
        // 排序
        queryWrapper.orderByAsc(SysRouteEntity::getSort).orderByAsc(SysRouteEntity::getSecSort);
        List<SysRouteEntity> list = this.list(queryWrapper);
        // 递归setChildren
        setChildren(list, serviceNames);
        JSONArray array = JSONArray.parseArray(JSON.toJSONString(list));
        return array;

    }

    @Override
    public void analysisRouteInfo(List<SysRouteEntity> list) {
        ArrayList<SysRouteEntity> addList = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            SysRouteEntity sysRouteEntity = list.get(i);
            sysRouteEntity.setSort(i);
            sysRouteEntity.setType(0);
        }
        addChildrenList(list, addList);
        this.saveBatch(addList);
    }

    @Override
    public SysRouteEntity updateRouteInfo(SysRouteEntity sysRouteEntity) {
        this.updateById(sysRouteEntity);
        return this.getById(sysRouteEntity.getId());
    }

    @Override
    public SysRouteEntity removeByPath(String path) {
        SysRouteEntity sysRouteEntity = this.getRouteInfoByPath(path);
        if (sysRouteEntity == null) {
            throw new ResponseException("路径不存在：" + path);
        }
        this.removeById(sysRouteEntity);
        return sysRouteEntity;
    }

    private static void addChildrenList(List<SysRouteEntity> list, ArrayList<SysRouteEntity> addList) {
        for (SysRouteEntity sysRouteEntity : list) {
            List<SysRouteEntity> childrenList = sysRouteEntity.getChildren();
            if (!CollectionUtils.isEmpty(childrenList)) {
                for (int j = 0; j < childrenList.size(); j++) {
                    SysRouteEntity childEntity = childrenList.get(j);
                    childEntity.setParentPath(sysRouteEntity.getPath());
                    childEntity.setSort(j);
                }
                addChildrenList(childrenList, addList);
            }
            SysRouteMetaDTO meta = sysRouteEntity.getMeta();
            sysRouteEntity.setTitle(meta.getTitle());
            sysRouteEntity.setAffix(meta.getAffix());
            sysRouteEntity.setIsMenu(meta.getIsMenu());
            sysRouteEntity.setIcon(meta.getIcon());
            sysRouteEntity.setKeepAlive(meta.getKeepAlive());
            sysRouteEntity.setModuleName(meta.getModuleName());
            addList.add(sysRouteEntity);
        }
    }

    /**
     * 递归setChildren
     *
     * @param list
     */
    private void setChildren(List<SysRouteEntity> list, List<String> serviceNames) {
        for (SysRouteEntity sysRouteEntity : list) {

            String path = sysRouteEntity.getPath();
            LambdaQueryWrapper<SysRouteEntity> childrenQW = new LambdaQueryWrapper<>();
            childrenQW.eq(SysRouteEntity::getParentPath, path)
                    .in(!CollectionUtils.isEmpty(serviceNames), SysRouteEntity::getServiceName, serviceNames);
            // 排序
            childrenQW.orderByAsc(SysRouteEntity::getSort).orderByAsc(SysRouteEntity::getSecSort);
            List<SysRouteEntity> childrenList = this.list(childrenQW);
            if (!CollectionUtils.isEmpty(childrenList)) {
                setChildren(childrenList, serviceNames);
            }
            SysRouteMetaDTO build = SysRouteMetaDTO.builder()
                    .icon(sysRouteEntity.getIcon())
                    .title(sysRouteEntity.getTitle())
                    .moduleName(sysRouteEntity.getModuleName())
                    .isMenu(sysRouteEntity.getIsMenu())
                    .affix(sysRouteEntity.getAffix())
                    .keepAlive(sysRouteEntity.getKeepAlive())
                    .build();
            sysRouteEntity.setMeta(build);
            sysRouteEntity.setChildren(childrenList);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchAddRoutes(List<SysRouteEntity> sysRouteEntities) {
        if (CollectionUtils.isEmpty(sysRouteEntities)) {
            throw new ResponseException("路由列表不能为空");
        }
        for (SysRouteEntity sysRouteEntity : sysRouteEntities) {
            sysRouteEntity.setId(null);
            SysRouteEntity sysRouteEntityTemp = this.lambdaQuery().eq(SysRouteEntity::getPath, sysRouteEntity.getPath()).last("limit 1").one();
            if (sysRouteEntityTemp != null) {
                sysRouteEntity.setId(sysRouteEntityTemp.getId());
            }
        }
        this.saveOrUpdateBatch(sysRouteEntities);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRouteAndPermission(SysRouteAndPermissionInsertDTO insertDTO) {
        // 新增路由
        saveOrUpdateRoutes(JacksonUtil.convertObject(insertDTO.getRouteInsertDTO(), SysRouteEntity.class));
        // 新增权限并赋权
        sysPermissionService.addPermission(JacksonUtil.convertObject(insertDTO.getPermissionInsertDTO(), SysPermissionEntity.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRouteAndPermission(SysRouteAndPermissionUpdateDTO updateDTO) {
        // 更新路由
        updateRouteInfo(JacksonUtil.convertObject(updateDTO.getRouteUpdateDTO(), SysRouteEntity.class));
        // 更新权限
        sysPermissionService.update(JacksonUtil.convertObject(updateDTO.getPermissionUpdateDTO(), SysPermissionEntity.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRouteAndPermission(String path) {
        // 删除路由
        removeByPath(path);
        // 删除权限
        SysPermissionEntity permissionEntity = sysPermissionService.lambdaQuery().eq(SysPermissionEntity::getPath, path).one();
        sysPermissionService.removeById(permissionEntity.getId());
    }

    @Override
    public SysRouteAndPermissionVO getRouteAndPermissionDetail(String path) {
        // 查询路由
        SysRouteEntity sysRouteEntity = this.getRouteInfoByPath(path);
        if (sysRouteEntity == null) {
            throw new ResponseException("路径不存在：" + path);
        }
        // 查询权限
        SysPermissionEntity permissionEntity = sysPermissionService.lambdaQuery().eq(SysPermissionEntity::getPath, path).one();
        sysRouteEntity.setIsSysData(permissionEntity.getIsSysData());

        return SysRouteAndPermissionVO.builder()
                .routeEntity(sysRouteEntity)
                .permissionEntity(sysPermissionService.getDetailById(permissionEntity.getId()))
                .build();
    }

}
