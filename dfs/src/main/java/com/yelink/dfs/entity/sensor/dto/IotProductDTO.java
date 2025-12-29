package com.yelink.dfs.entity.sensor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 设备类型采集配置表
 *
 * @author xiong
 * @Date 2021-09-23 16:35
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class IotProductDTO {

    private static final long serialVersionUID = 1L;

    /**
     * iot-ProductKey
     */
	@Schema(description = "iot-ProductKey")
	private String productKey;

	/**
	 * iot-productName
	 */
	@Schema(description = "iot-productName")
	private String productName;

}
