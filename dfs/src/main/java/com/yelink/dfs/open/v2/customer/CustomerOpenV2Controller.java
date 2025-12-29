package com.yelink.dfs.open.v2.customer;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.order.CustomerEntity;
import com.yelink.dfs.entity.order.CustomerMaterialListEntity;
import com.yelink.dfs.open.v1.production.dto.CustomerInsertOrUpdateDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerMaterialInsertDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerBatchInsertDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerBatchUpdateDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerDeleteDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerDetailQueryDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialBatchDeleteDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialBatchInsertDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialBatchUpdateDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialDetailQueryDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialQueryDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerListDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialListDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerQueryDTO;
import com.yelink.dfs.open.v2.customer.vo.CustomerBatchDeleteResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerBatchInsertResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerBatchUpdateResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerFieldDetailVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerMaterialBatchOperationResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerMaterialDetailVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerMaterialSyncResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerSyncResultVO;
import com.yelink.dfs.service.order.CustomerMaterialListService;
import com.yelink.dfs.service.order.CustomerService;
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

import java.util.List;

/**
 * 客户档案对外接口
 *
 * @author zhuang
 * @Date 2022/9/18 21:33
 */
@Slf4j
@RestController
@AllArgsConstructor
@Validated
@RequestMapping("/v2/open/customers")
@Tag(name = "工作中心/V2/客户档案接口")
public class CustomerOpenV2Controller extends BaseController {

    private CustomerService customerService;
    private CustomerMaterialListService customerMaterialListService;

