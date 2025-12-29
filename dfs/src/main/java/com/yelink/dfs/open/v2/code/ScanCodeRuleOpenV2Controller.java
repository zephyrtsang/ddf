package com.yelink.dfs.open.v2.code;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.code.dto.ScanCodeRuleDTO;
import com.yelink.dfs.open.v2.code.dto.ScanCodeRuleQueryDTO;
import com.yelink.dfs.service.code.ScanCodeRuleService;
import com.yelink.dfscommon.dto.ScanCodeRuleGetDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author huangxiaocheng
 * @Description 扫码规则
 * @Date 2022/3/31 14:36
 */
@Tag(name = "标识中心/V2/解码规则接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/scan/code/rule")
public class ScanCodeRuleOpenV2Controller extends BaseController {

    private ScanCodeRuleService scanCodeRuleService;

    /**
     * 查询解码规则列表
     *
     * @return
     */
    @Operation(summary = "查询解码规则列表", description = "查询解码规则列表")
    @PostMapping("/list")
    public Result<PageResult<ScanCodeRuleDTO>> list(@RequestBody ScanCodeRuleQueryDTO dto) {
        return Result.success(scanCodeRuleService.list2(dto), ScanCodeRuleDTO.class);
    }

    /**
     * 查询解码规则详情
     *
     * @return
     */
    @Operation(summary = "查询解码规则详情", description = "查询解码规则详情")
    @PostMapping("/get")
    public Result<ScanCodeRuleDTO> get(@RequestBody @Validated ScanCodeRuleGetDTO scanCodeRuleGetDTO) {
        return Result.success(scanCodeRuleService.getByCode(scanCodeRuleGetDTO), ScanCodeRuleDTO.class);
    }

}
