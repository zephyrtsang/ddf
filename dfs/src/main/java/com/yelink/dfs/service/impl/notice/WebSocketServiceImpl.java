package com.yelink.dfs.service.impl.notice;

import com.yelink.dfs.entity.notice.NoticeEntity;
import com.yelink.dfs.mapper.notice.NoticeRecordMapper;
import com.yelink.dfs.service.notice.WebSocketService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @description: webSocket实现类
 * @author: zengfu
 * @create: 2020-06-16 10:19
 **/
@Slf4j
@Service
@AllArgsConstructor
public class WebSocketServiceImpl implements WebSocketService {


    private NoticeRecordMapper noticeRecordMapper;

    @Override
    public void sendMsg(NoticeEntity noticeEntity) {
        //TODO 暂未使用到
//        NoticeRecordEntity noticeRecordEntity = NoticeRecordEntity.builder()
//                .username(noticeEntity.getUsername())
//                .accessAccount(noticeEntity.getAccessAccount())
//                .content(noticeEntity.getMsgContent())
//                .type(NoticeConstant.PUP_NOTICE_TYPE).build();
//        CopyOnWriteArraySet<SocketLaboratoryReportEndPoint> webSocketSet = SocketLaboratoryReportEndPoint.getWebSocketSet();
//        if (webSocketSet.isEmpty()) {
//            log.error("无任何连接");
//            return;
//        }
//        for (SocketLaboratoryReportEndPoint item : webSocketSet) {
//            if (noticeEntity.getUsername().equals(item.getUsername())) {
//                try {
//                    item.sendMessage(noticeEntity.getMsgContent());
//                    noticeRecordEntity.setResult("OK");
//                } catch (IOException e) {
//                    log.error("username:" + item.getUsername() + "发送消息异常", e);
//                    noticeRecordEntity.setResult("FAIL");
//                }
//                noticeRecordMapper.insert(noticeRecordEntity);
//            }
//        }

    }

}
