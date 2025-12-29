package com.yelink.dfs.entity.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * @author Chensn
 * @Description BOM复制对象
 * @Date 2021/12/5 16:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomCopyDTO {

    /**
     * 源BOM id
     */
    @NotNull(message = "BOM id不能为空")
    private Integer id;

    /**
     * 新BOM编码
     */
    @NotBlank(message = "BOM编码不能为空")
    private String bomCode;

    /**
     * 新BOM名称
     */
    private String bomName;
}
