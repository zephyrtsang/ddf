package com.yelink.dfs.open.v1.sys;

import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.entity.sys.SysRouteEntity;
import com.yelink.dfs.open.v1.sys.dto.SysRouteAndPermissionInsertDTO;
import com.yelink.dfs.open.v1.sys.dto.SysRouteAndPermissionUpdateDTO;
import com.yelink.dfs.open.v1.sys.dto.SysRouteAndPermissionVO;
import com.yelink.dfs.open.v1.sys.dto.SysRouteInsertDTO;
import com.yelink.dfs.open.v1.sys.dto.SysRouteSelectDTO;
import com.yelink.dfs.open.v1.sys.dto.SysRouteUpdateDTO;
import com.yelink.dfs.service.sys.SysRouteService;
import com.yelink.dfs.service.sys.SysService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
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

/**
 * 系统设置- 对外开放接口
 *
 * @author liangyurong
 * @date 2022-09-20
 */
@Slf4j
@RestController
@RequestMapping("/v1/open/sys")
@Tag(name = "配置中心/V1/系统设置接口")
public class SysOpenController extends BaseController {

    @Resource
    private SysRouteService sysRouteService;
    @Resource
    private SysService sysService;


    @PostMapping("/route/info/insert")
    @Operation(summary = "新增菜单路由信息", description = "新增菜单路由信息")
    public Result<SysRouteEntity> saveOrUpdateRoutes(@RequestBody @Valid SysRouteInsertDTO sysRouteInsertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        return Result.success(sysRouteService.saveOrUpdateRoutes(JacksonUtil.convertObject(sysRouteInsertDTO, SysRouteEntity.class)));
    }


    @PutMapping("/route/info/update")
    @Operation(summary = "更新菜单路由信息", description = "更新菜单路由信息")
    public Result<SysRouteEntity> updateRouteInfo(@RequestBody @Valid SysRouteUpdateDTO sysRouteUpdateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        return Result.success(sysRouteService.updateRouteInfo(JacksonUtil.convertObject(sysRouteUpdateDTO, SysRouteEntity.class)));
    }


    @DeleteMapping("/route/info/delete/{id}")
    @Parameter(name = "id", description = "id", required = true)
    @Operation(summary = "通过id删除菜单路由信息", description = "通过id删除菜单路由信息")
    public Result deleteRouteInfoById(@PathVariable Integer id) {
        return Result.success(sysRouteService.removeById(id));
    }

    @PostMapping("/route/info/delete")
    @Operation(summary = "通过path删除菜单路由信息", description = "通过path删除菜单路由信息")
    public Result<SysRouteEntity> deleteRouteInfoById(@RequestBody SysRouteSelectDTO selectDTO) {
        return Result.success(sysRouteService.removeByPath(selectDTO.getPath()));
    }

    @GetMapping("/get/all/route/info")
    @Operation(summary = "获取所有菜单路由信息", description = "获取所有菜单路由信息")
    public Result<JSONArray> getRouteInfo() {
        return Result.success(sysRouteService.getRoutes());
    }


    @PostMapping("/get/route/info/by")
    @Operation(summary = "根据Path获取单个菜单路由信息", description = "根据Path获取单个菜单路由信息")
    public Result<SysRouteEntity> getRouteInfoByPath(@RequestBody SysRouteSelectDTO selectDTO) {
        return Result.success(sysRouteService.getRouteInfoByPath(selectDTO.getPath()));
    }

    /**
     * 获取dfs版本
     */
    @Operation(summary = "获取dfs版本", description = "获取dfs版本")
    @GetMapping("/dfs/version")
    public ResponseData dfsVersion() {
        return success((Object) sysService.dfsVersion());
    }

    /**
     * 通过path查询路由和权限信息
     *
     * @param path 路径
     * @return
     */
    @Operation(summary = "通过path查询路由和权限信息")
    @Parameter(name = "path", description = "路径", required = true)
    @GetMapping("/detail/route_permission")
    public Result<SysRouteAndPermissionVO> getRouteAndPermissionDetail(@RequestParam(value = "path") String path) {
        SysRouteAndPermissionVO vo = sysRouteService.getRouteAndPermissionDetail(path);
        return Result.success(vo);
    }


    /**
     * 新增路由和权限菜单
     *
     * @return
     */
    @Operation(summary = "新增路由和权限菜单")
    @PostMapping("/add/route_permission")
    // @OperLog(module = "权限管理", type = OperationType.ADD, desc = "新增了路由和权限")
    @OpLog(module = "权限管理",
            opType = OperationType.ADD,
            objectType = "权限",
            detail = "新增了路由和权限")
    public Result addRouteAndPermission(@RequestBody @Validated SysRouteAndPermissionInsertDTO insertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        sysRouteService.addRouteAndPermission(insertDTO);
        return Result.success();
    }

    /**
     * 修改路由和权限菜单
     *
     * @return
     */
    @Operation(summary = "修改路由和权限菜单")
    @PostMapping("/update/route_permission")
    // @OperLog(module = "权限管理", type = OperationType.UPDATE, desc = "修改了路由和权限")
    @OpLog(module = "权限管理",
            opType = OperationType.UPDATE,
            objectType = "权限",
            detail = "修改了路由和权限")
    public Result updateRouteAndPermission(@RequestBody @Validated SysRouteAndPermissionUpdateDTO updateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        sysRouteService.updateRouteAndPermission(updateDTO);
        return Result.success();
    }

    /**
     * 删除路由和权限菜单
     *
     * @return
     */
    @Parameter(name = "path", description = "路径")
    @Operation(summary = "删除路由和权限菜单")
    // @OperLog(module = "权限管理", type = OperationType.DELETE, desc = "删除了路由和权限")
    @OpLog(module = "权限管理",
            opType = OperationType.UPDATE,
            objectType = "权限",
            detail = "删除了路由和权限")
    @DeleteMapping("/delete/route_permission")
    public Result deleteRouteAndPermission(@RequestParam String path) {
        sysRouteService.deleteRouteAndPermission(path);
        return Result.success();
    }

    /**
     * ping接口
     */
    @GetMapping("/ping")
    public ResponseData ping() {
        return ResponseData.success("dfs ping success");
    }

}
