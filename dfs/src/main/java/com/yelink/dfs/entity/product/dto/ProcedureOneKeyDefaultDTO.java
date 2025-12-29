package com.yelink.dfs.entity.product.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotNull;
import java.util.Optional;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureOneKeyDefaultDTO {

	/**
	 * 工艺工序id
	 */
	@Schema(description = "工艺工序id")
	@NotNull
	private Integer craftProcedureId;

	// 是否添加定义的默认数据
	/**
	 * 工序检验项
	 */
	@JsonIgnore
	private Boolean isProcedureInspect;

	/**
	 * 工艺参数
	 */
	@JsonIgnore
	private Boolean isProcedureParameter;

	/**
	 * 工序用料
	 */
	@JsonIgnore
	private Boolean isProcedureMaterialUsed;

	/**
	 * 工序设备
	 */
	@JsonIgnore
	private Boolean isProcedureDevice;

	/**
	 * 工序工时
	 */
	@JsonIgnore
	private Boolean isProcedureWorkHour;

	/**
	 * 工序附件
	 */
	@JsonIgnore
	private Boolean isProcedureFile;

	/**
	 * 工序检验方案
	 */
	@JsonIgnore
	private Boolean isProcedureInspectScheme;

	/**
	 * 工序控制
	 */
	@JsonIgnore
	private Boolean isProcedureController;

	/**
	 * 工序工装
	 */
	@JsonIgnore
	private Boolean isProcedureAssemble;

	/**
	 * 工序质检
	 */
	@JsonIgnore
	private Boolean isProcedureDefect;

	/**
	 * 工序维修
	 */
	@JsonIgnore
	private Boolean isProcedureMaintain;

	/**
	 * 工序人力
	 */
	@JsonIgnore
	private Boolean isProcedurePost;

	private Boolean recordChange;

	public Boolean getRecordChange() {
		return Optional.ofNullable(recordChange).orElse(false);
	}
}
