package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.Map;


/**
 * 消息通知实体
 *
 * @author xiong
 * @Date 2021/11/3 10:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DirectNoticeConfigBuilder {

    /**
     * 发送人员列表
     */
    private List<String> usernames;

    /**
     * 消息通知内容
     */
    private String message;

    /**
     * 需要跳转的appid
     */
    private String appId;

    /**
     * 跳转时需要传递的参数
     */
    private Map<String, String> urlParam;

    /**
     * 消息标题
     */
    private String contentTitle;
}
