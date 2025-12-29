package com.yelink.dfs.open.v1.terminal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @description: 终端设备新增实体类DTO
 * @author: Chensn
 * @time: 2021/12/21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysPadUpdateDTO {
    private static final long serialVersionUID = 1L;

    /**
     * Pad id
     */
    @Schema(description = "Pad id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Integer id;

    /**
     * Pad MAC地址 == 设备eui
     */
    @Schema(description = "Pad MAC地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "mac地址不能为空")
    private String mac;

    /**
     * Pad描述
     */
    @Schema(description = "Pad描述")
    private String description;

    /**
     * Pad名称
     */
    @Schema(description = "Pad名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Pad名称不能为空")
    private String name;

    /**
     * 是否启免密登录 0否 1是
     */
    @Schema(description = "是否启免密登录 0否 1是")
    private Integer freeLogin;

}
