package com.yelink.dfscommon.dto;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AppMessageV2DTO {
    
    /**
     * 服务号账号(appId)
     * <p>必填</p>
     */
    private String serviceNumId;

    /**
     * 消息标题
     * <p>必填</p>
     */
    private String contentTitle;

    /**
     * 重点信息
     */
    private String keyMessage;

    /**
     * 消息内容
     */
    private List<ContentInfo> description;


    /**
     * 1表示指定用户接收，2表示指定角色，3表示默认有权限看到跳转的小程序都能收到消息
     * <p>必填</p>
     */
    private Integer mode;

    /**
     * 接收消息的username集合，当mode字段的值为1时请传该字段
     */
    private List<String> userIds;


    /**
     * 接收消息的角色集合，当mode字段的值为2时请传该字段
     */
    private List<String> roleNames;

    /**
     * 消息的业务主体
     * <p>不填则按服务号对应的小程序为主体</p>
     */
    private AppMessageDataV2DTO businessPrincipal ;

    /**
     * 下方用于跳转其他小程序的链接
     */
    private List<AppMessageDataV2DTO> apps ;

    public Integer getMode() {
        return Optional.ofNullable(mode).orElse(1);
    }


    public static List<ContentInfo> buildDescription(Map<String, Object> desc) {
        return desc.entrySet().stream().map(entry ->
                ContentInfo.builder()
                    .label(entry.getKey())
                    .description(JacksonUtil.toJSONStringIfNull(entry.getValue()))
                    .build()
        ).collect(Collectors.toList());
    }

    public String buildMsg() {
        Map<Object, Object> msgMap = new LinkedHashMap<>();
        msgMap.put("消息标题", contentTitle);
        if(StrUtil.isNotBlank(keyMessage)) {
            msgMap.put("重点信息", contentTitle);
        }
        if(CollUtil.isEmpty(description)) {
            for (ContentInfo contentInfo : description) {
                msgMap.put(contentInfo.getLabel(), contentInfo.getDescription());
            }
        }
        return  msgMap.entrySet().stream().map(e -> e.getKey() + ":  " + e.getValue()).collect(Collectors.joining(";\n"));
    }

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ContentInfo {
        /**
         * 展示内容
         */
        private String description;
        /**
         * 展示标题
         */
        private String label;

        public String getLabel() {
            if(label == null) {
                return null;
            }
            if(label.endsWith(Constant.CN_COLON) || label.endsWith(Constant.COLON)) {
                return label;
            }
            return label + Constant.CN_COLON;
        }
    }


}


