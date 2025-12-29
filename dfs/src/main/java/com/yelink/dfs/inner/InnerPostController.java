package com.yelink.dfs.inner;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.user.SysPostUserService;
import com.yelink.dfscommon.api.dfs.PostInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author xiong
 * @Date 2022/1/7 12:01
 */
@AllArgsConstructor
@RestController
public class InnerPostController extends BaseController implements PostInterface {

    private SysPostUserService sysPostUserService;

    @Override
    public ResponseData getPostNameMap(List<String> userNames) {
        return ResponseData.success(sysPostUserService.getPostNameMap(userNames));
    }
}
