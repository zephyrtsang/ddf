package com.yelink.dfs.entity.alarm.dto;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class AlarmNotificationSelectDTO extends BasePageDTO {

    @Schema(description = "告警类型编码")
    private String alarmClassifyCode;

}
