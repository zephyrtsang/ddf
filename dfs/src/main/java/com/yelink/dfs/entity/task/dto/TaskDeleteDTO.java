package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @Description: 任务
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskDeleteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    @NotBlank(message = "单据类型不能为空")
    private String orderCategory;

    /**
     * 单据编码
     */
    @Schema(description = "单据编码")
    @NotBlank(message = "单据编码不能为空")
    private String orderNumber;

    /**
     * 物料行(默认0)
     */
    @Schema(description = "物料行Id(默认0)")
    private Integer materialLineId;


}
