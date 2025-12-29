package com.yelink.dfs.open.v1.user;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.dto.UserSelectDTO;
import com.yelink.dfs.open.v1.user.dto.SysUserDetailDTO;
import com.yelink.dfs.open.v1.user.dto.SysUserInsertDTO;
import com.yelink.dfs.open.v1.user.dto.SysUserUpdateDTO;
import com.yelink.dfs.open.v1.user.dto.SysUserUpdateInsertDTO;
import com.yelink.dfs.open.v1.user.dto.SysUserUpdateStateDTO;
import com.yelink.dfs.open.v1.user.dto.UserSelectOpenDTO;
import com.yelink.dfs.open.v1.user.vo.UserBindProductBasicUnitVO;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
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
 * @Description: 查询所有部门和部门负责人的列表（宝安信通院）
 * @Author: SQ
 * @Date: 2022/1/26 16:16
 * @Version:1.0
 */
@Tag(name = "工作中心/V1/人员信息接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/users")
public class UserOpenController extends BaseController {

    private SysUserService sysUserService;

    /**
     * 分页查询用户列表
     *
     * @return
     */
    @Operation(summary = "分页查询用户列表", description = "分页查询用户列表")
    @PostMapping("/list")
    public Result<PageResult<SysUserEntity>> getList(@RequestBody UserSelectOpenDTO dto) {
        Page<SysUserEntity> list = sysUserService.getList(dto);
        return Result.success(list);
    }

    /**
     * 通过id查询用户信息
     *
     * @param id
     * @return
     */
    @Parameter(name = "id", description = "用户id", required = true)
    @Operation(summary = "通过id查询用户信息", description = "通过id查询用户信息")
    @GetMapping("/select/{id}")
    public Result<SysUserEntity> selectById(@PathVariable Integer id) {
        SysUserEntity sysUserEntity = sysUserService.selectById(id);
        return Result.success(sysUserEntity);
    }

    /**
     * 按条件查询用户信息
     *
     * @param dto
     * @return
     */
    @Operation(summary = "按条件查询用户信息", description = "按条件查询用户信息")
    @PostMapping("/select/conditions")
    public Result<SysUserEntity> selectBy(@RequestBody SysUserDetailDTO dto) {
        SysUserEntity userEntity = sysUserService.detailByConditions(dto);
        return Result.success(userEntity);
    }

    /**
     * 新增用户
     *
     * @param sysUserInsertDTO 用户DTO
     * @return
     */
    @Operation(summary = "新增用户", description = "新增用户")
    @PostMapping("/add")
    public Result addUser(@RequestBody @Validated SysUserInsertDTO sysUserInsertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        SysUserEntity userEntity = new SysUserEntity();
        BeanUtils.copyProperties(sysUserInsertDTO, userEntity);
        if (sysUserInsertDTO.getCompId() == null) {
            SysUserEntity adminEntity = sysUserService.selectByUsername(Constant.ADMIN);
            sysUserInsertDTO.setCompId(adminEntity.getCompId());
        }
        String token = ExtApiUtil.getTokenBasedOnContext();
        sysUserService.add(userEntity, sysUserInsertDTO.getRoleId(), sysUserInsertDTO.getHandelName(), token);
        return Result.success(userEntity);
    }

    /**
     * 编辑用户信息
     *
     * @param sysUserUpdateDTO 用户Entity
     * @return
     */
    @Operation(summary = "编辑用户信息", description = "编辑用户信息")
    @PutMapping("/edit")
    public Result editUser(@RequestBody @Validated SysUserUpdateDTO sysUserUpdateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        String token = ExtApiUtil.getTokenBasedOnContext();
        sysUserService.update(JacksonUtil.convertObject(sysUserUpdateDTO, SysUserEntity.class), token);
        return Result.success();
    }

    /**
     * 新增-更新用户
     *
     * @param dto 用户Entity
     * @return
     */
    @PostMapping("/upsert")
    @Operation(summary = "新增-更新用户", description = "唯一标识:username，不存在新增，存在则更新")
    public Result upsert(@RequestBody @Validated SysUserUpdateInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        SysUserEntity entity = JacksonUtil.convertObject(dto, SysUserEntity.class);
        sysUserService.upsert(entity, StringUtils.isBlank(dto.getHandelName()) ? getUsername() : dto.getHandelName());
        return Result.success();
    }

    /**
     * 更改用户账号状态
     *
     * @param dto
     * @return
     */
    @Operation(summary = "更改用户账号状态", description = "更改用户账号状态")
    @PutMapping("/state/edit")
    public ResponseData disableUser(@RequestBody @Validated SysUserUpdateStateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        return success(sysUserService.updateDisableById(dto.getState(), dto.getUserId(), getUsername()));
    }


    /**
     * 根据token查询用户信息，需在请求头Authorization里设置token
     */
    @Operation(summary = "根据token查询用户信息，需在请求头Authorization里设置token", description = "根据token查询用户信息，需在请求头Authorization里设置token")
    @GetMapping("/info/by/token")
    public Result<SysUserEntity> userInfo(HttpServletRequest request) {
        final String authorizationHeader = request.getHeader("Authorization");
        if (StringUtils.isBlank(authorizationHeader)) {
            return Result.fail();
        }
        JWT bearer = JWTUtil.parseToken(authorizationHeader.replace("Bearer ", ""));
        String username = (String) bearer.getPayload().getClaim("preferred_username");
        SysUserEntity sysUserEntity = sysUserService.selectByUsername(username);
        return Result.success(sysUserEntity);
    }


    /**
     * 获取用户角色关联的的生产基本单元列表
     *
     * @param username 用户名
     * @return
     */
    @Operation(summary = "获取用户角色关联的的生产基本单元列表", description = "获取用户角色关联的的生产基本单元列表")
    @GetMapping("/role/bind/product_basic_unit/list")
    public Result<List<UserBindProductBasicUnitVO>> getRoleBindProductBasicUnitList(@RequestParam(value = "username") String username) {
        username = StringUtils.isNotBlank(username) ? username : getUsername();
        return Result.success(sysUserService.getRoleBindProductBasicUnitList(username));
    }

}
