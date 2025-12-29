package com.yelink.dfs.entity.alarm.dto;

import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @Date 2022/4/22 10:12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmDefinitionBatchUpdateDTO {

    @NotEmpty
    private List<AlarmDefinitionEntity> list;
    /**
     * 告警类型id
     */
    @Schema(description = "告警类型id")
    private Integer alarmClassifyId;

}
