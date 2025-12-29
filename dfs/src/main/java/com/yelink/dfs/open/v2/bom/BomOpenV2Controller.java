package com.yelink.dfs.open.v2.bom;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.filter.search.impl.BomSearchHandler;
import com.yelink.dfs.open.v1.production.dto.BomRawMaterialDeleteDTO;
import com.yelink.dfs.open.v1.production.dto.BomRawMaterialInsertDTO;
import com.yelink.dfs.open.v1.production.dto.BomRawMaterialUpdateDTO;
import com.yelink.dfs.open.v2.bom.dto.BomListDTO;
import com.yelink.dfs.open.v2.bom.dto.BomUpdateInsertDTO;
import com.yelink.dfs.open.v2.bom.dto.BomBatchDeleteDTO;
import com.yelink.dfs.open.v2.bom.dto.BomDetailQueryDTO;
import com.yelink.dfs.open.v2.bom.dto.BomBatchInsertDTO;
import com.yelink.dfs.open.v2.bom.dto.BomBatchUpdateDTO;
import com.yelink.dfs.open.v2.bom.dto.BomQueryDTO;
import com.yelink.dfs.open.v2.bom.vo.BomBatchDeleteResultVO;
import com.yelink.dfs.open.v2.bom.vo.BomBatchInsertResultVO;
import com.yelink.dfs.open.v2.bom.vo.BomBatchUpdateResultVO;
import com.yelink.dfs.open.v2.bom.vo.BomDetailVO;
import com.yelink.dfs.open.v2.bom.vo.BomSyncResultVO;
import com.yelink.dfs.open.v2.bom.vo.BomVO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderListQueryDTO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderDetailVO;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.filter.domain.WebPageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author shenzm
 * @description BOM管理接口
 * @Date 2022/9/26
 */
@Tag(name = "工艺中心/V2/BOM接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/boms")
@Validated
public class BomOpenV2Controller extends BaseController {

    private BomService bomService;
    private BomSearchHandler bomSearchHandler;

    /**
     * 查询BOM列表
     *
     * @param dto 查询条件DTO
     * @return BOM列表
     */
    @Operation(summary = "查询BOM列表", description = "默认查询基础信息，可通过参数选择性查询BOM的附加信息", hidden = true)
    @PostMapping("/list")
    public Result<PageResult<BomVO>> list(@RequestBody BomQueryDTO dto) {
        Page<BomEntity> page = bomService.list(dto);
        return Result.success(page, BomVO.class);
    }

    /**
     * 查询基础信息
     */
    @Operation(summary = "查询BOM列表", description = "默认查询基础信息，可通过参数选择性查询BOM的附加信息")
    @PostMapping("/list/search")
    public com.yelink.filter.domain.Result<WebPageResult<BomDetailVO>> searchList(@RequestBody BomQueryDTO queryDTO) {
        return com.yelink.filter.domain.Result.success(bomSearchHandler.webSearchRead(queryDTO));
    }

    /**
     * BOM详情
     *
     * @param dto 详情查询DTO
     * @return BOM详情
     */
    @Operation(summary = "BOM详情", description = """
            支持通过BOM编号或ID查询详情。
            查询优先级：优先使用BOM编号，编号为空时使用ID。
            BOM编号和ID至少需要提供一个。

            支持通过版本参数查询指定版本的BOM，不指定版本时返回最新版本。

            返回完整的BOM信息，可通过queryAddition参数选择性查询附加信息：
            - bomRawMaterialEntities: BOM子物料清单
            - materialFields: 物料字段信息

            返回状态码说明：
            DFS.BOM.0003: BOM不存在
            """)
    @PostMapping("/detail")
    public Result<BomVO> detail(@RequestBody @Valid BomDetailQueryDTO dto) {
        BomVO vo = bomService.detailV2(dto);
        return Result.success(vo);
    }

