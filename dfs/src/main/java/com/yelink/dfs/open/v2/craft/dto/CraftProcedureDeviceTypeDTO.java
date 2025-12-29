package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class CraftProcedureDeviceTypeDTO {

    @Schema(description = "主键; 仅更新时使用")
    private Integer id;

    @Schema(description = "设备类型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    private String deviceTypeName;

    /**
     * 自定义setter: 当设置deviceTypeName时，同时将值赋给name
     */
    public void setDeviceTypeName(String deviceTypeName) {
        this.deviceTypeName = deviceTypeName;
        this.name = deviceTypeName;
    }
}


