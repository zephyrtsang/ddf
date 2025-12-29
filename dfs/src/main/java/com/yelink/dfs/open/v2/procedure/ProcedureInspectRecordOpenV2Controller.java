package com.yelink.dfs.open.v2.procedure;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.filter.search.impl.ProcedureInspectRecordSearchHandler;
import com.yelink.dfs.open.v2.procedure.dto.ProcedureInspectRecordQueryDTO;
import com.yelink.dfs.open.v2.procedure.vo.ProcedureInspectRecordVO;
import com.yelink.dfs.service.product.ProcedureInspectRecordService;
import com.yelink.filter.domain.Result;
import com.yelink.filter.domain.WebPageResult;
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
@Tag(name = "工作中心/V2/工序检验记录接口")
@Slf4j
@RestController
@RequestMapping("/v1/open/procedure/inspect/record")
public class ProcedureInspectRecordOpenV2Controller extends BaseController {

    @Resource
    private ProcedureInspectRecordService inspectRecordService;
    @Resource
    private ProcedureInspectRecordSearchHandler procedureInspectRecordSearchHandler;

    /**
     * 查询工序检验记录列表
     *
     * @return
     */
    @Operation(summary = "查询工序检验记录列表", description = "查询工序检验记录列表")
    @PostMapping("/list/search")
    public Result<WebPageResult<ProcedureInspectRecordVO>> getList(@RequestBody ProcedureInspectRecordQueryDTO dto) {
        WebPageResult<ProcedureInspectRecordVO> entities = procedureInspectRecordSearchHandler.webSearchRead(dto);
        return com.yelink.filter.domain.Result.success(entities);
    }
}
