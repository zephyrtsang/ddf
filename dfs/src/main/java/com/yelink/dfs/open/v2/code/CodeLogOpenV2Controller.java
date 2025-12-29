package com.yelink.dfs.open.v2.code;


import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.code.dto.CodeLogInsertDTO;
import com.yelink.dfs.open.v2.code.dto.CodeLogDeleteDTO;
import com.yelink.dfs.service.code.CodeLogService;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeLogEntity;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


/**
 * @Description: 条码日志接口
 * @Author: zengzhengfu
 * @Date: 2021/4/8
 */
@Tag(name = "标识中心/V2/条码日志接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/code/log")
public class CodeLogOpenV2Controller extends BaseController {

    private CodeLogService codeLogService;

    /**
     * 添加条码日志
     *
     * @return
     */
    @Operation(summary = "添加条码日志", description = "添加条码日志")
    @PostMapping("/batch/add")
    public Result<List<Integer>> batchAdd(@RequestBody @Valid List<CodeLogInsertDTO> dtos) {
        List<CodeLogEntity> list = JacksonUtil.convertArray(dtos, CodeLogEntity.class);
        for (CodeLogEntity entity : list) {
            entity.setCreateTime(new Date());
        }
        codeLogService.saveBatch(list);
        return Result.success(list.stream().map(CodeLogEntity::getId).collect(Collectors.toList()));
    }

    /**
     * 删除条码日志
     *
     * @return
     */
    @Operation(summary = "删除条码日志", description = "删除条码日志")
    @DeleteMapping("/log/delete")
    public Result deleteById(@RequestBody CodeLogDeleteDTO dto) {
        codeLogService.removeByIds(dto.getIds());
        return Result.success();
    }

}
