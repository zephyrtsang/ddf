package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @author sunwu
 * @Date 2022/9/1 19:14
 */
@FeignClient(value = "dfs", path = "/api")
public interface CirculationNoticeInterface {

    /**
     * 获取配置并发送消息
     *
     * @param noticeConfigBuilder 流转通知
     * @return
     */
    @RequestMapping("/inner/circulation/notice")
    ResponseData sendCirculationNotice(@RequestBody NoticeConfigBuilder noticeConfigBuilder);

}
