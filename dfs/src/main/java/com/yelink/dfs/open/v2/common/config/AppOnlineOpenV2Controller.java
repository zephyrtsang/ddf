package com.yelink.dfs.open.v2.common.config;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.common.config.dto.AppOnlineInsertDTO;
import com.yelink.dfs.service.app.AppOnlineService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @Description: 查询字段接口V2
 * @Author: zhuangwq
 * @Date: 2022/9/16
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/app/online/config")
@Tag(name = "配置中心/V2/在线小程序接口")
public class AppOnlineOpenV2Controller extends BaseController {

    private AppOnlineService appOnlineService;

    /**
     * dfs权限绑定精制在线小程序
     *
     * @return
     */
    @Operation(summary = "dfs权限绑定精制在线小程序", description = "配置后，dfs权限能够和精制在线小程序进行绑定\n" +
            "返回状态码说明：\n" +
            "DFS.PERMISSION.0001：存在权限id相同的数据\n")
    @PostMapping("/batch/bind")
    public Result<Void> bind(@RequestBody List<AppOnlineInsertDTO> insertDTOs) {
        appOnlineService.bind(insertDTOs);
        return Result.success();
    }
}
