package com.yelink.inner.listen.manager.impl;


import com.yelink.dfs.constant.ValueChainKafkaMessageConstants;
import com.yelink.dfs.entity.approve.config.ApproveRecordEntity;
import com.yelink.dfscommon.constant.dfs.DfsEventTypeEnum;
import com.yelink.dfscommon.entity.DfsStandardMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.listen.manager.ApproveMessageService;
import com.yelink.inner.listen.manager.ForwardMessageService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author shiqidi
 */
@Slf4j
@Service(ValueChainKafkaMessageConstants.WECHAT_MSG_SERVICE)
public class WeChatMsgServiceImpl implements ForwardMessageService {

    @Resource
    private Map<String, ApproveMessageService> strategyMap;

    @Async
    @Override
    public void dealMessage(DfsStandardMessageEntity dfsKafkaMessageEntity) {
        String messageType = dfsKafkaMessageEntity.getMessageType();
        // 审批申请结束通知
        if (DfsEventTypeEnum.WECHAT_APPROVAL_RESULT_MESSAGE.getTypeCode().equals(messageType)) {
            ApproveRecordEntity recordEntity = JacksonUtil.convertObject(dfsKafkaMessageEntity.getChangeAfterContent(), ApproveRecordEntity.class);
            //处理kafka消息
            ApproveMessageService messageService = strategyMap.get(recordEntity.getRootFullPathCode() + "MsgService");
            if (messageService != null) {
                messageService.dealApprove(recordEntity);
                return;
            }
            log.debug("未找到该消息类型的审批处理实现类，消息内容：{}", dfsKafkaMessageEntity.getChangeAfterContent());
        }
    }

}
