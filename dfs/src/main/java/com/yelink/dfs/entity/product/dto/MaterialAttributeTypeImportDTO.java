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
public class MaterialAttributeTypeImportDTO {
	/**
	 * 分类编码
	 */
	@ExcelProperty(value = "分类编码*")
	private String attributeTypeCode;
	/**
	 * 分类名称
	 */
	@ExcelProperty(value = "分类名称*")
	private String attributeTypeName;

	/**
	 * 上级分类编码
	 */
	@ExcelProperty(value = "上级分类编码")
	private String parentCode;

	/**
	 * remark
	 */
	@ExcelProperty(value = "备注")
	private String remark;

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
