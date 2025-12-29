package com.yelink.dfs.open.v1.sensor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author Chensn
 * @Date 2022/12/8 14:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SensorCommandDTO {

    /**
     * 设备eui
     */
    @Schema(description = "设备eui", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备eui不能为空")
    private String eui;

    /**
     * 下发数据，JSON格式
     */
    @Schema(description = "下发数据，JSON格式", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "下发数据不能为空")
    private String setData;

    /**
     * productId
     */
    @Schema(description = "根据productId区分处理方法，不传则使用默认的方法\n" +
            "commandElectronicRack -- 电子料架电灯")
    private String productId;
}
