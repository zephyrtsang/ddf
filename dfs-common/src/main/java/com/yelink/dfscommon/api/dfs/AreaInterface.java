package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @author sunwu
 * @Date 2022/9/1 19:14
 */
@FeignClient(value = "dfs", path = "/api")
public interface AreaInterface {

    /**
     * 获取厂区信息
     *
     * @param
     * @return
     */
    @RequestMapping("/inner/area/list")
    ResponseData getList();

}
