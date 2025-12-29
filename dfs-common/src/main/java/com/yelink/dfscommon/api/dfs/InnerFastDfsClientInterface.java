package com.yelink.dfscommon.api.dfs;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author sunwu
 * @Date 2022/9/12 9:37
 */
@FeignClient(value = "dfs", path = "/api")
public interface InnerFastDfsClientInterface {
    /**
     * 获取文件
     *
     * @param url
     * @return
     */
    @PostMapping(value = "/inner/get/file")
    byte[] getFileByUrl(@RequestParam String url);

}
