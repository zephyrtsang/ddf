package com.yelink.dfs.service.notice;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.notice.InfoNoticeContactEntity;

import java.util.List;


/**
 * Service
 *
 * @author
 * @Date 2021-08-18 16:12
 */
public interface InfoNoticeContactService extends IService<InfoNoticeContactEntity> {

    /**
     * 删除联系人
     *
     * @param configId
     */
    void removeByConfigId(Integer configId);

    /**
     * 新增消息接收人员
     *
     * @param configId
     * @param receiveContacts
     */
    void addContacts(Integer configId, List<InfoNoticeContactEntity> receiveContacts);

    /**
     * 新增消息发送人员
     *
     * @param configId
     * @param sendContacts
     */
    void addSendContacts(Integer configId, List<InfoNoticeContactEntity> sendContacts);

    /**
     * 获取消息接收人员
     *
     * @param configIds
     * @return
     */
    List<InfoNoticeContactEntity> getReceiveContacts(List<Integer> configIds);

    /**
     * 获取消息发送人员
     *
     * @param configIds
     * @return
     */
    List<InfoNoticeContactEntity> getSendContacts(List<Integer> configIds);

    /**
     * 获取通知联系人列表
     *
     * @param configIds 配置ids
     * @return
     */
    List<String> getListByConfigIds(List<Integer> configIds);

}
