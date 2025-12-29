package com.yelink.dfs.open.v1.craft;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.craft.vo.ProcedureMaterialSelectDTO;
import com.yelink.dfs.service.product.ProcedureMaterialService;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "工艺中心/V1/工艺工序物料接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/procedure/material")
public class ProcedureMaterialOpenController extends BaseController {
    private ProcedureMaterialService procedureMaterialService;

    /**
     * 获取工艺工序物料列表
     */
    @Operation(summary = "获取工艺工序物料列表", description = "获取工艺工序物料列表")
    @PostMapping("/list")
    public ResponseData getList(@RequestBody ProcedureMaterialSelectDTO selectDTO) {
        return ResponseData.success(procedureMaterialService.getList(selectDTO));
    }

}
