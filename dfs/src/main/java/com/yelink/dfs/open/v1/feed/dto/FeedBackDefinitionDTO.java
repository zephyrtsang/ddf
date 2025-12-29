package com.yelink.dfs.open.v1.feed.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.feed.FeedBackDefinitionEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FeedBackDefinitionDTO {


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


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private Date createTime;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "更新时间")
    private Date updateTime;


    @Schema(description = "创建人")
    private String createBy;


    @Schema(description = "更新人")
    private String updateBy;


    public static FeedBackDefinitionDTO convertToDTO(FeedBackDefinitionEntity entity) {
        return FeedBackDefinitionDTO.builder()
                .id(entity.getId())
                .type(entity.getType())
                .typeName(entity.getTypeName())
                .materialCode(entity.getMaterialCode())
                .materialName(entity.getMaterialName())
                .standard(entity.getStandard())
                .remark(entity.getRemark())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .createBy(entity.getCreateBy())
                .updateBy(entity.getUpdateBy())
                .build();
    }

}
