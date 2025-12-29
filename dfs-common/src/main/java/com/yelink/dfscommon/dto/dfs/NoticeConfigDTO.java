package com.yelink.dfscommon.dto.dfs;

import com.yelink.dfscommon.dto.AppMessageDataV2DTO;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "消息通知实体")
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NoticeConfigDTO {

    /**
     * 消息通知名称
     */
    @Schema(description = "消息通知名称")
    private String infoNoticeName;

    /**
     * 通知内容
     */
    @Schema(description = "通知内容")
    private String noticeContent;

    /**
     * 通知类型
     */
    @Schema(description = "通知类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String noticeType;

    /**
     * 消息发送人员
     */
    @Schema(description = "消息发送人员")
    private String sendUsername;

    /**
     * 消息通知人员
     */
    @Schema(description = "消息通知人员")
    private List<String> usernames;

    /**
     * 发送服务号的appid，精制id
     */
    @Schema(description = "发送服务号的appid，精制id")
    private String appId;

    /**
     * 发送服务号的applicationId，dfs权限ID
     */
    @Schema(description = "发送服务号的appid，dfs权限ID")
    private String applicationId;

    /**
     * 跳转时需要传递的参数
     */
    @Schema(description = "跳转时需要传递的参数")
    private Map<String, String> urlParam;

    /**
     * 单据对象
     */
    @Schema(description = "单据对象", requiredMode = Schema.RequiredMode.REQUIRED)
    private Object orderObject;

    /**
     * 下方用于跳转其他小程序的链接
     */
    @Schema(description = "下方用于跳转其他小程序的链接")
    private List<AppMessageDataV2DTO> apps;
}
