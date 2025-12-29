package com.yelink.dfs.open.v1.permission;


import com.yelink.dfs.common.UserAuthenService;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.open.v1.permission.dto.RolePermissionBindDTO;
import com.yelink.dfs.open.v1.permission.dto.SysAppPermissionInsertDTO;
import com.yelink.dfs.open.v1.permission.dto.SysPermissionInsertDTO;
import com.yelink.dfs.open.v1.permission.dto.SysPermissionUpdateDTO;
import com.yelink.dfs.service.user.SysPermissionService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @Description: 权限相关对外接口
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Tag(name = "工作中心/V1/权限相关接口")
@Slf4j
@RestController
@RequestMapping("/v1/open/permissions")
public class PermissionOpenController {
    @Resource
    private SysPermissionService sysPermissionService;
    @Resource
    private UserAuthenService userAuthenService;
    /**
     * 通过id查询权限信息
     *
     * @param id
     * @return
     */
    @Operation(summary = "通过id查询权限信息")
    @Parameter(name = "id", description = "权限id", required = true)
    @GetMapping("/by/id/{id}")
    public Result getInfoById(@PathVariable(value = "id") String id) {
        SysPermissionEntity sysPermissionEntity = sysPermissionService.getDetailById(id);
        return Result.success(sysPermissionEntity);
    }

    /**
     * 通过id查询app权限信息
     *
     * @param id
     * @return
     */
    @Operation(summary = "通过id查询权限信息")
    @Parameter(name = "id", description = "权限id", required = true)
    @GetMapping("/app/by/id/{id}")
    public Result getAppInfoById(@PathVariable(value = "id") String id) {
        SysPermissionEntity sysPermissionEntity = sysPermissionService.getAppDetailById(id);
        return Result.success(sysPermissionEntity);
    }

    /**
     * 新增权限菜单
     *
     * @return
     */
    @Operation(summary = "新增权限菜单")
    @PostMapping("/add")
    // @OperLog(module = "权限管理", type = OperationType.ADD, desc = "新增了 #{name}新增权限菜单")
    @OpLog(module = "权限管理",
            opType = OperationType.ADD,
            objectType = "权限",
            detail = "新增了 #{name}新增权限菜单")
    public Result<SysPermissionEntity> addPermission(@RequestBody @Validated SysPermissionInsertDTO sysPermissionInsertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        SysPermissionEntity sysPermissionEntity = sysPermissionService.addPermission(JacksonUtil.convertObject(sysPermissionInsertDTO, SysPermissionEntity.class));
        return Result.success(sysPermissionEntity);
    }

    /**
     * 修改权限菜单
     *
     * @return
     */
    @Parameter(name = "id", description = "权限id")
    @Operation(summary = "修改权限菜单")
    // @OperLog(module = "权限管理", type = OperationType.ADD, desc = "修改了 #{name}权限菜单")
    @OpLog(module = "权限管理",
            opType = OperationType.UPDATE,
            objectType = "权限",
            detail = "新增了 #{name}新增权限菜单")
    @PutMapping("/update")
    public Result<SysPermissionEntity> updatePermission(@RequestBody @Validated SysPermissionUpdateDTO sysPermissionUpdateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        SysPermissionEntity entity = sysPermissionService.update(JacksonUtil.convertObject(sysPermissionUpdateDTO, SysPermissionEntity.class));
        return Result.success(entity);
    }

    /**
     * 删除权限菜单
     *
     * @return
     */
    @Parameter(name = "id", description = "权限id")
    @Operation(summary = "删除权限菜单")
    // @OperLog(module = "权限管理", type = OperationType.ADD, desc = "删除了 #{name}权限菜单")
    @OpLog(module = "权限管理",
            opType = OperationType.DELETE,
            objectType = "权限",
            detail = "删除了 #{name}权限菜单")
    @DeleteMapping("/delete")
    public Result deletePermission(@RequestParam String id) {
        sysPermissionService.removeById(id);
        return Result.success();
    }

    /**
     * 查询用户web端的权限列表
     */
    @Operation(summary = "查询用户web端的权限列表")
    @GetMapping("/list")
    public Result<List<SysPermissionEntity>> getPermissionListByUsername(@RequestParam(value = "username", required = false) String username) {
        username = StringUtils.isBlank(username) ? userAuthenService.getUsername() : username;
        List<SysPermissionEntity> list = sysPermissionService.getPermissionListByUsername(username);
        return Result.success(list);
    }

    /**
     * 查询web端所有的权限列表
     */
    @Operation(summary = "查询web端所有的权限列表")
    @GetMapping("/all/list")
    public Result<List<SysPermissionEntity>> getPermissionAllList() {
        List<SysPermissionEntity> list = sysPermissionService.getPermissionAllList();
        return Result.success(list);
    }

    /**
     * 查询用户小程序的权限列表
     */
    @Operation(summary = "查询用户小程序的权限列表")
    @GetMapping("/app/list")
    public Result<List<SysPermissionEntity>> getAppPermissionListByUsername(@RequestParam String username) {
        List<SysPermissionEntity> list = sysPermissionService.getAppPermissionListByUsername(username);
        return Result.success(list);
    }

    /**
     * 查询用户Pad端的权限列表
     */
    @Operation(summary = "查询用户Pad端的权限列表")
    @GetMapping("/pad/list")
    public Result<List<SysPermissionEntity>> getPadPermissionListByUsername(@RequestParam String username) {
        List<SysPermissionEntity> list = sysPermissionService.getPadPermissionListByUsername(username);
        return Result.success(list);
    }

    /**
     * 新增小程序权限
     *
     * @return
     */
    @Operation(summary = "新增小程序权限")
    @PostMapping("/add/for/app")
    // @OperLog(module = "权限管理", type = OperationType.ADD, desc = "新增了名称为 #{name}的小程序权限")
    @OpLog(module = "权限管理",
            opType = OperationType.ADD,
            objectType = "权限",
            detail = "新增了名称为 #{name}的小程序权限")
    public Result<SysPermissionEntity> addAppPermission(@RequestBody @Validated SysAppPermissionInsertDTO appPermissionInsertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        SysPermissionEntity sysPermissionEntity = sysPermissionService.addAppPermission(JacksonUtil.convertObject(appPermissionInsertDTO, SysPermissionEntity.class));
        return Result.success(sysPermissionEntity);
    }

    @Parameter(name = "id", description = "权限id")
    @Operation(summary = "复制小程序权限")
    // @OperLog(module = "复制小程序权限", type = OperationType.ADD)
    @OpLog(module = "权限管理",
            opType = OperationType.ADD,
            objectType = "权限",
            detail = "复制小程序权限")
    @GetMapping("/app/copy")
    public Result<SysPermissionEntity> copyAppPermission(@RequestParam String id) throws InterruptedException {
        return Result.success(sysPermissionService.copyAppPermission(id));
    }

    @Operation(summary = "绑定角色权限")
    @PostMapping("/bindRolePermission")
    public Result<?> bindRolePermission(@RequestBody @Validated RolePermissionBindDTO dto) {
        sysPermissionService.bindRolePermission(dto);
        return Result.success();
    }

}
