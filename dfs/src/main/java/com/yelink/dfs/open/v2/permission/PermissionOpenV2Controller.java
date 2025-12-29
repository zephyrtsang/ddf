package com.yelink.dfs.open.v2.permission;


import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.open.v2.permission.dto.UserPadSelectDTO;
import com.yelink.dfs.open.v2.permission.vo.SysPermissionVO;
import com.yelink.dfs.service.terminal.SysPadService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;


/**
 * @Description: 权限相关对外接口
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Tag(name = "工作中心/V2/权限相关接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/permissions")
public class PermissionOpenV2Controller extends BaseController {

    private SysPadService sysPadService;

    /**
     * 查询移动端小程序按钮权限
     */
    @Operation(summary = "查询移动端小程序按钮权限")
    @PostMapping("/pad/button/permissions")
    public Result<List<SysPermissionVO>> getPermissionByMac(@RequestBody UserPadSelectDTO dto) {
        String username = dto.getUsername();
        if (StringUtils.isBlank(username)) {
            username = getUsername();
        }
        List<SysPermissionEntity> padPermissionList = sysPadService.getPermissionByUser(username);
        String id = dto.getId();
        if (StringUtils.isNotBlank(id)) {
            padPermissionList = padPermissionList.stream()
                    .filter(o -> id.equals(o.getId()) || id.equals(o.getParentId()))
                    .collect(Collectors.toList());
        }
        return Result.success(padPermissionList, SysPermissionVO.class);
    }

}
