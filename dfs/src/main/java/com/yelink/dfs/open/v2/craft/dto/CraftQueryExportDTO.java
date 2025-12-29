package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Optional;


/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class CraftQueryExportDTO extends CraftQueryDTO{
    /**
     * 导出模板的id
     */
    @Schema(description = "导出模板的id")
    private Integer templateId;


    /**
     * 是否为工艺模板: 默认为否
     */
    @Schema(description = "是否为工艺模板: 默认为否")
    private Boolean isTemplate;

    public Boolean getIsTemplate() {
        return Optional.ofNullable(isTemplate).orElse(false);
    }

    @Schema(description = "任务执行人", hidden = true)
    private String username;
}

























