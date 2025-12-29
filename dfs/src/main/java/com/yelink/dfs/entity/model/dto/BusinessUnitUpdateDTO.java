package com.yelink.dfs.entity.model.dto;

import com.yelink.dfs.constant.model.BusinessUnitStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class BusinessUnitUpdateDTO{

    @NotNull
    @Schema(description = "业务单元id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;

    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;
    /**
     * 状态
     */
    @Schema(description = "状态")
    private BusinessUnitStateEnum state;

}
