package com.yelink.dfs.service.notice;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.notice.InfoNoticeRecordEntity;
import com.yelink.dfs.entity.notice.InfoNoticeConfigEntity;


/**
 * Service
 *
 * @author
 * @Date 2021-08-18 16:12
 */
public interface InfoNoticeRecordService extends IService<InfoNoticeRecordEntity> {

    /**
     * 判断是否允许发送消息
     * 如果`是否重复通知`为否，存在重复数据则不通知，不存在则只通知一次
     * 如果`是否重复通知`为是，需要判断最大重发次数是否满足条件
     *
     * @param configEntity 消息通知配置
     * @param noticeDesc   推送消息
     * @return
     */
    Boolean isSendMsg(InfoNoticeConfigEntity configEntity, String noticeDesc);

    /**
     * 插入或者更新到消息通知表
     *
     * @param noticeType 消息通知类型
     * @param noticeDesc 推送消息
     * @return
     */
    void insertOrUpdateInfoRecord(String noticeType, String noticeDesc);

}
