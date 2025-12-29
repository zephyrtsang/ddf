package com.yelink.dfs.open.v2.code;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.code.CodeResolverRuleEntity;
import com.yelink.dfs.open.v2.code.dto.CodeResolverRuleQueryDTO;
import com.yelink.dfs.open.v2.code.vo.CodeResolverRuleVO;
import com.yelink.dfs.service.code.CodeResolverRuleService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author huangxiaocheng
 * @Description 扫码规则
 * @Date 2022/3/31 14:36
 */
@Slf4j
@RestController
@AllArgsConstructor
@Tag(name = "标识中心/V2/扫码规则接口")
@RequestMapping("/v2/open/code/resolver/rule")
public class CodeResolverRuleOpenV2Controller extends BaseController {

    private CodeResolverRuleService codeResolverRuleService;

    /**
     * 查询扫码规则列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询扫码规则列表", description = "查询扫码规则列表")
    @PostMapping("/list")
    public Result<PageResult<CodeResolverRuleVO>> list(@RequestBody CodeResolverRuleQueryDTO dto) {
        Page<CodeResolverRuleEntity> page = codeResolverRuleService.getList(dto);
        return Result.success(page, CodeResolverRuleVO.class);
    }

}
