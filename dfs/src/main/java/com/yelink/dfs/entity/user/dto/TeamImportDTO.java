package com.yelink.dfs.entity.user.dto;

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
public class TeamImportDTO {
	/**
	 * 班组编号
	 */
//	@ExcelProperty(value = "班组编号*")
	@ExcelProperty(value = {"班组编号*", "班组编号"})
	private String teamCode;
	/**
	 * 班组名称
	 */
	@ExcelProperty(value = "班组名称*")
	private String teamName;

	/**
	 * 班组类型名称
	 */
	@ExcelProperty(value = "班组类型*")
	private String teamTypeName;
    @ExcelIgnore
	private Integer teamType;

	/**
	 * 工作中心名称,多个逗号分割
	 */
	@ExcelProperty(value = "工作中心")
	private String workCenterNames;
	@ExcelIgnore
	private String workCenterIds;

	/**
	 * 班组长真实姓名
	 */
	@ExcelProperty(value = "班组长*")
	private String leaderNickName;
	@ExcelIgnore
	private String leaderName;

	/**
	 * 是否支持维修
	 */
	@ExcelProperty(value = "是否支持维修")
	private String isSchemeStr;
	@ExcelIgnore
	private Boolean isScheme;

	@ExcelProperty(value = "维修方案")
	private String schemeName;
	/**
	 * 维修方案id
	 */
	@ExcelIgnore
	private Integer schemeId;

    /**
     * 备注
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
