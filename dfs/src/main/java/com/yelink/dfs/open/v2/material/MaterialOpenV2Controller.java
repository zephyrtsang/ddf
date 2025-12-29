package com.yelink.dfs.open.v2.material;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.filter.search.impl.MaterialSearchHandler;
import com.yelink.dfs.open.v1.material.dto.UpdateInsertMaterialDTO;
import com.yelink.dfs.open.v2.common.dto.AppendixDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialBatchDeleteDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialBatchInsertDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialBatchUpdateDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialCodeDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialDetailQueryDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialQueryDTO;
import com.yelink.dfs.open.v2.material.vo.MaterialBatchDeleteResultVO;
import com.yelink.dfs.open.v2.material.vo.MaterialBatchInsertResultVO;
import com.yelink.dfs.open.v2.material.vo.MaterialBatchUpdateResultVO;
import com.yelink.dfs.open.v2.material.vo.MaterialFieldDetailVO;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfs.open.v2.material.vo.MaterialSyncResultVO;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.WebPageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zhuang
 * @description 物料对外接口
 * @Date 2022/9/19
 */
@Tag(name = "工艺中心/V2/物料接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/materials")
public class MaterialOpenV2Controller extends BaseController {

    private final MaterialService materialService;
    private final MaterialSearchHandler materialSearchHandler;

