package com.yelink.dfs.service.notice;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.alarm.dto.UserVo;
import com.yelink.dfs.entity.notice.InfoNoticeConfigEntity;
import com.yelink.dfs.entity.notice.NoticeLevelRelationConfigEntity;
import com.yelink.dfs.open.v1.notice.dto.InfoNoticeConfigInsertDTO;
import com.yelink.dfscommon.dto.AppMessageV2DTO;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.entity.CommonType;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author
 * @Date 2021-08-18 16:12
 */
public interface InfoNoticeConfigService extends IService<InfoNoticeConfigEntity> {


    /**
     * 获取列表
     *
     * @param current
     * @param size
     * @param noticeType 消息通知类型
     * @return
     */
    Page<InfoNoticeConfigEntity> getList(Integer current, Integer size, String noticeType, Integer state);

    /**
     * 获取消息配置
     * @param noticeTypeList
     * @return
     */
    List<InfoNoticeConfigEntity> getListByNoticeType(List<String> noticeTypeList);

    /**
     * 新增通知配置
     *
     * @param entity
     * @return
     */
    void addConfig(InfoNoticeConfigEntity entity);

    /**
     * 修改配置
     *
     * @param entity
     */
    void updateConfig(InfoNoticeConfigEntity entity);

    /**
     * 获取详情
     *
     * @param id
     * @return
     */
    InfoNoticeConfigEntity getDetail(Integer id);

    /**
     * 删除
     *
     * @param id
     */
    void removeConfigById(Integer id);

    /**
     * 获取用户列表
     *
     * @return
     */
    List<UserVo> getUserList();

    /**
     * 发送消息通知消息
     *
     * @param builder
     */
    void sendInfoNotice(NoticeConfigBuilder builder);

    /**
     * 发送消息通知消息
     *
     * @param builder
     */
    void sendInfoNoticeAppointUsernam(NoticeConfigBuilder builder, List<String> userNames);

    /**
     * 发送工位机消息
     *
     * @param builder 入参
     */
    void sendLocationMachineNotice(NoticeConfigBuilder builder);

    /**
     * 发送消息
     *
     * @param usernames 用户名列表
     * @param message   消息内容
     */
    void sendMessage(List<String> usernames, String message, String noticeType, String contentTitle);

    /**
     * 发送消息
     * @param usernames 用户名列表
     * @param message   消息内容
     * @param appId 精制小程序id
     * @param urlParam url的拼接参数
     */
    void sendMessage(List<String> usernames, String message, String appId, Map<String, String> urlParam, String contentTitle);

    /**
     * 发送精制消息v2
     * @param dto 入参
     */
    void sendMessageV2(AppMessageV2DTO dto);

    /**
     * 获取消息通知层级树
     *
     * @return
     */
    List<NoticeLevelRelationConfigEntity> getLevelTree();

    /**
     * 获取占位符列表
     *
     * @param noticeType 消息通知类型
     * @return
     */
    List<CommonType> getPlaceholders(String noticeType);

    /**
     * 获取第三方占位符列表
     *
     * @param noticeType 消息通知类型
     * @return
     */
    List<CommonType> getThirdPartyPlaceholders(String noticeType);

    /**
     * 消息通知配置导出（每种类型对应一个sheet页）
     *
     * @param
     * @return
     */
    void exportNoticeConfig(HttpServletResponse response);


    void addConfigOpen(InfoNoticeConfigInsertDTO dto);
}
