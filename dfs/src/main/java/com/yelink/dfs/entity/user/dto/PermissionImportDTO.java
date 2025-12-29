package com.yelink.dfs.entity.user.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Data
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class PermissionImportDTO {

	/**
	 * 角色
	 */
	@ExcelProperty(value = "角色*")
	private String roleName;

	/**
	 * 一级菜单
	 */
	@ExcelProperty(value = "一级菜单*")
	private String firstMenu;

	/**
	 * 一级权限ID
	 */
	@ExcelIgnore
	private String firstMenuId;

	/**
	 * 二级菜单
	 */
	@ExcelProperty(value = "二级菜单")
	private String secondMenu;

	/**
	 * 二级权限ID
	 */
	@ExcelIgnore
	private String secondMenuId;

	/**
	 * 三级菜单
	 */
	@ExcelProperty(value = "三级菜单")
	private String thirdMenu;

	/**
	 * 三级权限ID
	 */
	@ExcelIgnore
	private String thirdMenuId;

	/**
	 * 操作
	 */
	@ExcelProperty(value = "操作")
	private String function;

	/**
	 * 操作权限ID
	 */
	@ExcelIgnore
	private String functionId;

	/**
	 * 是否选择
	 */
	@ExcelIgnore
	private Boolean isChecked;

	/**
	 * 有无权限
	 */
	@ExcelProperty(value = "有无权限*")
	private String hasPermission;

	/**
	 * 校验是否通过
	 */
	@ExcelIgnore
	private Boolean verifyPass;

	@ExcelProperty(value = "导入结果")
	private String importResult;

}
