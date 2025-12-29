package com.yelink.dfs.inner;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.sys.SysRouteService;
import com.yelink.dfs.service.user.SysPermissionService;
import com.yelink.dfscommon.api.dfs.SysPermissionInterface;
import com.yelink.dfscommon.entity.dfs.SysPermissionEntity;
import com.yelink.dfscommon.entity.dfs.SysRouteEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author xiong
 * @Date 2022/1/7 12:01
 */
@AllArgsConstructor
@RestController
public class InnerSysPermissionController extends BaseController implements SysPermissionInterface {

    private SysPermissionService sysPermissionService;
    private SysRouteService sysRouteService;

    @Override
    public ResponseData batchAddPermissions(List<SysPermissionEntity> sysPermissionEntities) {
        List<com.yelink.dfs.entity.user.SysPermissionEntity> list = JacksonUtil.convertArray(sysPermissionEntities, com.yelink.dfs.entity.user.SysPermissionEntity.class);
        sysPermissionService.batchAddPermissions(list);
        return ResponseData.success();
    }

    @Override
    public ResponseData batchAddRoutes(List<SysRouteEntity> sysRouteEntities) {
        List<com.yelink.dfs.entity.sys.SysRouteEntity> list = JacksonUtil.convertArray(sysRouteEntities, com.yelink.dfs.entity.sys.SysRouteEntity.class);
        sysRouteService.batchAddRoutes(list);
        return ResponseData.success();
    }
}
