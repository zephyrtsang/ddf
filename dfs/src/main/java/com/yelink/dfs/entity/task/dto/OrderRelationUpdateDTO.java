package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @Description: 表单关系配置
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderRelationUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @NotNull(message = "Id不能为空")
    private Integer id;

    /**
     * 上游所属服务
     */
    @Schema(description = "上游所属服务")
    @NotBlank(message = "上游所属服务不能为空")
    private String upstreamService;
    /**
     * 上游单据编码
     */
    @Schema(description = "上游单据编码")
    @NotBlank(message = "上游单据编码不能为空")
    private String upstreamOrderCategory;

    /**
     * 上游单据名称
     */
    @Schema(description = "上游单据名称")
    @NotBlank(message = "上游单据名称不能为空")
    private String upstreamOrderName;

    /**
     * 下游所属服务
     */
    @Schema(description = "下游所属服务")
    @NotBlank(message = "下游所属服务不能为空")
    private String downstreamService;

    /**
     * 下游单据编码
     */
    @Schema(description = "下游单据编码")
    @NotBlank(message = "下游单据编码不能为空")
    private String downstreamOrderCategory;

    /**
     * 下游单据名称
     */
    @Schema(description = "下游单据名称")
    @NotBlank(message = "下游单据名称不能为空")
    private String downstreamOrderName;


}
