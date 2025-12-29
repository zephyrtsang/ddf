package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @description: 消息通知
 * @author: shuang
 * @time: 2022/4/13
 */
@FeignClient(value = "dfs", path = "/api")
public interface NoticeInterface {

    /**
     * 发送消息通知
     *
     * @param noticeConfigBuilder 消息对象
     */
    @RequestMapping("/inner/notice/send")
    ResponseData sendCirculationNotice(@RequestBody NoticeConfigBuilder noticeConfigBuilder);

    /**
     * 发送消息通知（手动推送）
     *
     * @param noticeType 消息通知类型
     * @param message 消息
     */
    @RequestMapping("/inner/manual/notice/call/notice/type")
    ResponseData callBynoticeType(@RequestParam(value = "noticeType") String noticeType,
                                  @RequestParam(value = "message", required = false) String message);
}
