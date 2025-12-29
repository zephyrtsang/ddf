package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author xiong
 * @description: 调用dfs岗位模块统一接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface PostInterface {

    /**
     * 通过用户昵称模糊查询用户列表
     *
     * @param userNames
     * @return
     */
    @PostMapping(value = "/inner/post/user/map")
    ResponseData getPostNameMap(@RequestBody List<String> userNames);
}
