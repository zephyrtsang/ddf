package com.yelink.dfs.open.v2.model;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.model.dto.*;
import com.yelink.dfs.open.v2.model.vo.ModelBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.ModelDetailVO;
import com.yelink.dfs.open.v2.model.vo.ModelListVO;
import com.yelink.dfs.open.v2.model.vo.ModelSyncResultVO;
import com.yelink.dfs.service.model.ModelService;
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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
@Tag(name = "工作中心/V2/工位模型接口")
@Slf4j
@RestController
@RequestMapping("/v2/open/model")
@AllArgsConstructor
@Validated
public class ModelOpenV2Controller extends BaseController {

    private ModelService modelService;

    /**
     * 批量新增工位模型类型
     *
     * @return
     */
    @Operation(summary = "批量新增工位模型类型", description = """
            可新增设备类型、制造单元类型
            DFS.MODEL.0001: 系统中存在相同的制造单元类型名称
            DFS.MODEL.0002: 系统中存在相同的设备类型名称
            DFS.MODEL.0003: 系统中不存在该父级编码
            DFS.MODEL.0004: 存在不属于系统的类型
            DFS.MODEL.0005: 新增存在重复编码
            DFS.MODEL.0006: 编码已存在""")
    @PostMapping(value = "/batch/add")
    public Result<Void> batchAddModel(@RequestBody @Valid ModelInsertDTO dto) {
        modelService.batchAddModel(dto.getModels());
        return Result.success();
    }

    /**
     * 批量修改工位模型类型
     *
     * @return
     */
    @Operation(summary = "批量修改工位模型类型", description = "可修改设备类型、制造单元类型\n" +
            "DFS.MODEL.0004: 存在不属于系统的类型")
    @PostMapping(value = "/batch/update")
    public Result<Void> batchUpdateModel(@RequestBody @Valid ModelUpdateDTO dto) {
        modelService.batchUpdateModel(dto.getModels());
        return Result.success();
    }

    /**
     * 分页查询工位模型类型
     * @return
     */
    @Operation(summary = "分页查询工位模型类型", description = "支持过滤条件，自选条件是否显示子节点")
    @PostMapping(value = "/list")
    public Result<PageResult<ModelListVO>> listModels(@RequestBody @Valid ModelListQueryDTO dto) {
        Page<ModelListVO> modelListVO = modelService.listModels(dto);
        return Result.success(modelListVO);
    }

    /**
     * 获取工位模型详情
     * @return
     */
    @Operation(summary = "获取工位模型详情", description = "根据模型类型和名称查询详情")
    @PostMapping(value = "/detail")
    public Result<ModelDetailVO> getModelDetail(@RequestBody @Valid ModelDetailQueryDTO dto) {
        return Result.success(modelService.getModelDetail(dto));
    }
    /**
     * 批量删除工位模型类型
     */
    @Operation(summary = "批量删除工位模型", description = "删除工位模型，支持级联删除子节点")
    @DeleteMapping("/batch/delete")
    public Result<ModelBatchDeleteResultVO> batchDelete(@RequestBody @Valid ModelBatchDeleteDTO dto) {
        try {
            ModelBatchDeleteResultVO result = modelService.batchDeleteModels(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            ModelBatchDeleteResultVO result = e.getOperationResult(ModelBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }


    /**
     * 同步工位模型类型
     */
    @Operation(summary = "同步工位模型类型", description = "根据模型编码自动判断新增或更新操作")
    @PostMapping("/upsert")
    public Result<ModelSyncResultVO> syncModels(@RequestBody @Valid ModelSyncDTO dto) {

        if (CollectionUtils.isEmpty(dto.getModels())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        ModelSyncResultVO result = modelService.syncModels(dto);
        return Result.success(result);
    }

}


















































