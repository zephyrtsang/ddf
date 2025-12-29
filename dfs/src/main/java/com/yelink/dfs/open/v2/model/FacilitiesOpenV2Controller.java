package com.yelink.dfs.open.v2.model;

import com.yelink.dfs.open.v2.model.dto.FacilitiesBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesDeleteDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesListDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesQueryDTO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesSyncResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesVO;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 * @author idea
 */
@Tag(name = "工作中心/V2/工位接口")
@Slf4j
@RestController
@RequestMapping("/v2/open/facilities")
@AllArgsConstructor
@Validated
public class FacilitiesOpenV2Controller {
    private FacilitiesService facilitiesService;


    @Operation(summary = "查询工位列表", description = "默认查询基础信息，可通过参数选择性查询附加信息")
    @PostMapping("/list")
    public Result<PageResult<FacilitiesVO>> pageV2(@RequestBody FacilitiesQueryDTO dto) {
        return Result.success(facilitiesService.pageV2(dto));
    }

    @Operation(summary = "工位详情", description = """
            支持通过工位编码或ID查询详情。
            查询优先级：优先使用工位编码，编码为空时使用ID。
            编码和ID至少需要提供一个。
            返回状态码说明：
            DFS.FACILITIES.0002: 工位不存在""")
    @PostMapping("/detail")
    public Result<FacilitiesVO> detail(@RequestBody FacilitiesDetailQueryDTO dto) {
        FacilitiesVO vo = facilitiesService.detailV2(dto);
        return Result.success(vo);
    }

    /**
     * 批量新增工位
     *
     * @param dto 批量新增工位DTO
     * @return 新增结果
     */
    @Operation(summary = "批量新增工位", description = """
            批量新增工位，已存在的工位编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.FACILITIES.0001: 工位编码已存在
            DFS.FACILITIES.0003: 工位编码不能为空
            DFS.FACILITIES.0004: 工位名称不能为空
            DFS.FACILITIES.0005: 单位id不能为空
            DFS.FACILITIES.0009: 工位类型不存在
            DFS.PRODUCTION_LINE.0002: 制造单元不存在
            DFS.USER.0001: 用户已被禁用或删除
            DFS.MODEL.0004: 存在不属于系统的类型
            员工账号不存在: 绑定的员工账号在系统中不存在""")
    @PostMapping("/batch/add")
    public Result<FacilitiesBatchInsertResultVO> batchAdd(@RequestBody @Valid FacilitiesBatchInsertDTO dto) {
        if (CollectionUtils.isEmpty(dto.getFacilities())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            FacilitiesBatchInsertResultVO result = facilitiesService.batchInsertFacilities(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            FacilitiesBatchInsertResultVO result = e.getOperationResult(FacilitiesBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新工位
     *
     * @param dto 批量更新工位DTO
     * @return 更新结果
     */
    @Operation(summary = "批量更新工位", description = """
            批量更新工位，只更新已存在的工位编码，不存在的工位编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.FACILITIES.0002: 工位不存在
            DFS.FACILITIES.0003: 工位编码不能为空
            DFS.PRODUCTION_LINE.0002: 制造单元不存在
            DFS.USER.0001: 用户已被禁用或删除
            DFS.MODEL.0004: 存在不属于系统的类型
            员工账号不存在: 绑定的员工账号在系统中不存在""")
    @PostMapping("/batch/update")
    public Result<FacilitiesBatchUpdateResultVO> batchUpdate(@RequestBody @Valid FacilitiesBatchUpdateDTO dto) {
        if (CollectionUtils.isEmpty(dto.getFacilities())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            FacilitiesBatchUpdateResultVO result = facilitiesService.batchUpdateFacilities(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            FacilitiesBatchUpdateResultVO result = e.getOperationResult(FacilitiesBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量删除工位
     *
     * @param dto 批量删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    @Operation(summary = "批量删除工位", description = """
            删除工位会进行完整的业务校验。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.FACILITIES.0002: 工位不存在
            DFS.FACILITIES.0006: 工位状态不符合删除条件
            该工位已存在包装工单，无法删除: 工位关联了包装工单，不能删除""")
    @DeleteMapping("/batch/delete")
    public Result<FacilitiesBatchDeleteResultVO> batchDelete(@RequestBody FacilitiesDeleteDTO dto) {
        try {
            FacilitiesBatchDeleteResultVO result = facilitiesService.batchDeleteFacilities(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            FacilitiesBatchDeleteResultVO result = e.getOperationResult(FacilitiesBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 同步工位
     *
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    @Operation(summary = "同步工位", description = """
            唯一标识:工位编码，不存在新增，存在则更新。
            返回详细的同步结果，包括新增、更新和失败的记录信息。
            返回状态码说明：
            DFS.FACILITIES.0003: 工位编码不能为空
            DFS.FACILITIES.0004: 工位名称不能为空
            DFS.FACILITIES.0005: 单位id不能为空
            DFS.FACILITIES.0009: 工位类型不存在
            DFS.PRODUCTION_LINE.0002: 制造单元不存在
            DFS.USER.0001: 用户已被禁用或删除
            DFS.MODEL.0004: 存在不属于系统的类型
            DFS.FACILITIES.0008: 工位同步失败
            员工账号不存在: 绑定的员工账号在系统中不存在""")
    @PostMapping("/upsert")
    public Result<FacilitiesSyncResultVO> sync(@RequestBody @Valid FacilitiesListDTO request) {
        FacilitiesSyncResultVO result = facilitiesService.syncFacilities(request.getFacilities());
        return Result.success(result);
    }
}
