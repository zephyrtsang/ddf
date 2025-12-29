package com.yelink.dfs.open.v2.approve;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.approve.config.ApproveRecordEntity;
import com.yelink.dfs.open.v2.approve.dto.ApproveRecordTreeSelectDTO;
import com.yelink.dfs.open.v2.approve.dto.BatchUpdateUnderApprovalDTO;
import com.yelink.dfs.service.approve.config.ApproveRecordService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author yejiarun
 * @description 模块审批管理
 * @Date 2021/05/24
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/approve/record")
@Tag(name = "配置中心/V2/审批记录接口")
public class ApproveRecordOpenV2Controller extends BaseController {

    private ApproveRecordService approveRecordService;

    /**
     * 查询审批记录树
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询审批记录树", description = "查询审批记录树")
    @PostMapping("/tree")
    public Result<List<ApproveRecordEntity>> tree(@RequestBody @Validated ApproveRecordTreeSelectDTO dto) {
        List<ApproveRecordEntity> list = approveRecordService.tree(dto);
        return Result.success(list);
    }

    /**
     * 批量更新审批中节点
     *
     * @param dtos
     * @return
     */
    @Operation(summary = "批量更新审批中节点", description = "批量更新审批中节点")
    @PostMapping("/batch/update/under_approval")
    public Result batchUpdateUnderApproval(@RequestBody @Validated List<BatchUpdateUnderApprovalDTO> dtos) {
        approveRecordService.batchUpdateUnderApproval(dtos);
        return Result.success();
    }

}
