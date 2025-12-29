package com.yelink.dfs.inner;

import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfscommon.api.dfs.CirculationNoticeInterface;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author sunwu
 * @Date 2022/9/1 19:15
 */
@AllArgsConstructor
@RestController
public class InnerCirculationNoticeController implements CirculationNoticeInterface {

    private InfoNoticeConfigService infoNoticeConfigService;

    @Override
    public ResponseData sendCirculationNotice(NoticeConfigBuilder noticeConfigBuilder) {
        infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
        return ResponseData.success();
    }
}
