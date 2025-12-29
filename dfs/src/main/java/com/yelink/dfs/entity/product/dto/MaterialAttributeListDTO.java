package com.yelink.dfs.entity.product.dto;

import com.yelink.dfscommon.entity.dfs.MaterialAttributeListEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/4 19:31
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MaterialAttributeListDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料属性清单
     */
    private List<MaterialAttributeListEntity> list;

    /**
     * 用户名
     */
    private String userName;

}
