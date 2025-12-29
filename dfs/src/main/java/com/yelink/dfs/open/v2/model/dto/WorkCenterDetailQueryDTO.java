package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkCenterDetailQueryDTO {

    /**
     * 工作中心编码
     */
    @Schema(description = "工作中心编码(优先级比工作中心id高)")
    private String workCenterCode;

    /**
     * 工作中心编码
     */
    @Schema(description = "工作中心id")
    private Integer workCenterId;

}
