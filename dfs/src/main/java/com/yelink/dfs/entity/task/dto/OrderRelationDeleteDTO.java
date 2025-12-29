package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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
public class OrderRelationDeleteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    private Integer id;

    /**
     * 上游单据编码
     */
    @Schema(description = "上游单据编码")
    private String upstreamOrderCategory;

    /**
     * 下游单据编码
     */
    @Schema(description = "下游单据编码")
    private String downstreamOrderCategory;



}
