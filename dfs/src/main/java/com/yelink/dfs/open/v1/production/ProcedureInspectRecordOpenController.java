package com.yelink.dfs.open.v1.production;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.product.ProcedureInspectRecordEntity;
import com.yelink.dfs.entity.product.dto.ProcedureInspectRecordSelectDTO;
import com.yelink.dfs.service.product.ProcedureInspectRecordService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description: 工序人力管理
 * @Author: shenzm
 * @Date: 2022/9/21
 */
@Tag(name = "工作中心/V1/工序检验项记录接口")
@Slf4j
@RestController
@RequestMapping("/v1/open/procedure/inspect_record")
public class ProcedureInspectRecordOpenController extends BaseController {
    @Resource
    private ProcedureInspectRecordService inspectRecordService;

    /**
     * 查询工序检验项记录列表
     *
     * @return
     */
    @Operation(summary = "查询工序检验项记录列表", description = "查询工序检验项记录列表")
    @PostMapping("/list")
    public Result<PageResult<ProcedureInspectRecordEntity>> getList(@RequestBody ProcedureInspectRecordSelectDTO selectDTO) {
        Page<ProcedureInspectRecordEntity> entities = inspectRecordService.getList(selectDTO);
        return Result.success(entities);
    }
}
