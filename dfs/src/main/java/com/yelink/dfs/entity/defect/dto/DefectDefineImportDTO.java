package com.yelink.dfs.entity.defect.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DefectDefineImportDTO {

	@ExcelProperty("不良代号*")
	private String defectCode;

	@ExcelProperty("不良名称*")
	private String defectName;

	@ExcelProperty("不良类型名称*")
	private String defectTypeName;
	@ExcelIgnore
	private String defectType;

    /**
     * 关联的质检返工代号，多个英文逗号分割
     */
	@ExcelProperty("关联质检返工定义")
	private String maintainCodes;
	@ExcelIgnore
	private List<Integer> maintainIds;

	@ExcelProperty("状态*")
	private String stateName;
	@ExcelIgnore
	private Integer state;

    /**
     * 致命缺陷、主要缺陷或者次要缺陷，多个英文逗号分割
     */
	@ExcelProperty("涉及缺陷")
	private String involveDefectNames;
	@ExcelIgnore
	private String involveDefects;

	@ExcelProperty("不良描述")
	private String description;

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
