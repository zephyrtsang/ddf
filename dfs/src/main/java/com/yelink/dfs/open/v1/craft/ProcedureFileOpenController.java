package com.yelink.dfs.open.v1.craft;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.craft.vo.ProcedureFileSelectDTO;
import com.yelink.dfs.service.product.ProcedureFileService;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author yangyang
 * @Date 2022/5/6 11:43
 */
@Tag(name = "工艺中心/V1/工艺工序附件配置接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/procedure/file")
public class ProcedureFileOpenController extends BaseController {


    private ProcedureFileService procedureFileService;

    /**
     * 获取工艺工序附件列表
     *
     * @return
     */
    @Operation(summary = "获取工艺工序附件列表", description = "获取工艺工序附件列表")
    @PostMapping("/list")
    public ResponseData getList(@RequestBody ProcedureFileSelectDTO selectDTO) {
        return ResponseData.success(procedureFileService.getList(selectDTO));
    }

}
