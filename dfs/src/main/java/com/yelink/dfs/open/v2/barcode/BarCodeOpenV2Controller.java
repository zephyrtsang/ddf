package com.yelink.dfs.open.v2.barcode;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.open.v1.barcode.dto.InsertBarCodeDTO;
import com.yelink.dfs.open.v2.barcode.dto.BarCodeBatchDeleteDTO;
import com.yelink.dfs.open.v2.barcode.dto.BarCodeBatchUpdateDTO;
import com.yelink.dfs.open.v2.barcode.dto.BarCodeDetailQueryDTO;
import com.yelink.dfs.open.v2.barcode.dto.BarCodeInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.barcode.dto.BarCodeListDTO;
import com.yelink.dfs.open.v2.barcode.dto.BarCodeQueryDTO;
import com.yelink.dfs.open.v2.barcode.dto.GenerateAndInsertBarCodeV2DTO;
import com.yelink.dfs.open.v2.barcode.vo.BarCodeBatchDeleteResultVO;
import com.yelink.dfs.open.v2.barcode.vo.BarCodeBatchInsertResultVO;
import com.yelink.dfs.open.v2.barcode.vo.BarCodeBatchUpdateResultVO;
import com.yelink.dfs.open.v2.barcode.vo.BarCodeSyncResultVO;
import com.yelink.dfs.open.v2.barcode.vo.BarCodeVO;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author yejiarun
 * @description 批次管理
 * @Date 2021/05/24
 */
@Tag(name = "标识中心/V2/批次管理接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/bar/code")
public class BarCodeOpenV2Controller extends BaseController {

    private BarCodeService barCodeService;

    /**
     * 根据编码规则生成并新增批次
     *
     * @param dto
     * @return
     */
    @PostMapping("/add")
    @Operation(summary = "根据编码规则生成批次号并新增批次", description = """
            需要先调用编码规则接口获取编码规则id，再传递必要参数进行批次号生成和批次新增。
            返回状态码说明：
            7032: 批次关联单号不能为空
            7033: 批次关联物料编号不能为空
            7100: 物料不是按批次管理物料，不能新增批次
            7101: 批量新增时，编码规则需要存在自动生成序号
            7105: 新增批次需要编码规则数据
            DFS.NUMBER_RULE.0001: 编码规则不存在
            DFS.NUMBER_RULE.0002: 编码规则解析失败""")
    public Result<List<String>> addNewBarCodeByRuleCode(@RequestBody GenerateAndInsertBarCodeV2DTO dto) {
        BarCodeEntity entity = JSON.parseObject(JSON.toJSONString(dto), BarCodeEntity.class);
        entity.setCreateTime(new Date());
        entity.setCheckTimesNeedAddOne(false);
        List<String> list = barCodeService.generateAndAddBarCodeByOpen(entity);
        return Result.success(list);
    }

    /**
     * 查询批次列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询批次列表", description = "可自定义查询需要关联的数据")
    @PostMapping("/list")
    public Result<PageResult<BarCodeVO>> list(@RequestBody BarCodeQueryDTO dto) {
        Page<BarCodeEntity> page = barCodeService.getList2(dto);
        return Result.success(page, BarCodeVO.class);
    }

    /**
     * 批次详情
     *
     * @param dto 详情查询DTO
     * @return 批次详情
     */
    @Operation(summary = "批次详情", description = """
            支持通过条码号或ID查询详情。
            查询优先级：优先使用条码号，条码号为空时使用ID。
            条码号和ID至少需要提供一个。
            返回状态码说明：
            DFS.BATCH.0002: 批次不存在
            DFS.PARAM.0001: 条码号和ID至少需要提供一个""")
    @PostMapping("/detail")
    public Result<BarCodeVO> detail(@RequestBody BarCodeDetailQueryDTO dto) {
        BarCodeEntity entity = barCodeService.detailV2(dto);
        BarCodeVO vo = JacksonUtil.convertObject(entity, BarCodeVO.class);
        return Result.success(vo);
    }

    /**
     * 批量新增批次
     *
     * @param dtos 批量新增批次DTO列表
     * @return 新增结果
     */
    @Operation(summary = "批量新增批次", description = """
            批量新增批次，已存在的条码号会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.BATCH.0001: 批次号已存在
            DFS.BATCH.0003: 批次号不能为空
            DFS.BATCH.0004: 物料编码不能为空
            DFS.BATCH.0006: 批次数据校验错误
            7100: 物料不是按批次管理物料，不能新增批次
            7059: 批次号重复，请检查""")
    @PostMapping("/batch/add")
    public Result<BarCodeBatchInsertResultVO> batchAdd(@RequestBody @Valid List<InsertBarCodeDTO> dtos) {
        if (CollectionUtils.isEmpty(dtos)) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            BarCodeBatchInsertResultVO result = barCodeService.batchInsertBarCodesV2(dtos);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            BarCodeBatchInsertResultVO result = e.getOperationResult(BarCodeBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新批次
     *
     * @param dto 批量更新批次DTO
     * @return 更新结果
     */
    @Operation(summary = "批量更新批次", description = "批量更新批次，只更新已存在的条码号，不存在的条码号会返回失败信息。\n" +
            "批量操作保证事务一致性：要么全部成功，要么全部失败。\n" +
            "如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。\n" +
            "返回状态码说明：\n" +
            "DFS.BATCH.0002: 批次不存在\n" +
            "DFS.BATCH.0003: 批次号不能为空\n" +
            "DFS.BATCH.0006: 批次数据校验错误")
    @PostMapping("/batch/update")
    public Result<BarCodeBatchUpdateResultVO> batchUpdate(@RequestBody @Valid BarCodeBatchUpdateDTO dto) {
        if (CollectionUtils.isEmpty(dto.getBatches())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            BarCodeBatchUpdateResultVO result = barCodeService.batchUpdateBarCodes(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            BarCodeBatchUpdateResultVO result = e.getOperationResult(BarCodeBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量删除批次V2
     *
     * @param deleteDTO 条码号列表
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    @Operation(summary = "批量删除批次", description = """
            删除批次会进行完整的业务校验。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.BATCH.0002: 批次不存在
            DFS.BATCH.0005: 批次状态不符合删除条件
            DFS.BATCH.0006: 批次数据校验错误
            7071: 删除失败: 非创建状态不允许删除
            7201: 批次绑定了流水码，不能删除""")
    @DeleteMapping("/batch/delete")
    public Result<BarCodeBatchDeleteResultVO> batchDeleteV2(@RequestBody BarCodeBatchDeleteDTO deleteDTO) {
        try {
            BarCodeBatchDeleteResultVO result = barCodeService.batchDeleteBarCodesV2(deleteDTO.getBarCodes());
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            BarCodeBatchDeleteResultVO result = e.getOperationResult(BarCodeBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 同步批次
     *
     * @param request 包含批次列表的请求对象
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    @Operation(summary = "同步批次", description = """
            唯一标识:条码号，不存在新增，存在则更新。
            返回详细的同步结果，包括新增、更新和失败的记录信息。
            返回状态码说明：
            DFS.BATCH.0003: 批次号不能为空
            DFS.BATCH.0004: 物料编码不能为空
            DFS.BATCH.0007: 批次同步失败
            7100: 物料不是按批次管理物料，不能新增批次
            7059: 批次号重复，请检查""")
    @PostMapping("/upsert")
    public Result<BarCodeSyncResultVO> sync(@RequestBody @Valid BarCodeListDTO request) {
        BarCodeSyncResultVO result = barCodeService.syncBarCodes(request.getBarCodes());
        return Result.success(result);
    }

}
