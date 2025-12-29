package com.yelink.dfs.open.v2.craft.dto;

import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.Optional;

/**
 * @author idea
 */
@Data
@ToString
public abstract class BaseCraftProcedureConfigDTO {

    @Schema(description = "工艺工序id; 不传时，按照 '工艺编号' + '工艺版本号' + '是否是模板' + '辨别标识' 找工艺工序")
    private Integer craftProcedureId;


    @Schema(description = "工艺编号")
    private String originCode;
    @Schema(description = "工艺版本号")
    private String craftVersion;
    @Schema(description = "是否是模板; 默认否")
    private Boolean isTemplate;
    public Boolean getIsTemplate() {
        return Optional.ofNullable(isTemplate).orElse(false);
    }
    @Schema(description = "辨别标识")
    private String identifyCode;

    public boolean checkUnit() {
        return StrUtil.isNotBlank(originCode) && StrUtil.isNotBlank(craftVersion) && StrUtil.isNotBlank(identifyCode);
    }
}


