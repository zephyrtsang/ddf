package com.yelink.dfs.entity.user.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Builder
@Data
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class WorkCenterPermissionExportDTO {

	/**
	 * 角色
	 */
	@ExcelProperty(value = "角色")
	private String roleName;

	/**
	 * 工作中心
	 */
	@ExcelProperty(value = "工作中心")
	private String workCenterName;

	/**
	 * 生产基本单元
	 */
	@ExcelProperty(value = "生产基本单元")
	private String productionBasicUnitName;

	/**
	 * 是否选择
	 */
	@ExcelIgnore
	private Boolean isChecked;

	/**
	 * 有无权限
	 */
	@ExcelProperty(value = "有无权限")
	private String hasPermission;

}
