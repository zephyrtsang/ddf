package com.yelink.dfs.entity.alarm.dto;

import com.yelink.dfs.constant.target.TargetAlarmLevelEnum;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2021/11/2 20:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmLevelTimeDTO {
    @Schema(description = "等级")
    @OpLogField(name = "等级", enumClass = TargetAlarmLevelEnum.class)
    private Integer level;
    @Schema(description = "等级名称")
    private String levelName;
    @Schema(description = "下一个等级名称")
    private String nextLevelName;
    @Schema(description = "时间")
    private Integer time;
    /**
     * 给前端用于标识修改行用的
     */
    @Schema(description = "是否标识修改行")
    private Boolean editFlag;
}
