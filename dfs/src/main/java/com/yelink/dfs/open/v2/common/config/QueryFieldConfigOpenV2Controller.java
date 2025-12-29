package com.yelink.dfs.open.v2.common.config;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.common.config.QueryFieldConfigService;
import com.yelink.dfscommon.entity.dfs.QueryFieldConfigEntity;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/v2/open/query/field/config")
@Tag(name = "配置中心/V2/查询字段接口")
public class QueryFieldConfigOpenV2Controller extends BaseController {

    private QueryFieldConfigService queryFieldConfigService;

    /**
     * 查询所有字段列表
     *
     * @return
     */
    @Operation(summary = "查询所有字段列表", description = "查询所有字段列表")
    @GetMapping("/list/all")
    public Result<List<QueryFieldConfigEntity>> getList() {
        List<QueryFieldConfigEntity> list = queryFieldConfigService.getList();
        return Result.success(list);
    }
}
