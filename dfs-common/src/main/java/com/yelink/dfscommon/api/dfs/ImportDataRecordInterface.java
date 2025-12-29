package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.entity.dfs.LogDataDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author sunwu
 * @Date 2022/9/6 17:26
 */
@FeignClient(value = "dfs", path = "/api")
public interface ImportDataRecordInterface {

    /**
     * 导入日志数据写入到fastdfs中并返回地址
     *
     * @param logDataDTO
     * @return
     */
    @PostMapping("/inner/write/log/message")
    ResponseData writeLogData(@RequestBody LogDataDTO logDataDTO);


    /**
     * 导入日志数据写入到fastdfs中并返回地址
     * @param message
     * @param username
     * @param importFileName
     * @param importType
     * @param successNumber
     * @param failNumber
     * @return
     */
    @Deprecated
    @PostMapping("/inner/write/log/data")
    ResponseData writeLogData(@RequestParam String message,
                              @RequestParam String username,
                              @RequestParam String importFileName,
                              @RequestParam String importType,
                              @RequestParam Integer successNumber,
                              @RequestParam Integer failNumber);

    /**
     * 导入日志数据写入到fastdfs中并返回地址
     *
     * @param logDataDTO
     * @return
     */
    @PostMapping("/inner/write/log/url")
    ResponseData writeLogDataByUrl(@RequestBody LogDataDTO logDataDTO);


    /**
     * 导入日志数据写入到fastdfs中并返回地址
     * @param url
     * @param username
     * @param importFileName
     * @param importType
     * @param successNumber
     * @param failNumber
     * @return
     */
    @Deprecated
    @PostMapping("/inner/write/log/data/url")
    ResponseData writeLogDataByUrl(@RequestParam String url,
                                   @RequestParam String username,
                                   @RequestParam String importFileName,
                                   @RequestParam String importType,
                                   @RequestParam Integer successNumber,
                                   @RequestParam Integer failNumber);
}
