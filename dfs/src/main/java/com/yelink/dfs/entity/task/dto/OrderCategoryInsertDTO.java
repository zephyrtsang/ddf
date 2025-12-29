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
 * @Description: 单据大类配置
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderCategoryInsertDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    @NotBlank(message = "单据类型不能为空")
    private String orderCategory;

    /**
     * 单据名称
     */
    @Schema(description = "单据名称")
    @NotBlank(message = "单据名称不能为空")
    private String orderName;

    /**
     * 小程序id
     */
    @Schema(description = "小程序id")
    private String applicationId;

    /**
     * 详情路由
     */
    @Schema(description = "详情路由")
    private String detailPath;


}
