package com.yelink.dfs.inner;

import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.notice.ManualNoticeService;
import com.yelink.dfscommon.api.dfs.NoticeInterface;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author sunwu
 * @Date 2022/8/31 19:57
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerNoticeController implements NoticeInterface {
    private InfoNoticeConfigService infoNoticeConfigService;
    private ManualNoticeService manualNoticeService;

    /**
     * 发送消息通知
     *
     * @param noticeConfigBuilder 消息对象
     */
    @Override
    public ResponseData sendCirculationNotice(NoticeConfigBuilder noticeConfigBuilder) {
         infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
         return ResponseData.success();
    }

    /**
     * 发送消息通知（手动推送）
     *
     * @param noticeType 消息通知类型
     * @param message 消息
     */
    @Override
    public ResponseData callBynoticeType(String noticeType, String message) {
        manualNoticeService.callBynoticeType(noticeType, message);
        return ResponseData.success();
    }
}