    /**
     * 同步客户档案信息
     *
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    @Operation(summary = "同步客户档案", description = """
            唯一标识:客户编码，不存在新增，存在则更新。
            客户状态：1-创建 2-生效 3-停用
            返回状态码说明：
            1232：客户代码不能重复
            1233：客户名称不能重复
            1281：客户状态值无效""")
    @PostMapping("/upsert")
    public Result<CustomerSyncResultVO> sync(@RequestBody @Valid CustomerListDTO request) {
        CustomerSyncResultVO result = customerService.sync(request.getCustomers());
        return Result.success(result);
    }

    /**
     * 查询客户档案列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询客户档案列表", description = "查询客户档案列表")
    @PostMapping("/list")
    public Result<PageResult<CustomerFieldDetailVO>> list(@RequestBody CustomerQueryDTO dto) {
        Page<CustomerEntity> page = customerService.getList(dto);
        return Result.success(page, CustomerFieldDetailVO.class);
    }

    /**
     * 查询客户档案详情
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询客户档案详情", description = "查询客户档案详情")
    @PostMapping("/detail")
    public Result<CustomerFieldDetailVO> detail(@RequestBody CustomerDetailQueryDTO dto) {
        CustomerFieldDetailVO vo = customerService.detail(dto);
        return Result.success(vo);
    }

    /**
     * 批量新增客户档案
     *
     * @param dto 批量新增客户档案DTO
     * @return
     */
    @Operation(summary = "批量新增客户档案", description = """
            批量新增客户档案，已存在的客户编码会返回失败信息。
            客户状态：1-创建 2-生效 3-停用
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            1232：客户代码不能重复
            1233：客户名称不能重复（包括数据库重复和同步的数据重复）
            1281：客户状态值无效
            5142: 传入的参数不能为空
            1282：客户邮箱重复""")
    @PostMapping("/batch/add")
    public Result<CustomerBatchInsertResultVO> batchAdd(@RequestBody @Valid CustomerBatchInsertDTO dto) {
        if (CollectionUtils.isEmpty(dto.getCustomers())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            CustomerBatchInsertResultVO result = customerService.batchInsert(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            CustomerBatchInsertResultVO result = e.getOperationResult(CustomerBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新客户档案
     *
     * @param dto 批量更新客户档案DTO
     * @return
     */
    @Operation(summary = "批量更新客户档案", description = """
            批量更新客户档案，只更新已存在的客户编码，不存在的客户编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            1233：客户名称不能重复
            1232：客户代码不能重复
            5142: 传入的参数不能为空
            1282：客户邮箱不能为空""")
    @PostMapping("/batch/update")
    public Result<CustomerBatchUpdateResultVO> batchUpdate(@RequestBody @Valid CustomerBatchUpdateDTO dto) {
        if (CollectionUtils.isEmpty(dto.getCustomers())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            CustomerBatchUpdateResultVO result = customerService.batchUpdate(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            CustomerBatchUpdateResultVO result = e.getOperationResult(CustomerBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }


    /**
     * 批量删除客户档案
     *
     * @param dto 批量删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    @Operation(summary = "批量删除客户档案", description = """
            删除客户档案会将客户物料、客户地址一并删除。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            1008: 请求参数错误
            1261: 客户不存在
            1280: 客户档案编码状态不符合删除条件""")
    @DeleteMapping("/batch/delete")
    public Result<CustomerBatchDeleteResultVO> batchDelete(@RequestBody CustomerDeleteDTO dto) {
        try {
            CustomerBatchDeleteResultVO result = customerService.batchDelete(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            CustomerBatchDeleteResultVO result = e.getOperationResult(CustomerBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }


    // 以下是客户物料清单相关接口
    /**
     * 同步客户物料清单
     *
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    @Operation(summary = "同步客户物料清单", description = """
            唯一标识:客户编码+物料编码，不存在新增，存在则更新.
            返回详细的同步结果，包括新增、更新和失败的记录信息。
            返回状态码说明：
            1261: 客户不存在
            1586: 物料不存在""")
    @PostMapping("/material/upsert")
    public Result<CustomerMaterialSyncResultVO> syncMaterials(@RequestBody @Valid CustomerMaterialListDTO request) {
        CustomerMaterialSyncResultVO result = customerService.syncMaterials(request.getMaterials());
        return Result.success(result);
    }

    /**
     * 查询客户物料列表
     *
     * @param dto 查询参数
     * @return 客户物料列表
     */
    @Operation(summary = "查询客户物料列表", description = "查询客户物料列表")
    @PostMapping("/material/list")
    public Result<PageResult<CustomerMaterialDetailVO>> listMaterials(@RequestBody CustomerMaterialQueryDTO dto) {
        Page<CustomerMaterialListEntity> page = customerMaterialListService.getList(dto);
        return Result.success(page, CustomerMaterialDetailVO.class);
    }

    /**
     * 查询客户物料详情
     *
     * @param dto 查询参数
     * @return 客户物料详情
     */
    @Operation(summary = "查询客户物料详情", description = "查询客户物料详情")
    @PostMapping("/material/detail")
    public Result<CustomerMaterialDetailVO> getMaterialDetail(@RequestBody CustomerMaterialDetailQueryDTO dto) {
        CustomerMaterialDetailVO vo = customerService.getMaterialDetail(dto);
        return Result.success(vo);
    }

    /**
     * 批量新增客户物料
     *
     * @param dto 批量新增客户物料DTO
     * @return 新增结果
     */
    @Operation(summary = "批量新增客户物料", description = "批量新增客户物料，支持多个客户对应多个物料的批量操作，已存在的客户物料会返回失败信息。\n" +
            "批量操作保证事务一致性：要么全部成功，要么全部失败。\n" +
            "如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。\n" +
            "返回状态码说明：\n" +
            "1261: 客户不存在\n" +
            "1586: 物料不存在\n" +
            "5142: 传入的参数不能为空")
    @PostMapping("/material/batch/add")
    public Result<CustomerMaterialBatchOperationResultVO> batchAddMaterials(@RequestBody @Valid CustomerMaterialBatchInsertDTO dto) {
        if (CollectionUtils.isEmpty(dto.getMaterials())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            CustomerMaterialBatchOperationResultVO result = customerService.batchInsertMaterials(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            CustomerMaterialBatchOperationResultVO result = e.getOperationResult(CustomerMaterialBatchOperationResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新客户物料
     *
     * @param dto 批量更新客户物料DTO
     * @return 更新结果
     */
    @Operation(summary = "批量更新客户物料", description = "批量更新客户物料，支持多个客户对应多个物料的批量操作，只更新已存在的客户物料，不存在的客户物料会返回失败信息。\n" +
            "批量操作保证事务一致性：要么全部成功，要么全部失败。\n" +
            "如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。\n" +
            "返回状态码说明：\n" +
            "1261: 客户不存在\n" +
            "1586: 物料不存在\n" +
            "1587: 客户物料不存在\n" +
            "5142: 传入的参数不能为空")
    @PostMapping("/material/batch/update")
    public Result<CustomerMaterialBatchOperationResultVO> batchUpdateMaterials(@RequestBody @Valid CustomerMaterialBatchUpdateDTO dto) {
        if (CollectionUtils.isEmpty(dto.getMaterials())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            CustomerMaterialBatchOperationResultVO result = customerService.batchUpdateMaterials(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            CustomerMaterialBatchOperationResultVO result = e.getOperationResult(CustomerMaterialBatchOperationResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量删除客户物料
     *
     * @param dto 批量删除客户物料DTO
     * @return 删除结果
     */
    @Operation(summary = "批量删除客户物料", description = "批量删除客户物料，支持多个客户对应多个物料的批量操作，删除前自动进行完整的业务校验，删除失败会返回失败信息。\n" +
            "批量操作保证事务一致性：要么全部成功，要么全部失败。\n" +
            "如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。\n" +
            "返回状态码说明：\n" +
            "1587: 客户物料不存在\n" +
            "5142: 传入的参数不能为空")
    @DeleteMapping("/material/batch/delete")
    public Result<CustomerMaterialBatchOperationResultVO> batchDeleteMaterials(@RequestBody @Valid CustomerMaterialBatchDeleteDTO dto) {
        if (CollectionUtils.isEmpty(dto.getMaterials())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            CustomerMaterialBatchOperationResultVO result = customerService.batchDeleteMaterials(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            CustomerMaterialBatchOperationResultVO result = e.getOperationResult(CustomerMaterialBatchOperationResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }


}
