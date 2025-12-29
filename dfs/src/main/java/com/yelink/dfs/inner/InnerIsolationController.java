package com.yelink.dfs.inner;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.order.IsolationService;
import com.yelink.dfscommon.api.dfs.IsolationInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author xiong
 * @Date 2022/1/7 12:01
 */
@AllArgsConstructor
@RestController
public class InnerIsolationController extends BaseController implements IsolationInterface {

    private IsolationService isolationService;

    @Override
    public ResponseData getIsolationDTO(String username) {
        return ResponseData.success(isolationService.getIsolationDTO(username));
    }
}