    /**
     * 批量新增BOM
     *
     * @param dto 批量新增BOM DTO
     * @return 新增结果
     */
    @Operation(summary = "批量新增BOM", description = """
            批量新增BOM，已存在的BOM编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。

            BOM子物料处理规则：
            1. 批量新增BOM时必填
            2. 一但传值，就会删除源数据，并重新插入

            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.BOM.0002: BOM编号已存在
            DFS.BOM.0004: BOM编号不能为空
            DFS.BOM.0005: 物料编码不能为空
            DFS.BOM.0009: BOM版本不能为空
            DFS.BOM.0010: BOM关联的物料不存在
            DFS.BOM.0007: BOM数据校验错误
            DFS.BOM.0011: BOM需要关联子物料
            """)
    @PostMapping("/batch/add")
    public Result<BomBatchInsertResultVO> batchInsert(@RequestBody @Valid BomBatchInsertDTO dto) {
        try {
            BomBatchInsertResultVO result = bomService.batchInsertBoms(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            BomBatchInsertResultVO result = e.getOperationResult(BomBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新BOM
     *
     * @param dto 批量更新BOM DTO
     * @return 更新结果
     */
    @Operation(summary = "批量更新BOM", description = """
            批量更新BOM，只更新已存在的BOM编码，不存在的BOM编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。

            BOM子物料处理规则：
            1. bomRawMaterialEntities传null不更新，传空数组则是删除
            2. 一但传值，就会删除源数据，并重新插入

            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.BOM.0003: BOM不存在
            DFS.BOM.0004: BOM编号不能为空
            DFS.BOM.0005: 物料编码不能为空
            DFS.BOM.0009: BOM版本不能为空
            DFS.BOM.0010: BOM关联的物料不存在
            DFS.BOM.0007: BOM数据校验错误
            """)
    @PostMapping("/batch/update")
    public Result<BomBatchUpdateResultVO> batchUpdate(@RequestBody @Valid BomBatchUpdateDTO dto) {
        try {
            BomBatchUpdateResultVO result = bomService.batchUpdateBoms(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            BomBatchUpdateResultVO result = e.getOperationResult(BomBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量删除BOM
     *
     * @param dto 批量删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    @Operation(summary = "批量删除BOM", description = """
            删除BOM会进行完整的业务校验，只有创建状态的BOM才能被删除。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.BOM.0003: BOM不存在
            DFS.BOM.0004: BOM编号不能为空
            DFS.BOM.0006: BOM状态不符合删除条件
            DFS.BOM.0007: BOM数据校验错误
            """)
    @DeleteMapping("/batch/delete")
    public Result<BomBatchDeleteResultVO> batchDelete(@RequestBody @Valid BomBatchDeleteDTO dto) {
        try {
            BomBatchDeleteResultVO result = bomService.batchDeleteBoms(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            BomBatchDeleteResultVO result = e.getOperationResult(BomBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 同步BOM
     *
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    @Operation(summary = "同步BOM", description = """
            唯一标识:BOM编码，不存在新增，存在则更新。
            返回详细的同步结果，包括新增、更新和失败的记录信息。

            BOM子物料处理规则：
            1. 新增时必填，更新时bomRawMaterialEntities传null不更新，传空数组则是删除
            2. 一但传值，就会删除源数据，并重新插入

            返回状态码说明：
            DFS.BOM.0004: BOM编号不能为空
            DFS.BOM.0005: 物料编码不能为空
            DFS.BOM.0009: BOM版本不能为空
            DFS.BOM.0010: BOM关联的物料不存在
            DFS.BOM.0008: BOM同步失败
            """)
    @PostMapping("/upsert")
    public Result<BomSyncResultVO> syncBoms(@RequestBody @Valid BomListDTO request) {
        try {
            BomSyncResultVO result = bomService.syncBoms(request.getBoms());
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            BomSyncResultVO result = e.getOperationResult(BomSyncResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量新增BOM子物料
     *
     * @param dto BOM子物料新增DTO
     * @return 新增的子物料ID列表
     */
    @Operation(summary = "批量新增BOM子物料", description = """
            批量新增BOM子物料，会对子物料进行完整的业务处理。
            返回新增的子物料ID列表，可用于后续的更新或删除操作。
            """)
    @PostMapping("/materials/batch/add")
    public Result<List<Integer>> batchAddMaterials(@RequestBody @Valid BomRawMaterialInsertDTO dto) {
        List<Integer> ids = bomService.batchAddMaterials(dto);
        return Result.success(ids);
    }

    /**
     * 批量更新BOM子物料
     *
     * @param dto BOM子物料更新DTO
     * @return 更新的子物料ID列表
     */
    @Operation(summary = "批量更新BOM子物料", description = """
            批量更新BOM子物料，会对子物料进行完整的业务处理。
            需要传入子物料的ID进行更新，返回更新的子物料ID列表。
            """)
    @PostMapping("/materials/batch/update")
    public Result<List<Integer>> batchUpdateMaterials(@RequestBody @Valid BomRawMaterialUpdateDTO dto) {
        List<Integer> ids = bomService.batchUpdateMaterials(dto);
        return Result.success(ids);
    }

    /**
     * 批量删除BOM子物料
     *
     * @param dto BOM子物料删除DTO
     * @return 删除的子物料ID列表
     */
    @Operation(summary = "批量删除BOM子物料", description = """
            批量删除BOM子物料，同时会删除相关的替代物料关系。
            """)
    @DeleteMapping("/materials/batch/delete")
    public Result<List<Integer>> batchDeleteMaterials(@RequestBody @Valid BomRawMaterialDeleteDTO dto) {
        List<Integer> ids = bomService.batchDeleteMaterials(dto);
        return Result.success(ids);
    }

}
