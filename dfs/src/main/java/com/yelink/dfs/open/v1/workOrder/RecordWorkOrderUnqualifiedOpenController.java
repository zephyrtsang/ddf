package com.yelink.dfs.open.v1.workOrder;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.defect.dto.DefectRecordQueryDTO;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@Tag(name = "工作中心/V1/质检记录接口")
@RequestMapping("/v1/open/unqualified_record")
public class RecordWorkOrderUnqualifiedOpenController extends BaseController {

    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;

    @Operation(summary = "质检分析列表（可模糊查询）")
    @PostMapping("/list")
    public Result<PageResult<RecordWorkOrderUnqualifiedEntity>> getList(@RequestBody DefectRecordQueryDTO dto) {
        Page<RecordWorkOrderUnqualifiedEntity> result = recordWorkOrderUnqualifiedService.getList(dto);
        return Result.success(result);
    }

    @Operation(summary = "质量管理-质量报表-工位质检明细表")
    @PostMapping("/statement/record/list")
    public Result<PageResult<RecordWorkOrderUnqualifiedEntity>> getStatementRecordList(@RequestBody DefectRecordQueryDTO dto) {
        Page<RecordWorkOrderUnqualifiedEntity> result = recordWorkOrderUnqualifiedService.statementRecordList(dto);
        return Result.success(result);
    }

}