    /**
     * 同步物料
     *
     * @param dtos 需要同步的物料列表
     * @return 同步结果，包含成功和失败的详细信息
     */
    @Operation(summary = "同步物料", description = """
            唯一标识:物料编码，不存在新增，存在则更新。
            返回结果包含：
            - insertedCodes: 新增的物料编码列表
            - updatedCodes: 更新的物料编码列表
            - successCount: 成功数量
            - failedCount: 失败数量
            - failures: 失败详情列表
            返回状态码说明：
            1584: 物料类型id和物料类型名称不能同时为空
            1585: 物料类型不存在
            1020: 参数错误（如sort字段值无效）
            5142: 传入的参数不能为空""")
    @PostMapping("/upsert")
    public Result<MaterialSyncResultVO> sync(@RequestBody @Valid List<UpdateInsertMaterialDTO> dtos, BindingResult bindingResult) {
        // 验证必需字段，忽略type字段的验证（因为支持通过typeName自动创建物料类型）
        String typeField = ColumnUtil.getField(UpdateInsertMaterialDTO::getType);
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            // 检查字段路径是否包含type字段（支持嵌套字段路径，如dtos[0].type）
            if (fieldError.getField().equals(typeField) || fieldError.getField().endsWith("." + typeField)) {
                continue;
            }
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL.fmtDes(fieldError.getDefaultMessage()));
        }

        if (CollectionUtils.isEmpty(dtos)) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL.fmtDes("物料列表不能为空"));
        }

        try {
            MaterialSyncResultVO result = materialService.sync(dtos);
            return Result.success(result);
        } catch (ResponseException e) {
            // 重新抛出业务异常，让全局异常处理器处理
            throw e;
        } catch (Exception e) {
            log.error("同步物料操作失败，错误信息：{}", e.getMessage(), e);
            throw new ResponseException(RespCodeEnum.SYSTEM_ERROR.fmtDes("同步物料操作失败，请联系开发人员"));
        }
    }

    /**
     * 查询物料列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询物料列表", description = "查询物料列表", hidden = true)
    @PostMapping("/list")
    public Result<PageResult<MaterialFieldDetailVO>> list(@RequestBody MaterialQueryDTO dto) {
        Page<MaterialEntity> page = materialService.getList(dto);
        return Result.success(page, MaterialFieldDetailVO.class);
    }

    /**
     * 查询基础信息
     */
    @Operation(summary = "查询物料列表", description = "查询物料列表")
    @PostMapping("/list/search")
    public com.yelink.filter.domain.Result<WebPageResult<MaterialFieldVO>> searchList(@RequestBody MaterialQueryDTO queryDTO) {
        return com.yelink.filter.domain.Result.success(materialSearchHandler.webSearchRead(queryDTO));
    }

    /**
     * 查询物料详情
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询物料详情", description = "查询物料详情")
    @PostMapping("/detail")
    public Result<MaterialFieldDetailVO> detail(@RequestBody MaterialDetailQueryDTO dto) {
        MaterialFieldDetailVO vo = materialService.detail(dto);
        return Result.success(vo);
    }

    /**
     * 查询物料附件列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询物料附件列表")
    @PostMapping("/appendix/list")
    public Result<List<AppendixDTO>> appendixList(@RequestBody @Validated MaterialCodeDTO dto) {
        List<AppendixDTO> list = JacksonUtil.convertArray(materialService.getAppendixList(dto.getMaterialCode()), AppendixDTO.class);
        return Result.success(list);
    }

    /**
     * 批量新增物料
     *
     * @param dto 批量新增物料DTO
     * @return
     */
    @Operation(summary = "批量新增物料", description = """
            批量新增物料，已存在的物料编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            1584: 物料类型id和物料类型名称不能同时为空
            1585: 物料类型不存在
            5142: 传入的参数不能为空""")
    @PostMapping("/batch/add")
    public Result<MaterialBatchInsertResultVO> batchAdd(@RequestBody @Valid MaterialBatchInsertDTO dto, BindingResult bindingResult) {
        // 忽略父类对于Type字段的校验，因为UpdateInsertMaterialDTO支持通过typeName自动创建物料类型
        String typeField = ColumnUtil.getField(UpdateInsertMaterialDTO::getType);
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            // 检查字段路径是否包含type字段（支持嵌套字段路径，如materials[0].type）
            if (fieldError.getField().equals(typeField) || fieldError.getField().endsWith("." + typeField)) {
                continue;
            }
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL.fmtDes(fieldError.getDefaultMessage()));
        }
        if (CollectionUtils.isEmpty(dto.getMaterials())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            MaterialBatchInsertResultVO result = materialService.batchInsert(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            MaterialBatchInsertResultVO result = e.getOperationResult(MaterialBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        } catch (ResponseException e) {
            // 重新抛出业务异常，让全局异常处理器处理
            throw e;
        } catch (Exception e) {
            log.error("批量新增物料操作失败，错误信息：{}", e.getMessage(), e);
            throw new ResponseException(RespCodeEnum.SYSTEM_ERROR.fmtDes("批量新增物料操作失败，请联系开发人员"));
        }
    }

    /**
     * 批量更新物料
     *
     * @param dto 批量更新物料DTO
     * @return
     */
    @Operation(summary = "批量更新物料", description = """
            批量更新物料，只更新已存在的物料编码，不存在的物料编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            1584: 物料类型id和物料类型名称不能同时为空
            1585: 物料类型不存在
            5142: 传入的参数不能为空""")
    @PostMapping("/batch/update")
    public Result<MaterialBatchUpdateResultVO> batchUpdate(@RequestBody @Valid MaterialBatchUpdateDTO dto, BindingResult bindingResult) {
        // 忽略父类对于Type字段的校验，因为UpdateInsertMaterialDTO支持通过typeName自动创建物料类型
        String typeField = ColumnUtil.getField(UpdateInsertMaterialDTO::getType);
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            // 检查字段路径是否包含type字段（支持嵌套字段路径，如materials[0].type）
            if (fieldError.getField().equals(typeField) || fieldError.getField().endsWith("." + typeField)) {
                continue;
            }
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL.fmtDes(fieldError.getDefaultMessage()));
        }

        if (CollectionUtils.isEmpty(dto.getMaterials())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            MaterialBatchUpdateResultVO result = materialService.batchUpdate(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            MaterialBatchUpdateResultVO result = e.getOperationResult(MaterialBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        } catch (ResponseException e) {
            // 重新抛出业务异常，让全局异常处理器处理
            throw e;
        } catch (Exception e) {
            log.error("批量更新物料操作失败，错误信息：{}", e.getMessage(), e);
            throw new ResponseException(RespCodeEnum.SYSTEM_ERROR.fmtDes("批量更新物料操作失败，请联系开发人员"));
        }
    }

    /**
     * 批量删除物料
     *
     * @param dto 批量删除物料DTO
     * @return
     */
    @Operation(summary = "批量删除物料", description = """
            批量删除物料，删除前自动进行完整的业务校验，删除失败会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            5142: 传入的参数不能为空""")
    @DeleteMapping("/batch/delete")
    public Result<MaterialBatchDeleteResultVO> batchDelete(@RequestBody @Valid MaterialBatchDeleteDTO dto) {
        if (CollectionUtils.isEmpty(dto.getMaterialCodes())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            MaterialBatchDeleteResultVO result = materialService.batchDelete(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            MaterialBatchDeleteResultVO result = e.getOperationResult(MaterialBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        } catch (ResponseException e) {
            // 重新抛出业务异常，让全局异常处理器处理
            throw e;
        } catch (Exception e) {
            log.error("批量删除物料操作失败，错误信息：{}", e.getMessage(), e);
            throw new ResponseException(RespCodeEnum.SYSTEM_ERROR.fmtDes("批量删除物料操作失败，请联系开发人员"));
        }
    }

}
