package com.yelink.dfs.open.v1.role;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.statement.dto.RolePermissionSelectDTO;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.open.v1.role.dto.RoleDetailDTO;
import com.yelink.dfs.open.v1.role.dto.RoleSelectDTO;
import com.yelink.dfs.open.v1.role.dto.SysRoleInsertDTO;
import com.yelink.dfs.open.v1.role.dto.SysRoleUpdateDTO;
import com.yelink.dfs.service.user.SysRoleService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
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

import java.util.Objects;

/**
 * @Description: 查询本系统的角色名称列表（宝安通信院）
 * @Author: SQ
 * @Date: 2022/1/26 16:24
 * @Version:1.0
 */
@Slf4j
@RestController
@AllArgsConstructor
@Tag(name = "工作中心/V1/角色接口")
@RequestMapping("/v1/open/roles")
public class SysRoleOpenController extends BaseController {

    private SysRoleService sysRoleService;

    /**
     * 分页查询角色列表
     *
     * @param name
     * @param code
     * @param current
     * @param size
     * @return
     */
    @Parameters({
            @Parameter(name = "name", description = "角色名称"),
            @Parameter(name = "code", description = "角色code"),
            @Parameter(name = "current", description = "当前页"),
            @Parameter(name = "size", description = "每页显示条数")
    })
    @Operation(summary = "分页查询角色列表", description = "分页查询角色列表")
    @GetMapping("/list")
    public Result<PageResult<SysRoleEntity>> list(@RequestParam(value = "name", required = false) String name,
                                                  @RequestParam(value = "code", required = false) String code,
                                                  @RequestParam(value = "current", required = false) Integer current,
                                                  @RequestParam(value = "size", required = false) Integer size) {
        current = current == null ? 1 : current;
        size = size == null ? Integer.MAX_VALUE : size;
        Page<SysRoleEntity> list = sysRoleService.list(new Page(current, size), name, code);
        return Result.success(list);
    }

    /**
     * 通过id查询角色信息
     *
     * @param id 角色id
     * @return
     */
    @Operation(summary = "通过id查询角色信息")
    @Parameter(required = true, name = "id", description = "角色id")
    @GetMapping("/detail/{id}")
    public Result<SysRoleEntity> selectById(@PathVariable(value = "id") Integer id) {
        if (sysRoleService.roleIdIsExist(id)) {
            return Result.success();
        }
        SysRoleEntity entity = sysRoleService.selectById(id);
        return Result.success(entity);
    }

    /**
     * 通过名称查询角色信息
     *
     * @return
     */
    @Operation(summary = "通过名称查询角色信息")
    @PostMapping("/detail")
    public Result<SysRoleEntity> selectById(@RequestBody RoleDetailDTO detailDTO) {
        SysRoleEntity sysRoleEntity = sysRoleService.lambdaQuery().eq(SysRoleEntity::getName, detailDTO.getName()).one();
        if (Objects.isNull(sysRoleEntity)) {
            return Result.success();
        }
        SysRoleEntity entity = sysRoleService.selectById(sysRoleEntity.getId());
        return Result.success(entity);

    }

    /**
     * 新增角色
     *
     * @param dto
     * @return
     */
    @Operation(summary = "新增角色", description = "返回状态码说明: \n" +
            "3105: 角色名称重复")
    @PostMapping("/insert")
    public ResponseData add(@RequestBody @Validated SysRoleInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        sysRoleService.insertEntity(JacksonUtil.convertObject(dto, SysRoleEntity.class), dto.getOperatingUser());
        return success();
    }

    /**
     * 修改角色信息
     *
     * @param dto
     * @return
     */
    @PutMapping("/update")
    @Operation(summary = "编辑角色信息", description = "返回状态码说明: \n" +
            "3011: 角色ID不存在")
    public ResponseData update(@Valid @RequestBody @Validated SysRoleUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        if (sysRoleService.roleIdIsExist(dto.getId())) {
            throw new ResponseException(RespCodeEnum.ROLE_NOEXIST);
        } else {
            sysRoleService.updateById(JacksonUtil.convertObject(dto, SysRoleEntity.class), dto.getOperatingUser());
            return success();
        }
    }

    /**
     * 通过Id删除角色
     *
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "通过Id删除角色", description = "返回状态码说明: \n" +
            "3011: 角色ID不存在")
    @Parameter(name = "padId", description = "id", required = true)
    public ResponseData deleteById(@PathVariable Integer id) {
        if (sysRoleService.roleIdIsExist(id)) {
            throw new ResponseException(RespCodeEnum.ROLE_NOEXIST);
        } else {
            SysRoleEntity sysRoleEntity = sysRoleService.deleteByRoleId(id, getUsername());
            return success(sysRoleEntity);
        }
    }

    @PostMapping("/page")
    public Result<PageResult<SysRoleEntity>> page(@RequestBody RoleSelectDTO dto) {
        return Result.success(sysRoleService.getPage(dto));
    }

    /**
     * 分页查询角色列表
     */
    @Operation(summary = "分页查询角色列表", description = "分页查询角色列表")
    @PostMapping("/get/list")
    public Result<PageResult<SysRoleEntity>> getList(@RequestBody RolePermissionSelectDTO dto) {
        dto.setCurrent(dto.getCurrent() == null ? 1 : dto.getCurrent());
        dto.setSize(dto.getSize() == null ? Integer.MAX_VALUE : dto.getSize());
        Page<SysRoleEntity> list = sysRoleService.list(new Page(dto.getCurrent(), dto.getSize()), dto.getName(), dto.getCode());
        return Result.success(list);
    }
}
