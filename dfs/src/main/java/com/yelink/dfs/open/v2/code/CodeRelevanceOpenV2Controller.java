package com.yelink.dfs.open.v2.code;


import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.code.dto.CodeRelevanceViewSelectDTO;
import com.yelink.dfs.open.v2.code.dto.CodeDTO;
import com.yelink.dfs.open.v2.code.dto.CodeRelevanceV2DTO;
import com.yelink.dfs.open.v2.code.vo.CodeRelevanceViewVO;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeRelevanceEntity;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 * @Description: 条码日志接口
 * @Author: zengzhengfu
 * @Date: 2021/4/8
 */
@Tag(name = "标识中心/V2/条码关联接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/code/relevance")
public class CodeRelevanceOpenV2Controller extends BaseController {

    private ProductFlowCodeService productFlowCodeService;

    /**
     * 批量增加条码关联关系
     *
     * @return
     */
    @Operation(summary = "批量增加条码关联关系", description = "批量增加条码关联关系")
    @PostMapping("/batch/add")
    public Result batchAdd(@RequestBody List<CodeRelevanceV2DTO> dtos) {
        productFlowCodeService.relevanceCodes(dtos);
        return Result.success();
    }

    /**
     * 批量删除条码关联关系
     *
     * @return
     */
    @Operation(summary = "批量删除条码关联关系", description = "批量删除条码关联关系")
    @DeleteMapping("/batch/delete")
    public Result batchDelete(@RequestBody List<CodeRelevanceV2DTO> dtos) {
        productFlowCodeService.removeRelevances(dtos);
        return Result.success();
    }

    /**
     * 根据条码删除所有条码关联
     *
     * @return
     */
    @Operation(summary = "根据条码删除所有条码关联", description = "根据条码删除所有条码关联")
    @DeleteMapping("/delete/by/code")
    public Result removeAllRelevance(@RequestBody CodeDTO dto) {
        productFlowCodeService.removeAllRelevance(CodeRelevanceEntity.builder().code(dto.getCode()).build());
        return Result.success();
    }

    /**
     * 条码关联树
     * @param dto
     * @return
     */
    @Operation(summary = "条码关联树", description = "条码关联树")
    @PostMapping("/tree")
    public Result<List<CodeRelevanceViewVO>> tree(@RequestBody @Validated CodeRelevanceViewSelectDTO dto) {
        return Result.success(productFlowCodeService.codeRelevanceView(dto), CodeRelevanceViewVO.class);
    }

}
