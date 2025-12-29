package com.yelink.dfs.entity.task.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.task.TaskLogOperateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.Optional;


/**
 * 任务VO
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskLogVO {

    @Schema(description = "id")
    private Integer id;

    /**
     * 任务id
     */
    @Schema(description = "任务id")
    private Integer taskId;

    /**
     * 操作类型
     */
    @Schema(description = "操作类型")
    private TaskLogOperateEnum operateType;
    public String getOperateTypeName() {
        return Optional.ofNullable(operateType).map(TaskLogOperateEnum::getName).orElse(null);
    }

    /**
     * 操作明细
     */
    @Schema(description = "操作明细")
    private String detail;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    private String operator;
    @Schema(description = "操作人昵称")
    private String operatorName;


    /**
     * 操作时间
     */
    @Schema(description = "操作时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date operateTime;


}
