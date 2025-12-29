package com.yelink.dfs.entity.maintain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaintainDefineExcelDTO {

	/**
	 * 主键ID
	 */
	@ExcelIgnore
	private Integer maintainId;

	/**
	 * 维修编号
	 */
	@ExcelProperty(value = "维修代号", order = 1)
	private String maintainCode;
	
	/**
	 * 维修名称
	 */
	@ExcelProperty(value = "维修名称", order = 2)
	private String maintainName;
	
	/**
	 * 维修类型代号
	 */
	@ExcelProperty(value = "维修类型代号", order = 3)

	private String maintainType;
	
	/**
	 * 维修类型
	 */
	@ExcelProperty(value = "维修类型", order = 4)

	private String maintainTypeName;
	
	/**
     * 状态
     */
	@ExcelProperty(value = "状态", order = 5)
	private String stateName;

    /**
     * 维修描述
     */
	@ExcelProperty(value = "维修描述", order = 6)
	private String description;

    /**
     * 备注
     */
	@ExcelIgnore
	private String remark;

    /**
     * 创建人
     */
	@ExcelProperty(value = "创建人", order = 7)
	private String createByName;

    /**
     * 修改人
     */
	@ExcelProperty(value = "修改人", order = 8)
	private String updateByName;

    /**
     * 创建时间
     */
	@ExcelProperty(value = "创建时间", order = 9)
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

    /**
     * 修改时间
     */
	@ExcelProperty(value = "修改时间", order = 10)
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;

	@ExcelProperty(value = "不良代号", order = 11)
	private String defectCodes;

	@ExcelProperty(value = "不良名称", order = 12)
	private String defectNames;

	/**
	 * 导入失败原因
	 */
	@ExcelIgnore
	private String importReason;
	
}
