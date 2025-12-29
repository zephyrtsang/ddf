package com.yelink.dfs.inner;

import com.yelink.dfs.entity.approve.config.ApproveConfigEntity;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfscommon.api.dfs.ApproveConfigInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author sunwu
 * @Date 2022/8/31 16:51
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerApproveConfigController implements ApproveConfigInterface {
    @Resource
    private ApproveConfigService approveConfigService;


    @Override
    public ResponseData getConfigByCode(String approveModuleCode) {
        Boolean enable = approveConfigService.getConfigByCode(approveModuleCode);
        return ResponseData.success(enable);
    }

    @Override
    public ResponseData getApproveConfigByCode(String approveModuleCode) {
        ApproveConfigEntity approveConfig = approveConfigService.selectByCode(approveModuleCode);
        return ResponseData.success(approveConfig);
    }
}
