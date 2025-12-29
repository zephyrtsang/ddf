package com.yelink.dfs.inner;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.common.OperationLogService;
import com.yelink.dfscommon.api.dfs.OperationLogInterface;
import com.yelink.dfscommon.entity.dfs.OperationLogEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description: 调用操作日志dfs统一接口
 * @Author: SQ
 * @Date: 2022/4/15 14:33
 * @Version:1.0
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerOperationLogController extends BaseController implements OperationLogInterface {

    private OperationLogService operationLogService;

    @Override
    public ResponseData saveOperationLog(OperationLogEntity operationLogEntity) {
        operationLogService.save(operationLogEntity);
        return ResponseData.success(operationLogEntity.getId());
    }

    @Override
    public ResponseData deleteOperationLogById(Integer operationLogId) {
        operationLogService.lambdaUpdate().eq(OperationLogEntity::getId, operationLogId).remove();
        return ResponseData.success();
    }
}
