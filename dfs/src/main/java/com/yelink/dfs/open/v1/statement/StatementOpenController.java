package com.yelink.dfs.open.v1.statement;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordDTO;
import com.yelink.dfs.entity.statement.dto.StatementProductionDTO;
import com.yelink.dfs.service.statement.StatementService;
import com.yelink.dfscommon.dto.dfs.ReporterRecordVO;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author lx
 * @description: 看板
 * @time 2025/11/25
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/statement")
public class StatementOpenController extends BaseController {

    private final StatementService statementService;

    /**
     * 生产报表-生产报工明细表
     */
    @Operation(summary = "查询生产报表-生产报工明细表")
    @PostMapping("/list/reporter/record")
    public ResponseData statementListReporterRecord(@RequestBody ReporterRecordDTO dto) {
        Page<ReporterRecordVO> reporterRecordVOPage = statementService.statementListReporterRecord(dto);
        return success(reporterRecordVOPage);
    }

    /**
     * 生产报表-生产绩效 分页版
     */
    @Operation(summary = "查询生产报表-生产绩效 分页版")
    @PostMapping("/page/work/order/efficiency")
    public ResponseData pageWorkOrderEfficiency(@RequestBody StatementProductionDTO.WorkOrderEfficiencySelectDTO dto) {
        Page<StatementProductionDTO.WorkOrderEfficiencyVO>  reporterRecordVOPage = statementService.pageWorkOrderEfficiency(dto);
        return success(reporterRecordVOPage);
    }

}

