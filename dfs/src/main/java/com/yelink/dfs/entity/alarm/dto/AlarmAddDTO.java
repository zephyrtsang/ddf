package com.yelink.dfs.entity.alarm.dto;

import com.yelink.dfscommon.dto.AppMessageDataV2DTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

import java.util.List;
import java.util.Map;

/**
 * 告警新增
 * @author idea
 */
@Data
@ToString
public class AlarmAddDTO {

    @NotNull
    @Schema(description = "告警定义id", requiredMode = Schema.RequiredMode.REQUIRED)
    private String alarmDefinitionCode;

    @Schema(description = "告警级别,777:轻微告警, 888:一般告警, 999:严重告警， 不填取告警定义的级别")
    private String alarmLevel;


    @Schema(description = "设备id")
    private Integer deviceId;

    @Schema(description = "自定义的告警明细")
    private List<AlarmDetailDTO> details;

    @Schema(description = "告警服务号的id,过期, 推荐使用businessPrincipal")
    private String applicationId;

    @Schema(description = "告警服务号的url参数过期, 推荐使用businessPrincipal")
    private Map<String, String> urlParam;

    /**
     * 消息的业务主体
     * <p>不填则按服务号对应的小程序为主体</p>
     */
    @Schema(description = "消息的业务主体，不填则默认告警列表")
    private AppMessageDataV2DTO businessPrincipal ;

    /**
     * 下方用于跳转其他小程序的链接
     */
    @Schema(description = "下方用于跳转其他小程序的链接")
    private List<AppMessageDataV2DTO> apps ;

    /**
     * 下方是否隐藏默认app跳转（告警处理、告警列表）
     */
    @Schema(description = "下方是否隐藏默认app跳转（告警处理、告警列表）")
    private Boolean hideDefaultApps ;
}
