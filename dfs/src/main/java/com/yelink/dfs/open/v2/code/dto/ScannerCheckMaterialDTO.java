package com.yelink.dfs.open.v2.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author huangxiaocheng
 * @Date 2022-04-13 11:32
 */
@Schema(description = "")
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScannerCheckMaterialDTO {

	/**
	 * 扫码检查类型，no：无，material：物料匹配，bomMaterial：bom物料匹配，procedureMaterial：工序物料匹配
	 */
	@Schema(description = "扫码检查类型，no：无，material：物料匹配，bomMaterial：bom物料匹配，procedureMaterial：工序物料匹配")
	private String checkType;
	/**
	 * 上料的物料码
	 */
	@Schema(description = "上料的物料码")
	private String scannerMaterialCode;
	/**
	 * 工单号
	 */
	@Schema(description = "工单号")
	private String workOrderNumber;
	/**
	 * 工艺工序id
	 */
	@Schema(description = "工艺工序id")
	private Integer craftProcedureId;
}
