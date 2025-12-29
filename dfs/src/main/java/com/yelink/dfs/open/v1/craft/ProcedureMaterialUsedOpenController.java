package com.yelink.dfs.open.v1.craft;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.craft.vo.ProcedureMaterialSelectDTO;
import com.yelink.dfs.service.product.ProcedureMaterialUsedService;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "工艺中心/V1/工艺工序用料配置接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/procedure/material/used")
public class ProcedureMaterialUsedOpenController extends BaseController {


    private ProcedureMaterialUsedService procedureMaterialUsedService;

    /**
     * 获取工艺工序用料列表
     */
    @Operation(summary = "获取工艺工序用料列表", description = "获取工艺工序用料列表")
    @PostMapping("/list")
    public ResponseData getList(@RequestBody ProcedureMaterialSelectDTO selectDTO) {
        return ResponseData.success(procedureMaterialUsedService.getList(selectDTO));
    }

}
