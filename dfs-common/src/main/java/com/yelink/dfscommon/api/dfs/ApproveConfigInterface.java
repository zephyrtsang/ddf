package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author sunwu
 * @Date 2022/8/31 16:50
 */
@FeignClient(value = "dfs", path = "/api")
public interface ApproveConfigInterface {
    /**
     * 是否开启审批功能
     *
     * @param approveModuleCode 需要审批的单据/模块枚举code
     * @return
     */
    @GetMapping("/inner/enable/approve")
    ResponseData getConfigByCode(@RequestParam String approveModuleCode);

    /**
     * 查询审批配置
     *
     * @param approveModuleCode 需要审批的单据/模块枚举code
     * @return
     */
    @GetMapping("/inner/get/approve/config")
    ResponseData getApproveConfigByCode(@RequestParam String approveModuleCode);


}
