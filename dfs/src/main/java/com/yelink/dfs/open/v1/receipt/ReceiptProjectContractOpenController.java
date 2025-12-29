package com.yelink.dfs.open.v1.receipt;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.receipt.dto.ReceiptProjectContractDTO;
import com.yelink.dfs.service.receipt.ReceiptProjectContractService;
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
 * @description: 项目合同单据关联
 * @author: wuzhipan
 * @time: 2023/11/09 16:37
 */
@Tag(name = "任务中心/V1/项目合同单据关联")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/dfs/receipt/project/contract")
public class ReceiptProjectContractOpenController extends BaseController {

    private ReceiptProjectContractService receiptProjectContractService;

    @PostMapping("/list")
    @Operation(summary = "查询单据与项目和合同的关系")
    public ResponseData openList(@RequestBody ReceiptProjectContractDTO params) {
        return success(receiptProjectContractService.openList(params));
    }

}
