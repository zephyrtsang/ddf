package com.yelink.dfs.open.v2.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.keycloak.AccessTokenResponse;
import com.yelink.dfs.entity.terminal.dto.TokenDTO;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.open.v2.permission.dto.UserWebSelectDTO;
import com.yelink.dfs.open.v2.permission.vo.SysPermissionVO;
import com.yelink.dfs.open.v2.user.dto.UserQueryDTO;
import com.yelink.dfs.open.v2.user.vo.UserVO;
import com.yelink.dfs.service.keycloak.IAuthService;
import com.yelink.dfs.service.user.SysPermissionService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * 人员信息接口V2
 *
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/users")
@Tag(name = "工作中心/V2/人员信息接口")
public class UserOpenV2Controller extends BaseController {

    private SysUserService sysUserService;
    private final IAuthService iAuthService;
    private SysPermissionService sysPermissionService;

    /**
     * 查询用户列表
     */
    @Operation(summary = "查询用户列表")
    @PostMapping("/list")
    public Result<PageResult<UserVO>> list(@RequestBody UserQueryDTO dto) {
        Page<SysUserEntity> page = sysUserService.getList2(dto);
        return Result.success(page, UserVO.class);
    }

    /**
     * 查询当前登录用户的信息
     */
    @Operation(summary = "查询当前登录用户的信息", description = "返回状态码说明：\n" +
            "DFS.USER.0001: 用户已被禁用或删除")
    @PostMapping("/current/log/info")
    public Result<UserVO> getCurrentLogInfo() {
        SysUserEntity sysUserEntity = sysUserService.selectRoleByUsername(getUsername());
        if (sysUserEntity == null) {
            throw new ResponseException(RespCodeEnum.DFS_NOT_EXIST_USER);
        }
        return Result.success(sysUserEntity, UserVO.class);
    }

    /**
     * 获取用户登录的token
     *
     * @return
     */
    @Operation(summary = "获取用户登录的token", description = """
            返回状态码说明：
            3004: 不支持该认证类型
            3003: 权限不足
            3010: 用户名或密码错误
            3008: 用户已被锁定，请联系管理员
            3204: 用户登录失败""")
    @PostMapping("/oauth/token")
    public ResponseData getToken(@RequestBody @Validated TokenDTO tokenDTO) {
        AccessTokenResponse token = iAuthService.getToken(tokenDTO.getGrant_type(), tokenDTO.getUsername(),
                tokenDTO.getPassword(), tokenDTO.getClient_id(), tokenDTO.getClient_secret(), tokenDTO.getRefresh_token());
        return ResponseData.success(token);
    }

    /**
     * 查询用户Web端的权限列表
     */
    @Operation(summary = "查询用户Web端的权限列表")
    @PostMapping("/permission/list")
    public Result<List<SysPermissionVO>> getPermissionListByUsername(@RequestBody UserWebSelectDTO selectDTO) {
        String username = StringUtils.isBlank(selectDTO.getUsername()) ? userAuthenService.getUsername() : selectDTO.getUsername();
        List<SysPermissionEntity> list = sysPermissionService.getPermissionListByUsername(username);
        return Result.success(list, SysPermissionVO.class);
    }

}
