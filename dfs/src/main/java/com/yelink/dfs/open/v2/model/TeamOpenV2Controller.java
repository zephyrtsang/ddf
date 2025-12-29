package com.yelink.dfs.open.v2.model;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.model.dto.TeamBatchDeleteDTO;
import com.yelink.dfs.open.v2.model.dto.TeamBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.TeamBatchSyncDTO;
import com.yelink.dfs.open.v2.model.dto.TeamBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.TeamDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.TeamQueryDTO;
import com.yelink.dfs.open.v2.model.vo.TeamBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamSyncResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamVO;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2025/4/27
 */
@Tag(name = "工作中心/V2/班组接口")
@Slf4j
@RestController
@RequestMapping("/v2/open/team")
@AllArgsConstructor
public class TeamOpenV2Controller extends BaseController {

    private final SysTeamService sysTeamService;

    /**
     * 查询设备列表
     *
     * @return
     */
    @Operation(summary = "查询班组列表")
    @PostMapping("/list")
    public Result<PageResult<TeamVO>> list(@RequestBody TeamQueryDTO dto) {
        return Result.success(sysTeamService.getList2(dto));
    }

    @Operation(summary = "批量新增班组配置", description = """
            批量新增班组，已存在的班组编号会返回失败信息。
            使用班组类型名称（如：仓管、生管、生产、质检、维修、设备维护）而不是类型ID。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.TEAM.0001: 班组编号已存在
            DFS.TEAM.0003: 班组编号不能为空
            DFS.TEAM.0004: 班组名称不能为空
            DFS.TEAM.0005: 班组类型名称不能为空或不存在
            """)
    @PostMapping("/batch/add")
    public Result<TeamBatchInsertResultVO> batchAddTeam(@RequestBody @Valid TeamBatchInsertDTO dto) {
        if (CollectionUtils.isEmpty(dto.getTeams())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            TeamBatchInsertResultVO result = sysTeamService.batchInsertTeams(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            TeamBatchInsertResultVO result = e.getOperationResult(TeamBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    @Operation(summary = "批量更新班组配置", description = """
            批量更新班组，使用班组编号作为更新条件。
            使用班组类型名称（如：仓管、生管、生产、质检、维修、设备维护）而不是类型ID。
            只更新已存在的班组编号，不存在的班组编号会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.TEAM.0002: 班组不存在
            DFS.TEAM.0003: 班组编号不能为空
            DFS.TEAM.0005: 班组类型名称不能为空或不存在
            """)
    @PostMapping("/batch/update")
    public Result<TeamBatchUpdateResultVO> batchUpdateTeam(@RequestBody @Valid TeamBatchUpdateDTO dto) {
        if (CollectionUtils.isEmpty(dto.getTeams())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            TeamBatchUpdateResultVO result = sysTeamService.batchUpdateTeams(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            TeamBatchUpdateResultVO result = e.getOperationResult(TeamBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    @Operation(summary = "批量删除班组配置", description = """
            批量删除班组，使用班组编号作为删除条件。
            会进行完整的业务校验。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.TEAM.0002: 班组不存在
            DFS.TEAM.0006: 班组状态不符合删除条件
            """)
    @DeleteMapping("/batch/delete")
    public Result<TeamBatchDeleteResultVO> deleteTeam(@RequestBody @Validated TeamBatchDeleteDTO dto) {
        try {
            TeamBatchDeleteResultVO result = sysTeamService.batchDeleteTeamsV2(dto.getTeamCodes());
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            TeamBatchDeleteResultVO result = e.getOperationResult(TeamBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    @Operation(summary = "同步班组配置", description = """
            根据班组编号自动判断新增或更新操作
            使用班组类型名称（如：仓管、生管、生产、质检、维修、设备维护）而不是类型ID。
            班组编号已存在则更新，不存在则新增
            返回状态码说明：
            DFS.TEAM.0003: 班组编号不能为空
            DFS.TEAM.0004: 班组名称不能为空
            DFS.TEAM.0005: 班组类型名称不能为空或不存在
            """)
    @PostMapping("/upsert")
    public Result<TeamSyncResultVO> syncTeams(@RequestBody @Valid TeamBatchSyncDTO dto) {
        if (CollectionUtils.isEmpty(dto.getTeams())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        TeamSyncResultVO result = sysTeamService.syncTeams(dto);
        return Result.success(result);
    }

    @Operation(summary = "获取班组详情", description = """
            支持通过班组编号或ID查询详情
            返回状态码说明：
            DFS.TEAM.0002: 班组不存在
            """)
    @PostMapping("/detail")
    public Result<TeamVO> detail(@RequestBody @Valid TeamDetailQueryDTO dto) {
        TeamVO result = sysTeamService.detail(dto);
        return Result.success(result);
    }

}





























































