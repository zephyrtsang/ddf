package com.yelink.dfs.open.v1.statement;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.statement.dto.AddDefaultReportSourceDTO;
import com.yelink.dfs.service.statement.ManageReportService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @Description: 指标体系对外接口
 * @Author: zengzhengfu
 * @Date: 2024/6/12
 */
@Slf4j
@RestController
@RequestMapping("/v1/open/manage/report")
@Tag(name = "指标中心/V1/报表管理")
public class ManageReportOpenController extends BaseController {
    @Resource
    private ManageReportService manageReportService;

    /**
     * 批量新增默认报表
     */
    @PostMapping("/batch_add/default/report")
    @Operation(summary = "批量新增默认报表", description = "批量新增默认报表")
    public Result batchAddDefaultReport(@RequestBody List<AddDefaultReportSourceDTO> defaultReportSources) {
        manageReportService.batchAddDefaultReport(defaultReportSources);
        return Result.success(true);
    }

}



