package com.yelink.dfs.entity.screen.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author huangxiaocheng
 * @description: 产能实体
 * @time 2021/7/20 10:05
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CapacityDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 当日达成率
     */
    @Schema(description = "百分比")
    private Double yieldRate;

    /**
     * 额定产能
     */
    @Schema(description = "分子")
    private Integer gross;

    /**
     * 完成量
     */
    @Schema(description = "分母")
    private Integer completion;
}
