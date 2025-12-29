package com.yelink.dfs.open.v1.common;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.common.dto.OperationLogInsertDTO;
import com.yelink.dfs.open.v1.common.dto.OperationLogPageDTO;
import com.yelink.dfs.service.common.OperationLogService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.entity.dfs.OperationLogEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;


/**
 * @Description: 操作日志对外接口
 * @Author: zengzhengfu
 * @Date: 2021/4/8
 */
@Tag(name = "配置中心/V1/操作日志接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/log")
public class OperationLogOpenController extends BaseController {

    private OperationLogService operationLogService;

    /**
     * 操作历史列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "操作历史列表", description = "操作历史列表")
    @PostMapping("/list")
    public Result<PageResult<OperationLogEntity>> termsList(@RequestBody OperationLogPageDTO dto) {
        Page<OperationLogEntity> page = operationLogService.logList(dto);
        return Result.success(page);
    }

    /**
     * 添加操作日志
     *
     * @return
     */
    @Operation(summary = "添加操作日志", description = "添加操作日志")
    @PostMapping("/add")
    public Result add(@RequestBody @Valid OperationLogInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        OperationLogEntity entity = JacksonUtil.convertObject(dto, OperationLogEntity.class);
        entity.setCreateTime(new Date());
        operationLogService.save(entity);
        return Result.success(entity.getId());
    }

    /**
     * 删除操作日志
     *
     * @return
     */
    @Operation(summary = "删除操作日志", description = "删除操作日志")
    @DeleteMapping("/delete")
    public Result deleteById(@RequestParam Integer operationLogId) {
        operationLogService.lambdaUpdate().eq(OperationLogEntity::getId, operationLogId).remove();
        return Result.success();
    }
}
