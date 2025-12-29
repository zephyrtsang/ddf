package com.yelink.dfscommon.api.dfs;


import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Description:
 * @Author: zhengfu
 * @Date: 2020/6/11
 */
@FeignClient(value = "dfs", path = "/api")
public interface FastDfsClientInterface {

    /**
     * 上传文件
     *
     * @param file
     * @param imageCode
     * @return
     */
    @PostMapping(value = "/resource/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseData upload(@RequestPart(value = "file") MultipartFile file,
                        @RequestParam(value = "imageCode", required = false) String imageCode);

}
