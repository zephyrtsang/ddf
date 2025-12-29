package com.yelink.dfs.open.v1.feed.dto;

import com.yelink.dfs.entity.feed.FeedBackDefinitionEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FeedBackDefinitionSelectDTO {


    @Schema(description = "物料编码")
    private String materialCode;


    @Schema(description = "物料名称")
    private String materialName;


    @Schema(description = "物料类型查询 (逗号','分割)")
    private String types;


    @Schema(description = "物料规格")
    private String standard;


    @Schema(description = "当前页")
    private Integer current;


    @Schema(description = "当前页的个数")
    private Integer size;

    public static FeedBackDefinitionEntity convertToEntity(FeedBackDefinitionSelectDTO dto) {
        return FeedBackDefinitionEntity.builder()
                .materialCode(dto.getMaterialCode())
                .materialName(dto.getMaterialName())
                .types(dto.getTypes())
                .standard(dto.getStandard())
                .currentPage(dto.getCurrent())
                .size(dto.getSize())
                .build();
    }

}
