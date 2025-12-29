package com.yelink.dfs.entity.product.dto;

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
public class MaterialAttributeImportDTO {

	/**
	 * 属性编码
	 */
	@ExcelProperty(value = "属性编码*")
	private String attributeCode;
	/**
	 * 属性名称
	 */
	@ExcelProperty(value = "属性名称*")
	private String attributeName;

	/**
	 * 属性分类编码
	 */
	@ExcelProperty(value = "属性分类编码*")
	private String parentCode;

	/**
	 * 描述
	 */
	@ExcelProperty("描述")
	private String description;

	/**
	 * 数据类型：number, string, boolean
	 */
	@ExcelIgnore
	private String dataType;

	/**
	 * 数据类型名称
	 */
	@ExcelProperty("字段类型名称*")
	private String dataTypeName;

	/**
	 * 单位
	 */
	@ExcelProperty("单位")
	private String unit;

	/**
	 * 输入框类型，单选，多选，输入框
	 */
	@ExcelIgnore
	private String inputType;

	/**
	 * 输入框类型名称
	 */
	@ExcelProperty("输入框类型名称")
	protected String inputTypeName;

	/**
	 * 值范围
	 */
	@ExcelProperty("值范围")
	private String valueRange;

	/**
	 * 可选值，逗号分隔
	 */
	@ExcelProperty("可选值")
	private String optionValues;

	/**
	 * remark
	 */
	@ExcelProperty(value = "备注")
	private String remark;

	/**
	 * 是否生效
	 */
	@ExcelProperty(value = "是否生效")
	private String isRelease;

	/**
	 * 状态（1-创建 2-启用 3-停用 4-废弃）
	 */
	@ExcelIgnore
	private Integer state;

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
