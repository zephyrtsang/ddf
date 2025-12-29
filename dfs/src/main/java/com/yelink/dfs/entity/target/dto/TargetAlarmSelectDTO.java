package com.yelink.dfs.entity.target.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 指标告警查询
 * @author shiqidi
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TargetAlarmSelectDTO {


    /**
     * 编码
     */
    @NotEmpty
    private String targetName;

}
