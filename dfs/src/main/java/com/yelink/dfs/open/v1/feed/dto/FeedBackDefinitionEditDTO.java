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
public class FeedBackDefinitionEditDTO {


    @Schema(description = "id")
    private Integer id;


    @Schema(description = "物料类型")
    private Integer type;


    @Schema(description = "物料类型名称")
    private String typeName;


    @Schema(description = "物料编码")
    private String materialCode;


    @Schema(description = "物料名称")
    private String materialName;


    @Schema(description = "物料规格")
    private String standard;


    @Schema(description = "备注")
    private String remark;



    public static FeedBackDefinitionEntity convertToEntity(FeedBackDefinitionEditDTO entity) {
        return FeedBackDefinitionEntity.builder()
                .id(entity.getId())
                .type(entity.getType())
                .typeName(entity.getTypeName())
                .materialCode(entity.getMaterialCode())
                .materialName(entity.getMaterialName())
                .standard(entity.getStandard())
                .remark(entity.getRemark())
                .build();
    }

}
