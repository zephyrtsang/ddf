package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Chensn
 * @Date 2021-08-25 22:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AppMessageDTO implements Serializable {
    private static final long serialVersionUID = 1L;


    /**
     * 不需要传送此参数，精制后端自己添加
     */
    private Long organizationId;
    
    /**
     * 服务号账号(appId)
     */
    private String serviceNumId;

    /**
     * 小程序对应的路由
     */
    private String data;
    
    /**
     * 接收消息的账号
     */
    private List<String> userIds;

    /**
     * 消息内容
     */
    //private String msg;

    /**
     * 消息标题
     */
    private String contentTitle;

    public String getContentTitle() {
        if (StringUtils.isBlank(contentTitle)) {
            return "新消息通知";
        }
        return contentTitle;
    }

    /**
     * 消息内容
     */
    private List<ContentInfo> description;

    /**
     * 1表示指定用户接收，2表示指定角色，3表示默认有权限看到跳转的小程序都能收到消息
     */
    private Integer mode;

    public Integer getMode() {
        if (mode == null) {
            return 1;
        }
        return mode;
    }

    public static List<ContentInfo> getDescriptionByMsg(String msg) {
        List<ContentInfo> list = new ArrayList<>();
        ContentInfo contentInfo = new ContentInfo();
        contentInfo.setDescription(msg);
        contentInfo.setLabel("内容：");
        list.add(contentInfo);
        return list;
    }

    @Data
    public static class ContentInfo {
        /**
         * 展示内容
         */
        private String description;
        /**
         * 展示标题
         */
        private String label;
    }

}


