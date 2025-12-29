package com.yelink.dfs.open.v1.material.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/12/31
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialDeleteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    protected String code;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    protected String name;


}
