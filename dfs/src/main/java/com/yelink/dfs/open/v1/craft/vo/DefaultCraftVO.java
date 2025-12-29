package com.yelink.dfs.open.v1.craft.vo;

import com.yelink.dfs.entity.product.CraftEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/14
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DefaultCraftVO {
    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    private Integer materialType;

    /**
     * 工艺列表
     */
    @Schema(description = "工艺列表")
    private List<CraftEntity> craftEntities;

}
