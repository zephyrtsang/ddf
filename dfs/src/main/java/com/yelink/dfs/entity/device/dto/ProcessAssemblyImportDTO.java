package com.yelink.dfs.entity.device.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Data
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class ProcessAssemblyImportDTO {
	/**
	 * 工装编号
	 */
	@ExcelProperty(value = "工装编号*")
	private String code;
	/**
	 * 工装名称
	 */
	@ExcelProperty(value = "工装名称*")
	private String name;

	/**
	 * 工装分类
	 */
	@ExcelProperty(value = "工装分类")
	private String classification;

	/**
	 * 工装类型编码
	 */
	@ExcelProperty(value = "工装类型编码*")
	private String typeCode;
	@ExcelProperty(value = "工装类型名称")
	private String type;
	@ExcelIgnore
	private Integer modelId;

	/**
	 * 工装单位
	 */
	@ExcelProperty(value = "工装单位*")
	private String unit;

	/**
	 * 位置
	 */
	@ExcelProperty(value = "位置")
	private String position;

	@ExcelProperty(value = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	/**
	 * 校验是否通过
	 */
	@ExcelIgnore
	private Boolean verifyPass;

	@ExcelProperty(value = "导入结果")
	private String importResult;

}
