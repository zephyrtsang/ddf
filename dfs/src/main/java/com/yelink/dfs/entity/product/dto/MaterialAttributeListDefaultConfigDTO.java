package com.yelink.dfs.entity.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/8/4 19:31
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MaterialAttributeListDefaultConfigDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料类型ID
     */
    @Schema(description = "物料类型ID")
    private Integer materialTypeId;

    /**
     * 用户名
     */
    private String userName;

}
