package com.yelink.dfs.open.v1.column.configuration;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.common.ColumnConfigurationEntity;
import com.yelink.dfs.open.v1.column.configuration.dto.ColumnConfigurationSelectDTO;
import com.yelink.dfs.service.common.ColumnConfigurationService;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author
 * @Date 2022/5/12 11:16
 */
@Tag(name = "配置中心/V1/我的方案")
@RestController
@Slf4j
@AllArgsConstructor
@RequestMapping("/v1/open/column/configuration/")
public class ColumnConfigurationOpenController extends BaseController {

    private ColumnConfigurationService columnConfigurationService;

    /**
     * 通过用户名和类型查找对应的方案列表
     *
     * @return
     */
    @PostMapping("get/by/username")
    @Operation(summary = "查询用户方案列表，默认查当前登录用户")
    public ResponseData getConfigurationByUser(@RequestBody ColumnConfigurationSelectDTO dto) {
        String username = StringUtils.isBlank(dto.getUsername()) ? getUsername() : dto.getUsername();
        ColumnConfigurationEntity configurationByUser = columnConfigurationService.getConfigurationByUser(username, dto.getModularType());
        return ResponseData.success(configurationByUser);
    }


}
