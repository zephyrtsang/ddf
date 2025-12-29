package com.yelink.dfs.open.v1.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class IotDeviceFunctionDTO {

    /**
     * 产品key
     */
    @Schema(description = "产品key")
    private String productKey;
    /**
     * 功能类型，属性：0，服务：1，事件：2
     */
    @Schema(description = "功能类型，属性：0，服务：1，事件：2")
    private Integer functionType;
    /**
     * 功能名称
     */
    @Schema(description = "功能名称")
    private String name;
    /**
     * 标识符
     */
    @Schema(description = "标识符")
    private String identifier;
    /**
     * 数据类型
     */
    @Schema(description = "数据类型")
    private String dataType;
    /**
     * 单位
     */
    @Schema(description = "单位")
    private String unit;


}

