package com.yelink.dfs.controller.common.config;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.common.config.OrderPushDownIdentifierService;
import com.yelink.dfscommon.dto.common.config.PushDownFullPathCodeDTO;
import com.yelink.dfscommon.dto.dfs.PushDownIdentifierTreeDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 单据下推标识管理控制器
 *
 * @author makejava
 */
@Tag(name = "单据下推标识管理")
@RestController
@AllArgsConstructor
@RequestMapping("/config/push/down/identifier")
public class OrderPushDownIdentifierController extends BaseController {

    private final OrderPushDownIdentifierService orderPushDownIdentifierService;

    /**
     * 获取下推标识树形结构
     */
    @Operation(summary = "获取下推标识树形结构")
    @PostMapping("/tree")
    public ResponseData getTree(@RequestBody PushDownFullPathCodeDTO dto) {
        List<PushDownIdentifierTreeDTO> tree = orderPushDownIdentifierService.getPushDownIdentifierTree(dto);
        return success(tree);
    }

}
