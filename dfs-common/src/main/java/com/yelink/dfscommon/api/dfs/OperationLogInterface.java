package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.entity.dfs.OperationLogEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 操作日志对内接口，用于微服务异步处理的接口，需要记录日志
 * （因为异步处理，导致微服务使用AOP切面控制层无意义）
 *
 * @author sunwu
 * @Date 2022/9/1 20:50
 */
@FeignClient(value = "dfs", path = "/api")
public interface OperationLogInterface {

    /**
     * 保存操作日志
     *
     * @return
     */
    @RequestMapping("/inner/save/operation/log")
    ResponseData saveOperationLog(@RequestBody OperationLogEntity operationLogEntity);

    /**
     * 删除操作日志
     *
     * @param
     * @return
     */
    @RequestMapping("/inner/delete/operation/log")
    ResponseData deleteOperationLogById(@RequestParam Integer operationLogId);

}
